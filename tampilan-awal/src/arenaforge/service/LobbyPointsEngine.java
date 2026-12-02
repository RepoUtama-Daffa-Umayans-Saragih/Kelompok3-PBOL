package arenaforge.service;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.ModeReseed;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBattleRoyale;
import arenaforge.model.skor.SkorSoloLobby;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Engine LOBBY_POINTS untuk Multi-Peserta Serentak:
 * - Free Fire (12 Tim/Lobby atau Solo 48P)
 * - PUBG Mobile (16 Tim/Lobby, Rotasi 3 Grup A+B/B+C/A+C, atau SEA Games Solo 60P)
 * - Magic Chess: Go Go (8 Pemain Solo/Duo/Squad, termasuk mode SNAKE_RESEED per ronde!)
 */
public class LobbyPointsEngine implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.LOBBY_POINTS;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Fase Lobby membutuhkan minimal 2 peserta.");
        }
        LocalDateTime start = waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2);
        int jmlPot = Math.max(1, fase.getJumlahGrupAtauPot());
        int jmlMatch = Math.max(1, fase.getJumlahRonde());
        int perLobby = Math.max(2, fase.getPesertaPerMatch());

        List<Pertandingan> result = new ArrayList<>();
        int tempId = -1;

        // Mode Snake Reseed (MCGG GO1 / Swiss-Lobby): hanya generate Ronde 1 di awal
        if (fase.getModeReseed() == ModeReseed.SNAKE_RESEED && jmlPot > 1) {
            return generateSnakeRound(turnamen.getId(), fase.getId(), peserta, jmlPot, 1, start);
        }

        // Mode Rotasi Grup (contoh: PUBG Mobile 24 tim dalam 3 Grup A/B/C atau FF 18 tim -> 12/lobby)
        boolean modeRotasiGrup = fase.getModeReseed() == ModeReseed.ROTASI_GRUP
                || (jmlPot >= 3 && peserta.size() > perLobby);
        if (modeRotasiGrup && jmlPot >= 3) {
            List<List<PesertaTurnamen>> grup = bagiKelompok(peserta, jmlPot);
            for (int g = 0; g < grup.size(); g++) {
                String labelG = "Grup " + (char) ('A' + g);
                for (PesertaTurnamen p : grup.get(g)) {
                    p.setGrupAwal(labelG);
                }
            }
            for (int r = 1; r <= jmlMatch; r++) {
                int g1 = (r - 1) % jmlPot;
                int g2 = r % jmlPot;
                List<PesertaTurnamen> gabungan = new ArrayList<>(grup.get(g1));
                gabungan.addAll(grup.get(g2));
                String lobbyName = "Lobby Grup " + (char) ('A' + g1) + "+" + (char) ('A' + g2);
                result.add(buatLobbyMatch(tempId--, turnamen.getId(), fase.getId(),
                        "ROT-M" + r, lobbyName, r, r, start.plusHours((r - 1L) * 2L), gabungan));
            }
            return result;
        }

        // Mode Pot/Lobby Tetap
        List<List<PesertaTurnamen>> pots = bagiKelompok(peserta, jmlPot);
        for (int potIdx = 0; potIdx < pots.size(); potIdx++) {
            String potName = pots.size() == 1 ? "Lobby Utama" : "Pot " + (char) ('A' + potIdx);
            String kodePrefix = pots.size() == 1 ? "L1-" : "P" + (char) ('A' + potIdx) + "-";
            List<PesertaTurnamen> anggota = pots.get(potIdx);
            for (PesertaTurnamen p : anggota) {
                p.setGrupAwal(potName);
            }
            for (int r = 1; r <= jmlMatch; r++) {
                result.add(buatLobbyMatch(tempId--, turnamen.getId(), fase.getId(),
                        kodePrefix + "M" + r, potName, r, potIdx + 1,
                        start.plusHours((r - 1L) * 2L + potIdx), anggota));
            }
        }
        return result;
    }

    /** Menghasilkan Ronde Reseed berikutnya menggunakan pola zig-zag Snake Seeding berdasarkan klasemen sementara. */
    public List<Pertandingan> generateNextReseedRound(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> existingMatches) throws AturanTurnamenException {
        int maxRonde = Math.max(1, fase.getJumlahRonde());
        int currentRound = existingMatches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
        if (currentRound >= maxRonde) {
            throw new AturanTurnamenException("Seluruh " + maxRonde + " ronde Snake Reseed telah selesai.");
        }
        for (Pertandingan m : existingMatches) {
            if (m.getRondeKe() == currentRound && !m.isSelesai()) {
                throw new AturanTurnamenException("Selesaikan semua lobby Ronde " + currentRound + " terlebih dahulu.");
            }
        }
        List<BarisKlasemen> standings = new StandingsService().hitungKlasemenKeseluruhan(fase, peserta, existingMatches);
        List<PesertaTurnamen> ranked = new ArrayList<>(standings.size());
        for (BarisKlasemen b : standings) {
            ranked.add(b.getPeserta());
        }
        int jmlPot = Math.max(2, fase.getJumlahGrupAtauPot());
        return generateSnakeRound(turnamen.getId(), fase.getId(), ranked, jmlPot, currentRound + 1, LocalDateTime.now().plusHours(1));
    }

    private List<Pertandingan> generateSnakeRound(
            int turnamenId, int faseId, List<PesertaTurnamen> ranked, int jmlPot, int roundNum, LocalDateTime start) {
        List<List<PesertaTurnamen>> lobbies = new ArrayList<>();
        for (int i = 0; i < jmlPot; i++) {
            lobbies.add(new ArrayList<>());
        }
        // Snake draft: 0 -> 1 -> ... -> K-1 -> K-1 -> ... -> 0
        for (int i = 0; i < ranked.size(); i++) {
            int cycle = i / jmlPot;
            int offset = i % jmlPot;
            int targetIdx = (cycle % 2 == 0) ? offset : (jmlPot - 1 - offset);
            lobbies.get(targetIdx).add(ranked.get(i));
        }

        List<Pertandingan> result = new ArrayList<>();
        int tempId = -1;
        for (int potIdx = 0; potIdx < lobbies.size(); potIdx++) {
            char huruf = (char) ('A' + potIdx);
            String lobbyName = "Ronde " + roundNum + " • Lobby " + huruf;
            String kode = "R" + roundNum + "-L" + huruf;
            result.add(buatLobbyMatch(tempId--, turnamenId, faseId, kode, lobbyName, roundNum, potIdx + 1,
                    start.plusMinutes(potIdx * 15L), lobbies.get(potIdx)));
        }
        return result;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(24, fase.getKapasitasFase()));
        boolean solo = fase.getTipeSkor() == TipeSkor.SKOR_SOLO_LOBBY;
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, (solo ? "Pemain #" : "Squad #") + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now().plusDays(1));
            if (!list.isEmpty()) {
                Pertandingan m1 = list.get(0);
                int n = m1.getDaftarHasil().size();
                for (int i = 0; i < n; i++) {
                    HasilPesertaMatch h = m1.getDaftarHasil().get(i);
                    int rank = i + 1;
                    int kills = solo ? 0 : Math.max(0, 8 - i);
                    double placePts = solo
                            ? SkorSoloLobby.hitungPoinDefault(fase, rank)
                            : SkorBattleRoyale.hitungPlacementDefault(fase, rank);
                    double total = placePts + kills * fase.getBobotKill();
                    h.setPeringkatLobby(rank);
                    h.setJumlahKill(kills);
                    h.setSkorUtama(total);
                    h.setPoinDiperoleh(total);
                    h.setStatusHasil(rank == 1 ? Hasil.MENANG : Hasil.KALAH);
                }
                m1.setCatatanHasil((solo ? "Finis #1: " : "Winner: ") + m1.getDaftarHasil().get(0).getNamaTampilan());
                m1.setStatusMatch(StatusMatch.SELESAI);
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }

    private List<List<PesertaTurnamen>> bagiKelompok(List<PesertaTurnamen> peserta, int jumlahKelompok) {
        List<List<PesertaTurnamen>> buckets = new ArrayList<>();
        for (int i = 0; i < jumlahKelompok; i++) {
            buckets.add(new ArrayList<>());
        }
        for (int i = 0; i < peserta.size(); i++) {
            buckets.get(i % jumlahKelompok).add(peserta.get(i));
        }
        return buckets;
    }

    private Pertandingan buatLobbyMatch(
            int id, int turnamenId, int faseId, String kodeMatch, String lobbyName,
            int ronde, int slotUrutan, LocalDateTime waktu, List<PesertaTurnamen> anggota) {
        Pertandingan m = new Pertandingan();
        m.setId(id);
        m.setTurnamenId(turnamenId);
        m.setFaseSistemId(faseId);
        m.setKodeMatch(kodeMatch);
        m.setKodeGrupAtauLobby(lobbyName);
        m.setRondeKe(ronde);
        m.setSlotUrutan(slotUrutan);
        m.setJadwalWaktu(waktu);
        m.setStatusMatch(StatusMatch.SIAP);
        int slotKe = 1;
        for (PesertaTurnamen p : anggota) {
            HasilPesertaMatch h = new HasilPesertaMatch();
            h.setSlotKe(slotKe++);
            h.setPesertaId(p.getId());
            h.setNamaPeserta(p.getNamaTampilan());
            h.setPlaceholderTeks(p.getNamaTampilan());
            h.setStatusHasil(Hasil.MENUNGGU);
            m.getDaftarHasil().add(h);
        }
        return m;
    }
}
