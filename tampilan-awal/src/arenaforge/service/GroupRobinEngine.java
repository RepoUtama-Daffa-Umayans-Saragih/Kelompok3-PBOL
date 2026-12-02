package arenaforge.service;

import arenaforge.model.AturanTurnamenException;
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
import java.util.List;
import java.util.Random;

/**
 * Engine GROUP_ROBIN untuk Fase Grup / Liga Penuh / Quads dengan rotasi Berger
 * dan dukungan Single maupun Double Round Robin (jumlah_leg = 1 atau 2).
 */
public class GroupRobinEngine implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.GROUP_ROBIN;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Fase Grup membutuhkan minimal 2 peserta.");
        }
        int jmlGrup = Math.min(Math.max(1, fase.getJumlahGrupAtauPot()), peserta.size() / 2);
        List<PesertaTurnamen> acak = new ArrayList<>(peserta);
        Collections.shuffle(acak, new Random(turnamen.getId() * 31L + fase.getId()));

        List<List<PesertaTurnamen>> grupList = new ArrayList<>();
        for (int g = 0; g < jmlGrup; g++) {
            grupList.add(new ArrayList<>());
        }
        for (int i = 0; i < acak.size(); i++) {
            int gIdx = i % jmlGrup;
            PesertaTurnamen p = acak.get(i);
            String namaGrup = "Grup " + (char) ('A' + gIdx);
            p.setGrupAwal(namaGrup);
            p.setSeedNomor(i + 1);
            grupList.get(gIdx).add(p);
        }

        LocalDateTime start = waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2);
        int legs = Math.max(1, fase.getJumlahLeg());
        List<Pertandingan> matches = new ArrayList<>();
        int tempId = -1;

        for (int g = 0; g < jmlGrup; g++) {
            String namaGrup = "Grup " + (char) ('A' + g);
            String kodePrefix = "G" + (char) ('A' + g) + "-";
            List<PesertaTurnamen> anggota = new ArrayList<>(grupList.get(g));
            if (anggota.size() % 2 == 1) {
                anggota.add(null);
            }
            int n = anggota.size();
            int rondePerLeg = n - 1;
            int matchIdx = 1;

            for (int leg = 1; leg <= legs; leg++) {
                List<PesertaTurnamen> rot = new ArrayList<>(anggota);
                for (int r = 0; r < rondePerLeg; r++) {
                    int rondeGlobal = (leg - 1) * rondePerLeg + (r + 1);
                    for (int i = 0; i < n / 2; i++) {
                        PesertaTurnamen a = rot.get(i);
                        PesertaTurnamen b = rot.get(n - 1 - i);
                        if (a != null && b != null) {
                            PesertaTurnamen home = leg % 2 == 1 ? a : b;
                            PesertaTurnamen away = leg % 2 == 1 ? b : a;
                            Pertandingan m = new Pertandingan();
                            m.setId(tempId--);
                            m.setTurnamenId(turnamen.getId());
                            m.setFaseSistemId(fase.getId());
                            m.setKodeMatch(kodePrefix + matchIdx);
                            m.setKodeGrupAtauLobby(namaGrup);
                            m.setRondeKe(rondeGlobal);
                            m.setSlotUrutan(matchIdx);
                            m.setJadwalWaktu(start.plusDays(rondeGlobal - 1L).withHour(13 + (g % 2) * 3 + (i % 2)).withMinute(0));
                            m.setStatusMatch(StatusMatch.SIAP);
                            m.setCatatanHasil(legs > 1 ? "Leg " + leg : null);
                            m.getDaftarHasil().add(buatSlot(1, home));
                            m.getDaftarHasil().add(buatSlot(2, away));
                            matches.add(m);
                            matchIdx++;
                        }
                    }
                    PesertaTurnamen last = rot.remove(n - 1);
                    rot.add(1, last);
                }
            }
        }
        return matches;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(16, fase.getKapasitasFase()));
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, "Peserta #" + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now().plusDays(1));
            for (int i = 0; i < Math.min(4, list.size()); i++) {
                Pertandingan m = list.get(i);
                HasilPesertaMatch a = m.getSlot(1);
                HasilPesertaMatch b = m.getSlot(2);
                if (a != null && b != null) {
                    a.setSkorUtama(2);
                    b.setSkorUtama(i % 2);
                    a.setGolMasuk(2);
                    a.setGolKebobolan(i % 2);
                    b.setGolMasuk(i % 2);
                    b.setGolKebobolan(2);
                    a.setPoinDiperoleh(fase.getPoinMenangGrup());
                    b.setPoinDiperoleh(0);
                    a.setStatusHasil(Hasil.MENANG);
                    b.setStatusHasil(Hasil.KALAH);
                    m.setStatusMatch(StatusMatch.SELESAI);
                }
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }

    private HasilPesertaMatch buatSlot(int slotKe, PesertaTurnamen p) {
        HasilPesertaMatch h = new HasilPesertaMatch();
        h.setSlotKe(slotKe);
        h.setPesertaId(p.getId());
        h.setNamaPeserta(p.getNamaTampilan());
        h.setPlaceholderTeks(p.getNamaTampilan());
        h.setStatusHasil(Hasil.MENUNGGU);
        return h;
    }
}
