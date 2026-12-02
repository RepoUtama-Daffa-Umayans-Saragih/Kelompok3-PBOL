package arenaforge.service;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Engine ARENA_TIMED (Lichess / Chess.com Online Timed Arena):
 * Tidak terikat jumlah ronde tetap; panitia dapat menghasilkan sesi pairing baru selama durasi Arena berlangsung.
 * Memasangkan peserta berdasarkan peringkat Arena terdekat sambil meminimalkan pertemuan beruntun.
 */
public class ArenaTimedEngine implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.ARENA_TIMED;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Timed Arena membutuhkan minimal 2 peserta.");
        }
        return buatBatchPairing(turnamen.getId(), fase, peserta, List.of(), 1,
                waktuMulai != null ? waktuMulai : LocalDateTime.now());
    }

    public List<Pertandingan> generateNextArenaBatch(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> existingMatches) throws AturanTurnamenException {
        int currentSesi = existingMatches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
        for (Pertandingan m : existingMatches) {
            if (m.getRondeKe() == currentSesi && !m.isSelesai()) {
                throw new AturanTurnamenException("Selesaikan seluruh papan pada Sesi Arena " + currentSesi
                        + " sebelum membuka sesi pairing berikutnya.");
            }
        }
        return buatBatchPairing(turnamen.getId(), fase, peserta, existingMatches, currentSesi + 1, LocalDateTime.now());
    }

    private List<Pertandingan> buatBatchPairing(
            int turnamenId,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> history,
            int sesiNum,
            LocalDateTime start) {
        Map<Integer, Integer> lastOpponent = new HashMap<>();
        for (Pertandingan m : history) {
            HasilPesertaMatch s1 = m.getSlot(1);
            HasilPesertaMatch s2 = m.getSlot(2);
            if (s1 != null && s2 != null && s1.getPesertaId() != null && s2.getPesertaId() != null) {
                lastOpponent.put(s1.getPesertaId(), s2.getPesertaId());
                lastOpponent.put(s2.getPesertaId(), s1.getPesertaId());
            }
        }

        List<PesertaTurnamen> ordered;
        if (history.isEmpty()) {
            ordered = new ArrayList<>(peserta);
            Collections.shuffle(ordered, new Random(turnamenId * 17L + sesiNum));
        } else {
            List<BarisKlasemen> standings = new StandingsService().hitungKlasemenKeseluruhan(fase, peserta, history);
            ordered = new ArrayList<>(standings.size());
            for (BarisKlasemen b : standings) {
                ordered.add(b.getPeserta());
            }
        }

        List<Pertandingan> batch = new ArrayList<>();
        boolean[] used = new boolean[ordered.size()];
        int tempId = -1;
        int meja = 1;

        for (int i = 0; i < ordered.size(); i++) {
            if (used[i]) continue;
            PesertaTurnamen p1 = ordered.get(i);
            int partner = -1;
            for (int j = i + 1; j < ordered.size(); j++) {
                if (!used[j] && !Integer.valueOf(ordered.get(j).getId()).equals(lastOpponent.get(p1.getId()))) {
                    partner = j;
                    break;
                }
            }
            if (partner == -1) {
                for (int j = i + 1; j < ordered.size(); j++) {
                    if (!used[j]) {
                        partner = j;
                        break;
                    }
                }
            }
            if (partner != -1) {
                used[i] = true;
                used[partner] = true;
                PesertaTurnamen p2 = ordered.get(partner);
                Pertandingan m = new Pertandingan();
                m.setId(tempId--);
                m.setTurnamenId(turnamenId);
                m.setFaseSistemId(fase.getId());
                m.setKodeMatch("ARN-R" + sesiNum + "-M" + meja);
                m.setKodeGrupAtauLobby("Sesi Arena " + sesiNum);
                m.setRondeKe(sesiNum);
                m.setSlotUrutan(meja++);
                m.setJadwalWaktu(start);
                m.setStatusMatch(StatusMatch.SIAP);

                HasilPesertaMatch h1 = new HasilPesertaMatch();
                h1.setSlotKe(1); h1.setPesertaId(p1.getId()); h1.setNamaPeserta(p1.getNamaTampilan()); h1.setPlaceholderTeks("Putih");
                HasilPesertaMatch h2 = new HasilPesertaMatch();
                h2.setSlotKe(2); h2.setPesertaId(p2.getId()); h2.setNamaPeserta(p2.getNamaTampilan()); h2.setPlaceholderTeks("Hitam");
                m.getDaftarHasil().add(h1);
                m.getDaftarHasil().add(h2);
                batch.add(m);
            }
        }
        return batch;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(8, fase.getKapasitasFase()));
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, "Pecatur #" + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now());
            for (int i = 0; i < Math.min(2, list.size()); i++) {
                Pertandingan m = list.get(i);
                m.getSlot(1).setSkorUtama(1.0); m.getSlot(1).setPoinDiperoleh(i == 0 ? 3.0 : 2.0);
                m.getSlot(1).setBerserk(i == 0); m.getSlot(1).setStatusHasil(Hasil.MENANG);
                m.getSlot(2).setSkorUtama(0.0); m.getSlot(2).setPoinDiperoleh(0.0); m.getSlot(2).setStatusHasil(Hasil.KALAH);
                m.setCatatanHasil(i == 0 ? "3 - 0 (Berserk +1)" : "2 - 0");
                m.setStatusMatch(StatusMatch.SELESAI);
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }
}
