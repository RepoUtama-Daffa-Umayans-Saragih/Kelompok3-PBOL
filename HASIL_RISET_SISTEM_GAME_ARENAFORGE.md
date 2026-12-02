# RISET MENDALAM SISTEM TURNAMEN 6 GAME, UX PORTAL USER, DAN PEMETAAN ARSITEKTUR ARENAFORGE (EDISI KOMPREHENSIF — 41 SISTEM NYATA)

**Proyek:** ArenaForge — Sistem Manajemen Turnamen & Portal Esports Multi-Game  
**Tim Pengembang:** Kelompok 3 — Pemrograman Berorientasi Objek Lanjut (PBOL)  
**Anggota & Penanggung Jawab Riset (PIC):**
- **Juda** — Mobile Legends: Bang Bang (MLBB), Catur (Chess), dan eFootball
- **Viter** — Free Fire (FF) dan Desain Informasi Portal User (*Turnamen Saya*)
- **Fahri** — PUBG Mobile (PUBGM)
- **Randi** — Magic Chess: Go Go (MCGG)
- **Daffa** — Pemetaan ke Arsitektur ArenaForge (*Admin System Builder* & Audit Codebase)

**Stack Aplikasi Target:** Java 17 (100% Murni Java & Native Java Swing `Graphics2D` Anti-Aliasing, palet terkunci `#000000`, `#700000`, `#C00000`, `#FF0000`) + MariaDB 10.4+ (`org.mariadb.jdbc`)  
**Cakupan Edisi Terbaru:** Verifikasi *rulebook* resmi melalui 5 lensa riset (Sirkuit Pro Global & Regional, Play-In/Wild Card/Multi-Tier, Mode Kompetitif Alternatif, Turnamen Komunitas/Kampus/Platform, serta Mekanisme Kemenangan & Tie-Breaker Eksak) yang menghimpun **41 sistem turnamen nyata** pada 6 game, dilengkapi pemetaan penuh ke 8 *StageEngine* + 7 *AturanSkor* + 7 *AturanEliminasi* ArenaForge.

---

## Daftar Isi

- [Ringkasan Perbandingan 6 Game (Quick Reference Table)](#ringkasan-perbandingan-6-game-quick-reference-table)
- [Bab 1: Mobile Legends: Bang Bang (MLBB — 7 Sistem) — PIC: Juda](#bab-1-mobile-legends-bang-bang-mlbb--pic-juda)
- [Bab 2: Free Fire (FF — 7 Sistem) — PIC: Viter](#bab-2-free-fire-ff--pic-viter)
- [Bab 3: PUBG Mobile (PUBGM — 7 Sistem) — PIC: Fahri](#bab-3-pubg-mobile-pubgm--pic-fahri)
- [Bab 4: Magic Chess: Go Go (MCGG — 6 Sistem) — PIC: Randi](#bab-4-magic-chess-go-go-mcgg--pic-randi)
- [Bab 5: Catur (Chess — 7 Sistem) — PIC: Juda](#bab-5-catur-chess--pic-juda)
- [Bab 6: eFootball (7 Sistem) — PIC: Juda](#bab-6-efootball--pic-juda)
- [Bab 7: Desain Informasi Portal User — "Turnamen Saya" — PIC: Viter](#bab-7-desain-informasi-portal-user--turnamen-saya--pic-viter)
- [Bab 8: Matriks Pemetaan ke Arsitektur ArenaForge (Admin System Builder & Audit Implementasi) — PIC: Daffa](#bab-8-matriks-pemetaan-ke-arsitektur-arenaforge-admin-system-builder--audit-implementasi--pic-daffa)
- [Daftar Referensi / Sumber Resmi](#daftar-referensi--sumber-resmi)

---

## Ringkasan Perbandingan 6 Game (Quick Reference Table)

| Game | Mode Utama & Mode Alternatif | Roster (Inti + Cadangan) | Peserta / Match | Seluruh Ragam Format Turnamen Nyata | Rumus Skor & Varian | Tipe Visualisasi UI ArenaForge |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Mobile Legends: Bang Bang (MLBB)** | Utama: Tim 5v5 (`TIM`)<br>Alternatif: Solo 1v1 *"By One"* Mid Lane (`SOLO`) | 5v5: 5 Inti + 1–2 Cadangan (M-Series/Kampus) atau 6–10 Roster Musim (MPL ID)<br>1v1: 1 Inti + 0 Cadangan | 2 Tim (10 Pemain) atau 2 Pemain (1v1) | Single Elim; Group RR + Double Elim; MPL DRR + Hybrid 6-Tim Playoff; Swiss Stage 3W/3L + Knockout; GSL Group 4T + Knockout; Gauntlet / Stepladder; 1v1 By One + Fearless Draft | Menang Seri `BO1`/`BO2`/`BO3`/`BO5`/`BO7`; MPL Match Point (`1-0`, NGW = `GW - GL`); FT1 First Blood / Turret (1v1) | `KanvasBagan` (Single, Double, Hybrid 6T, Gauntlet), `PanelKlasemenGrup`, `PanelPairingSwiss` (Pool 3W/3L), `PanelGslGroup` (4T DE) |
| **Free Fire (FF)** | Utama: BR Squad 4v4 (`TIM`)<br>Alternatif: Clash Squad 4v4 (`TIM`), Lone Wolf `1v1`/`2v2`, BR Solo 48P (`SOLO`), BR Duo 24T (`TIM`) | Squad BR/CS: 4 Inti + 1 Cadangan Resmi FFWS (maks. 2 cadangan di kampus)<br>Lone Wolf 2v2: 2 Inti<br>Lone Wolf/BR Solo: 1 Inti | 12 Tim BR (48P), 2 Tim CS (4v4), 48 Solo, 24 Duo, atau 2 Pemain (1v1) | Kualifikasi Pot 12T; FFWS Knockout 18T + Point Rush + Champion Rush (80/110 pts); Direct Final 12T; FFML League Points -> Play-Ins 36T; Clash Squad Swiss/DE; Lone Wolf 1v1/2v2; BR Solo 48P / Duo 24T | BR: `Place (12,9,8,7,6,5,4,3,2,1,0,0) + Kill×1` (atau skala 48P/24T)<br>CS/LW: Ronde `FT4`/`FT5`/`FT7` per map (`BO3`/`BO5`) | `PanelLobbyPot` (kartu 12–48 slot + banner *Headstart* & *Champion Rush*), `PanelPairingSwiss` / `KanvasBagan` (CS & LW) |
| **PUBG Mobile (PUBGM)** | Utama: BR Squad 4v4 (`TIM`)<br>Alternatif: TDM 4v4 Warehouse (`TIM`), BR Solo Individual (`SOLO`), BR Duo (`TIM`) | Squad BR/TDM: 4 Inti + 1–2 Cadangan Resmi<br>Solo Individual: 1 Inti<br>Duo: 2 Inti | 16 Tim BR (64P), 2 Tim TDM (4v4), atau 60–64 Solo | Rotasi 3 Grup (24T: `A+B`,`B+C`,`A+C`) -> GF 16T; Direct Final 16T; Grand Final *Smash Rule*; PMGC 48T (Group -> Survival 24T -> Last Chance 16T -> GF); PMSL League + Super Weekend + Headstart; TDM 4v4 Warehouse; SEA Games Solo 60P | S.U.P.E.R: `Place (10,6,5,4,3,2,1,1,0..0) + Elim×1` (vs Legacy v1 `#1=15`)<br>SEA Games Solo: `#1=20, #2=16, #3=15...`<br>TDM: `FT15`/`FT40` (`BO3`) | `PanelLobbyPot` (rotasi `A+B`, `B+C`, `A+C`, Survival, Last Chance, lencana *Match Point Eligible*), `KanvasBagan` (TDM) |
| **Magic Chess: Go Go (MCGG)** | Utama: Solo FFA (`SOLO`)<br>Alternatif: Duos 2v2 (`TIM`) & Squad 4v4 Team Fight (`TIM`) | Solo: 1 Inti + Wajib UID & Server ID<br>Duos: 2 Inti<br>Squad 4v4: 4 Inti | 8 Pemain/Lobby (Solo), 4 Tim x 2P (2v2), atau 2 Skuad x 4P (4v4) | Multi-Lobby Cutoff (Top 4); Swiss-Lobby *Snake Reseed*; *Checkmate* Grand Final (18 Poin + Finis #1); GO1 Multi-Tier Seeded Pipeline; Rapid 1-Game Sudden Death; Mode Beregu 2v2/4v4 Squad Points | Solo: `8, 7, 6, 5, 4, 3, 2, 1` (varian `8,6,5,4,3,2,1,0`)<br>2v2/4v4: Jumlah poin seluruh anggota tim pada lobby | `PanelLobbyPot` (multi-lobby + *Snake Reseed* tombol ronde + lencana *Checkmate >= 18*), tabel klasemen dengan `Top 4` & `Rata2 Rank` |
| **Catur (Chess)** | Utama: Solo 1v1 (`SOLO`)<br>Alternatif: Team Olympiad 4 Papan (`TIM`), Bughouse 2v2 (`TIM`), Chess960 (`SOLO`) | Solo: 1 Inti (ELO, Putih/Hitam, Time Control)<br>Olympiad: 4 Inti (Papan 1–4) + 1 Cadangan | 2 Pemain/Papan atau 2 Tim (4 Papan serentak) | Swiss (*FIDE Dutch*); Round Robin (*Berger* & *Quads*); Knockout (*Rapid/Blitz + Armageddon* 5v4 Draw Hitam); Double Elim + Bracket Reset (CCT); Online Timed Arena (Lichess/Chess.com); Team Olympiad & *Scheveningen*; Chess960 & Bughouse 2v2 | FIDE: `1.0 / 0.5 / 0.0` (Armageddon `0.5-0.5` = Hitam Menang)<br>Arena: `2-1-0`, Flame Streak (`4-2-0`), Berserk `+1`<br>Team: Match `2-1-0` + Board `0..4.0` | `PanelPairingSwiss`, `PanelKlasemenGrup` (*Berger/Team*), `KanvasBagan` (termasuk `GF-RESET`), `PanelArenaTimed` |
| **eFootball** | Utama: Solo 1v1 (`SOLO`)<br>Alternatif: Co-op 2v2/3v3 (`TIM`), Clan War / Crew Battle 3v3/5v5 (`TIM`) | Solo: 1 Inti (KONAMI ID, *Authentic/Dream*)<br>Co-op 2v2: 2 Inti + 1 Cadangan<br>Clan War: 3–5 Inti | 2 Pemain (1v1) atau 2 Skuad (2v2 / 3v3 / 5v5) | Group 1-Leg + Knockout 1-Leg; FIFAe World Cup (DRR Group H2H-First -> 2-Leg Aggregate + Golden Goal/Penalti); Liga Penuh 1/2 Leg + IFeL Multi-Mode (1v1/2v2/1v1); Swiss League 4–6R + Knockout; Single/Double Elim Cepat; Online Tour-Challenge-Ranking Open; Co-op 2v2/3v3 & King of the Hill Clan War | Liga/Grup: `3-1-0` (GF, GA, GD)<br>Knockout: 1 Leg atau Agregat 2 Leg (tanpa gol tandang), lalu ET -> Penalti / Golden Goal | `PanelKlasemenGrup` (1/2 Leg), `KanvasBagan` (Single/Double/Gauntlet KOTH), `PanelPairingSwiss` (Swiss UCL-style), `SKOR_TEAM_BOARD` (Clan Multi-Mode) |

---

## Bab 1: Mobile Legends: Bang Bang (MLBB) — *PIC: Juda*

**Referensi Resmi:** Regulasi *Mobile Legends: Bang Bang Professional League* (**MPL ID, MPL PH, MPL MY**), *Mobile Legends Development League* (**MDL**), **M-Series World Championship** (M4, M5, M6), **Mid Season Cup (MSC) x Esports World Cup (EWC)**, **ESL Snapdragon Pro Series (SPS)**, serta dokumentasi Liquipedia Mobile Legends dan juknis turnamen kampus/komunitas.

### 1.1 Identitas Peserta, Roster & Role

Pada mode kompetitif utama (**5v5 Draft Pick** di *Land of Dawn*), setiap tim wajib mendaftarkan minimal 5 pemain inti sebelum tenggat *roster lock*. Selain mode utama 5v5, skena komunitas Indonesia dan Filipina juga rutin mempertandingkan mode alternatif **1v1 ("By One" Mid Lane)** untuk acara ekshibisi, kualifikasi cepat, maupun *tie-breaker* adu mekanik antar-individu.

| Atribut Kompetisi | Kampus / Komunitas & ArenaForge (5v5) | Internasional (*M-Series / MSC / ESL SPS*) | Liga Franchise (*MPL ID / PH / MY*) | Mode Alternatif: *1v1 "By One"* (`SOLO`) |
| :--- | :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Tim (`TIM`) | Tim (`TIM`) | Tim (`TIM`) | Solo (`SOLO`) |
| **Pemain Inti per Match** | 5 pemain | 5 pemain | 5 pemain | 1 pemain |
| **Batas Cadangan** | 1–2 cadangan (total 5–7 pemain) | 1–2 cadangan (total 6–7 pemain + pelatih) | Minimal 6, maksimal **10 pemain** per musim + Coach/Analyst | `0` cadangan |
| **Aturan Substitusi** | Antar-game pada jeda seri BO3/BO5 setelah lapor wasit | Antar-game dengan tenggat konfirmasi sebelum *Draft Pick* game baru | Pengajuan *lineup* per seri melalui manajer tim | Tidak ada substitusi |
| **Atribut Pendaftaran** | Nama Tim, Tag Tim (3–4 huruf), Nickname, User ID & Server ID | Nama Tim, Tag Resmi, Paspor/ID, Role | Organisasi Franchise, Kontrak Pemain MPL, UID | Nickname, User ID & Server ID |

#### Lima Role Standar MLBB (5v5)

| No | Role | Lane Utama | Peran Taktis Resmi |
| :---: | :--- | :--- | :--- |
| 1 | **EXP Laner** | *EXP Lane* | Memenangkan level 4 secepat mungkin untuk *zoning* saat *Turtle* pertama, berperan sebagai inisiator sekunder atau *split-pusher*. |
| 2 | **Jungler** | *Jungle* | Memegang *Retribution*, mengamankan objektif *Turtle*, *Lord*, serta *Purple/Orange Buff*, dan memimpin ritme *ganking*. |
| 3 | **Mid Laner** | *Mid Lane* | Membersihkan gelombang *minion* tengah dengan cepat untuk membuka rotasi peta serta menyediakan *burst magic damage* dan *crowd control*. |
| 4 | **Gold Laner** | *Gold Lane* | Mengumpulkan *gold* gerobak emas agar mencapai *item power spike* sebagai penyuplai *damage* utama di fase *mid-to-late game*. |
| 5 | **Roamer** | Rotasi Seluruh Peta | Membeli item *Roam*, membuka visi peta (*vision control*), melindungi *Gold/Mid Laner*, dan memimpin inisiasi *teamfight*. |

---

### 1.2 Daftar Seluruh Kebiasaan Sistem Turnamen (7 Sistem Nyata)

1. **Sistem 1A — Single Elimination (Turnamen Cepat / Kualifikasi Terbuka / Kampus):** Sistem gugur 1x paling ringkas ($N - 1$ match) untuk turnamen 1–2 hari.
2. **Sistem 1B — Group Stage (Round Robin BO3 / BO2) + Double Elimination Playoff (MSC / Kampus Besar / Standar Pro):** Fase grup berklasemen dilanjutkan play-off dua nyawa (*Upper* & *Lower Bracket*).
3. **Sistem 1C — MPL Franchise League + Hybrid 6-Team Playoff (Standar Resmi MPL ID / PH):** Liga *Double Round Robin* BO3 berbasis **1 Match Point & NGW**, disusul Playoff Hybrid 6 Tim (Play-In Single Elim untuk Seed 3–6, lalu Double Elim mulai Semifinal Upper untuk Seed 1–2 *Bye*).
4. **Sistem 1D — Swiss Stage (3-Win Lolos / 3-Loss Gugur) + Double Elimination Knockout (Standar Resmi M6 World Championship):** 16 tim bermain maksimal 5 ronde dengan eskalasi **BO1 -> BO3** berdasarkan pool rekor menang-kalah dan seeding *Buchholz*.
5. **Sistem 1E — GSL Group Stage (4 Tim Double-Elim per Grup) + Knockout Playoff (Standar ESL Snapdragon Pro Series / M4 / M5 / MSC EWC):** Setiap grup isi 4 tim tidak memakai Round Robin, melainkan mini-bracket 5 match (`M1, M2, Winners, Elimination, Decider`) sehingga hanya butuh 2 kemenangan untuk lolos dan pasti tidak ada seri poin.
6. **Sistem 1F — Gauntlet / Stepladder / King of the Hill Playoff (Sejarah MPL PH / Regional Cup):** Peringkat terbawah Playoff menantang peringkat setingkat di atasnya secara beruntun dari bawah ke atas; unggulan atas bisa mendapat *Bye* atau keunggulan seri awal (*1-0 advantage* pada format khusus).
7. **Sistem 1G — Mode Alternatif 1v1 *"By One"* Mid Lane + Aturan Khusus *Fearless Draft* (*Global Ban-Pick*):** Turnamen solo 1v1 di Mid Lane (*Custom Draft/Blind Pick*), sekaligus pembedahan aturan modern **Fearless Draft** (*hero* yang sudah dipakai tim dalam seri `BO3/BO5/BO7` tidak bisa dipilih ulang pada sisa game di seri yang sama).

---

### 1.3 Bedah Detail Setiap Sistem Turnamen

#### Sistem 1A: Single Elimination (Turnamen Cepat / Kualifikasi Terbuka)
##### Fase 1 — Playoff Single Elimination
- **Alur Fase:**
  ```text
  [Seeding 1..N (1v8, 4v5, 2v7, 3v6)] ---> [Babak Awal (BO1/BO3)] ---> [Perempat Final (BO3)] ---> [Semifinal (BO3)] ---> [Grand Final (BO5)] ---> [JUARA]
  ```
- **Struktur 1 Match:** 2 Tim 5v5. Babak 32/16 Besar umumnya **BO1** (hemat waktu) atau **BO3**; Perempat Final dan Semifinal **BO3**; Grand Final **BO5**. Sisi *Blue/Red Side* Game 1 diundi; game berikutnya tim kalah atau tim bergantian memilih sisi.
- **Pengaturan Skor & Simulasi Hitung:** Pemenang seri `BO(2k-1)` wajib meraih tepat $k$ kemenangan game (BO1=`1-0`; BO3=`2-0`/`2-1`; BO5=`3-0`/`3-1`/`3-2`). Contoh: *Garuda* menang `2-1` atas *Iron Wolves* pada BO3 -> *Garuda* memperoleh `1` poin kemenangan seri dan melaju, *Iron Wolves* langsung tersingkir.
- **Urutan Tie-Breaker:** Tidak diperlukan karena seri ganjil mustahil berakhir imbang.
- **Bentuk Bracket / Visualisasi UI:** `KanvasBagan` pohon eliminasi kiri ke kanan dengan slot `BYE` otomatis jika kuota bukan pangkat 2 (misal 12 tim).
- **Sistem Eliminasi & Syarat Lolos:** **Gugur 1x (`GUGUR_1X`)**.

---

#### Sistem 1B: Group Stage (Round Robin BO3 / BO2) + Double Elimination Playoff
##### Fase 1 — Group Stage Round Robin
- **Alur Fase:**
  ```text
  [Bagi ke 2 atau 4 Grup] ---> [Single/Double Round Robin (BO3 atau BO2)] ---> [Klasemen Match Point & NGW] ---> [Top 2/3 Lolos ke Playoff]
  ```
- **Struktur 1 Match:** 2 Tim bertanding `BO3` (wajib ada pemenang) atau `BO2` (tepat 2 game dimainkan: bisa `2-0`, `1-1`, atau `0-2` — umum pada liga Eropa/regional padat atau MSC fase grup lama).
- **Pengaturan Skor & Tabel Poin Lengkap:**

  | Varian Format Grup | Menang `2-0` | Menang `2-1` | Seri `1-1` (BO2) | Kalah `1-2` | Kalah `0-2` | Rumus Net Game Win (NGW) |
  | :--- | :---: | :---: | :---: | :---: | :---: | :--- |
  | **BO3 Komunitas / ArenaForge Grup** | **3 pts** | **3 pts** | Tidak ada | **0 pt** | **0 pt** | `GW - GL` (`+2`, `+1`, `-1`, `-2`) |
  | **BO3 Standar Pro MPL (Match Point)** | **1 MP** | **1 MP** | Tidak ada | **0 MP** | **0 MP** | `GW - GL` (`+2`, `+1`, `-1`, `-2`) |
  | **BO2 Format Poin Penuh** | **3 pts** | Tidak ada | **1 pt** | Tidak ada | **0 pt** | `GW - GL` (`+2`, `0`, `-2`) |

  - **Simulasi Hitung:** Tim A menang `2-0` dan menang `2-1` -> pada standar MPL meraih `2 MP` dan `NGW = (2+2) - (0+1) = +3`. Tim B menang `2-1` dan menang `2-1` -> juga `2 MP`, tetapi `NGW = +2`. Tim A berhak berada di atas Tim B.
- **Urutan Tie-Breaker Resmi MPL / Moonton:** `1. Match Point -> 2. Net Game Win (NGW = GW - GL) -> 3. Head-to-Head (H2H) -> 4. Game Win Percentage -> 5. Tiebreaker Match (BO1)`.
- **Visualisasi UI:** `PanelKlasemenGrup` per grup dengan kolom `#`, `Peserta`, `Main`, `M`, `S`, `K`, `GW-GL`, `NGW`, `Poin`, `Status` serta batas lolos (*cutoff line*).
- **Sistem Eliminasi & Syarat Lolos:** **Cutoff Klasemen (`CUTOFF_KLASEMEN`)** mengambil Top 2 tiap grup.

##### Fase 2 — Double Elimination Playoff (*Upper & Lower Bracket*)
- **Alur Fase:**
  ```text
  [UB-QF (BO5)] -> [UB-SF (BO5)] -> [UB-Final (BO5)] ------------------> [GRAND FINAL (BO7)]
       |                |                 |                                    ^
    (Kalah 1x)       (Kalah 1x)        (Kalah 1x)                            |
       v                v                 v                                    |
  [LB-R1 (BO5)] -> [LB-R2 Cross (BO5)] -> [LB-SF (BO5)] -> [LB-Final (BO5)] ---+
  ```
- **Struktur 1 Match:** Seluruh laga Upper & Lower Bracket **BO5** (*First to 3*); Grand Final **BO7** (*First to 4*).
- **Alur Turun *Cross-Drop* & Aturan Grand Final:** Tim kalah *UB-SF* disilangkan (*cross-drop*) melawan pemenang *LB-R1* dari sisi bracket berlawanan agar menghindari *rematch* dini. Pada regulasi Moonton modern, Grand Final BO7 **tidak memakai *Bracket Reset***; Juara Upper memperoleh *priority side selection* di Game 1 serta keuntungan jadwal istirahat.
- **Visualisasi UI:** `KanvasBagan` 2 jalur (`UPPER` dan `LOWER`) bermuara ke kartu `GF` berlabel `BO7`.
- **Sistem Eliminasi:** **Gugur 2x (`GUGUR_2X`)**.

---

#### Sistem 1C: MPL Franchise League + Hybrid 6-Team Playoff (Standar MPL ID S14–S15)
##### Fase 1 — Regular Season (*Double Round Robin BO3*, 9 Tim, 9 Pekan)
- **Alur Fase:**
  ```text
  [9 Tim Franchise] ---> [Leg 1 & Leg 2 Double Round Robin (BO3)] ---> [Klasemen 1 MP & NGW] ---> [Top 6 ke Playoff (P1-P2 Bye UB-SF, P3-P6 Play-In)]
  ```
- **Struktur & Skor:** Tiap tim menghadapi 8 lawan lain sebanyak 2 kali (`16 seri BO3` per tim). Setiap kemenangan seri bernilai **1 Match Point**, kekalahan **0 Match Point**. Tie-breaker: `Match Point -> NGW -> Head-to-Head -> Game Win % -> Tiebreaker BO1`.
- **Syarat Lolos:** Peringkat 1–2 lolos langsung ke **Semifinal Upper Bracket** (*Bye* ronde 1), Peringkat 3–6 masuk ke **Play-In Playoff**, Peringkat 7–9 tereliminasi.

##### Fase 2 — Hybrid 6-Team Playoff
- **Alur Fase:**
  ```text
  [Play-In Single Elim (BO5): Seed 3 vs 6 & Seed 4 vs 5] --(Kalah = GUGUR)--> [Menang]
                                                                                |
                                                                                v
  [UB-SF1: Seed 1 vs Pemenang PI-1 (BO5)] & [UB-SF2: Seed 2 vs Pemenang PI-2 (BO5)] ---> [Double Elimination Penuh -> GF (BO7)]
  ```
- **Aturan Khusus:** Pada Babak 1 (Play-In), kekalahan langsung menggugurkan tim (`GUGUR_1X`); mulai Babak 2 (Semifinal Upper Bracket), siapa pun yang kalah turun ke *Lower Bracket Semifinal / Lower Bracket Round 1* (`GUGUR_2X`). Format: **BO5**, Grand Final **BO7**.

---

#### Sistem 1D: Swiss Stage (3-Win / 3-Loss) + Playoff (Standar Resmi M6 World Championship)
##### Fase 1 — Swiss Stage (16 Tim, Maksimal 5 Ronde)
- **Alur Fase:**
  ```text
  [R1: 0-0 (BO1)] -> [R2: 1-0 & 0-1 (BO1)] -> [R3: 2-0(BO3) / 1-1(BO1) / 0-2(BO3)] -> [R4: 2-1 & 1-2 (BO3)] -> [R5: 2-2 (BO3)] -> [8 Tim Lolos (3-0, 3-1, 3-2)]
  ```
- **Struktur 1 Match:**
  - Pertandingan non-penentuan (`0-0`, `1-0`, `0-1`, `1-1`) memakai **BO1** agar tempo cepat.
  - Seluruh pertandingan penentuan lolos ke Playoff atau eliminasi (`2-0`, `0-2`, `2-1`, `1-2`, `2-2`) wajib memakai **BO3** demi keadilan kompetitif.
- **Aturan Pairing & Tie-Breaker:** Dilarang mengulang pertemuan lawan yang sama (*no rematch*). Tim yang meraih **3 Kemenangan** langsung berhenti bermain dan lolos ke Playoff; tim yang menderita **3 Kekalahan** langsung gugur. Penentuan seeding Playoff (`3-0` vs `3-2`, dst.) diurutkan berdasar: `1. Rekor W-L -> 2. Buchholz Score (selisih W-L semua lawan) -> 3. Head-to-Head -> 4. Net Game Win / Win %`.

##### Fase 2 — Knockout Stage (8 Tim Double Elimination)
- **Alur & Skor:** 8 tim lolos (`3-0` bertemu `3-2`) bermain *Double Elimination* **BO3** (ronde pembuka opsional) / **BO5**, dan Grand Final **BO7**.

---

#### Sistem 1E: GSL Group Stage (4 Tim Double-Elim per Grup) + Knockout (ESL SPS / M4 / M5 / MSC)
##### Fase 1 — GSL Group Stage (*4 Tim per Grup, 5 Match per Grup*)
- **Alur Fase:**
  ```text
  [M1: Seed 1 vs 4] & [M2: Seed 2 vs 3] --(Menang)--> [WINNERS MATCH] --(Menang)--> [LOLOS (Seed 1 Grup)]
          |                                                  |
      (Kalah)                                             (Kalah)
          v                                                  v
  [ELIMINATION MATCH] --(Menang)--> [DECIDER MATCH (Pemenang Elim vs Kalah Winners)] --(Menang)--> [LOLOS (Seed 2 Grup)]
          |                                                  |
      (Kalah)                                             (Kalah)
          v                                                  v
      [GUGUR #4]                                         [GUGUR #3]
  ```
- **Struktur 1 Match:** 2 Tim per match memakai format **BO3** (atau `M1/M2 BO1` lalu `Winners/Elim/Decider BO3` pada kualifikasi padat).
- **Keunggulan Sistem:** Mustahil terjadi imbang klasemen (*three-way tie*), karena setiap grup tepat mengeluarkan 2 pemenang (Juara Grup = Menang `WINNERS MATCH`; Runner-up Grup = Menang `DECIDER MATCH`) hanya lewat 5 pertandingan per grup!
- **Visualisasi UI:** `PanelGslGroup` memperlihatkan bagan mini 5 kartu per grup lengkap dengan label `Seed 1 Lolos`, `Seed 2 Lolos`, dan `Gugur`.

##### Fase 2 — Knockout Playoff (Single / Double Elimination BO5 & GF BO7)
Juara Grup bertemu Runner-up Grup lain dalam format BO5 -> Grand Final BO7.

---

#### Sistem 1F: Gauntlet / Stepladder (*King of the Hill*) Playoff
##### Fase Tunggal atau Fase Akhir — Gauntlet (4–6 Tim Teratas)
- **Alur Fase:**
  ```text
  [Match 1: Seed 5 vs Seed 4] --(Menang)--> [Match 2: Pemenang M1 vs Seed 3] --(Menang)--> [Match 3: Pemenang M2 vs Seed 2] --(Menang)--> [Grand Final: Pemenang M3 vs Seed 1]
  ```
- **Struktur 1 Match & Skor:** Setiap laga seri **BO5** (Grand Final **BO7**). Peringkat 1 Regular Season mendapat hak istimewa langsung menunggu di Grand Final (*king seat*). Beberapa turnamen memberi *1-0 game advantage* atau *priority side selection* bagi unggulan atas.
- **Visualisasi UI:** `KanvasBagan` mode *Stepladder* yang menanjak satu anak tangga ke kanan di setiap ronde.
- **Sistem Eliminasi:** Gugur 1x di tiap anak tangga; penantang yang terus menang dari dasar dapat merebut takhta juara.

---

#### Sistem 1G: Mode Alternatif *1v1 "By One"* Mid Lane & Aturan *Fearless Draft* (*Global Ban-Pick*)
##### Varian Mode Solo (`1v1 By One`)
- **Peserta:** Solo (`1v1`), `0` cadangan.
- **Struktur & Kondisi Menang:** Kedua pemain masuk mode *Custom Draft / Blind Pick 1v1* di peta *Land of Dawn* (jalur *Mid Lane* saja; dilarang mengambil *Jungle* atau membunuh *minion* di *EXP/Gold Lane*). Kemenangan 1 game dicapai jika syarat berikut terpenuhi lebih dulu (diterapkan sesuai juknis panitia): **(1) First Blood** (1 kill pertama — mode kilat), **(2) Target Kill** (misal 2 atau 3 eliminasi), atau **(3) First Turret** (menghancurkan *outer turret Mid Lane* lawan). Format turnamen: **Single Elimination BO1 / BO3 (Semifinal & Final BO3)** dengan batas waktu maksimal per game `8–10 menit` (jika seri saat waktu habis, dihitung selisih *gold* tertinggi).
##### Aturan Khusus *Fearless Draft / Global Ban-Pick* (Untuk Seri BO3/BO5/BO7)
- **Mekanisme Resmi:** Pada kompetisi seri multi-game yang mengaktifkan **Fearless Draft**, setiap *hero* yang sudah dipilih oleh Tim A dalam satu game **terkunci permanen dan tidak boleh dipilih ulang oleh Tim A** pada game-game berikutnya di seri pertandingan yang sama (varian *Full Global Ban* mengunci hero tersebut bagi **kedua** tim). Pada seri *BO7* Game ke-7, puluhan *hero* telah terkunci sehingga menuntut kedalaman *hero pool* maksimal dari kelima pemain. Dalam ArenaForge, aturan ini dicatat sebagai flag tambahan `FEARLESS_DRAFT` pada fase Knockout.

---

### 1.4 Contoh Skenario Singkat (Mini-Simulasi 16 Tim — GSL Group Stage ke Double Elimination)
1. **Peserta:** 16 tim dibagi ke 4 Grup GSL (`Grup A, B, C, D`, masing-masing 4 tim).
2. **Fase 1 (GSL Grup A — BO3):**
   - `GA-M1`: *Garuda Esports* (Seed 1) `2-0` *Nova Vanguard* (Seed 4).
   - `GA-M2`: *Phoenix Rising* (Seed 2) `2-1` *Rex Regum Academy* (Seed 3).
   - `GA-WIN`: *Garuda Esports* `2-1` *Phoenix Rising* -> **Garuda Esports LOLOS sebagai Juara Grup A (Seed 1)**.
   - `GA-ELIM`: *Rex Regum Academy* `2-0` *Nova Vanguard* -> *Nova* **GUGUR (#4)**.
   - `GA-DEC`: *Phoenix Rising* `2-0` *Rex Regum Academy* -> **Phoenix Rising LOLOS sebagai Runner-up A**, *RRA* **GUGUR (#3)**.
3. **Fase 2 (Knockout 8 Tim — Double Elimination BO5, Grand Final BO7):**
   - 8 wakil dari Grup A–D beradu di Upper & Lower Bracket. *Garuda Esports* lolos ke Grand Final dari Upper Bracket dan menundukkan juara Lower Bracket *Phoenix Rising* dengan skor `4-2` pada seri BO7 (mengaktifkan aturan *Fearless Draft*).

---

## Bab 2: Free Fire (FF) — *PIC: Viter*

**Referensi Resmi:** Rulebook resmi *Free Fire World Series (FFWS Global Finals & FFWS SEA)*, *Free Fire Master League (FFML)*, *Free Fire Nusantara Series (FFNS)*, *FFWS Clash Squad Finals*, dokumentasi Liquipedia Free Fire, serta standar turnamen komunitas & platform turnamen online Indonesia.

### 2.1 Identitas Peserta, Roster & Role

Free Fire tidak hanya mempertandingkan mode utama **Battle Royale Squad (4v4, 12 Tim / 48 Pemain)**, melainkan juga memiliki sirkuit resmi tingkat dunia dan komunitas untuk mode **Clash Squad (4v4 taktis berbasis ekonomi)**, **Lone Wolf (1v1 / 2v2 jarak dekat di Iron Cage)**, serta **Battle Royale Solo (48 Pemain)** dan **Duo (24 Tim)**.

| Atribut Kompetisi | BR Squad 4v4 (*FFWS / FFML / Kampus*) | Clash Squad 4v4 (*FFWS CS / Cup*) | Lone Wolf (`1v1` / `2v2`) | BR Solo 48P & Duo 24T |
| :--- | :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Tim (`TIM`) | Tim (`TIM`) | Solo (`1v1`) atau Tim (`2v2`) | Solo (`SOLO`) atau Tim Duo (`TIM 2v2`) |
| **Pemain Inti per Match** | 4 pemain per tim (12 tim = 48 pemain/lobby) | 4 pemain per tim (2 tim berhadapan) | 1 pemain (1v1) atau 2 pemain (2v2) | 1 pemain (48/lobby) atau 2 pemain (24 tim/lobby) |
| **Batas Cadangan** | 1 cadangan resmi FFWS (maks. 2 cadangan di kampus) | 1 cadangan (tukar antar-map BO3/BO5) | `0` (1v1) atau `0–1` (2v2) | `0` cadangan |
| **Role Standar** | *Rusher*, *Support*, *Sniper*, *Flanker/IGL* | *Entry Fragger*, *Grenadier/Support*, *Rifler*, *IGL* | *All-rounder Duelist* | *Solo Survivalist / Duo Fragger-Support* |

---

### 2.2 Daftar Seluruh Kebiasaan Sistem Turnamen (7 Sistem Nyata)

1. **Sistem 2A — Kualifikasi Pot / Grup (12 Tim/Lobby) ke Grand Final (Standar Kampus & Komunitas 24–36 Tim):** Memecah 24 atau 36 tim ke 2–3 Pot isi 12 tim lalu mengambil peringkat teratas tiap Pot menuju Grand Final 12 tim.
2. **Sistem 2B — FFWS Circuit 3 Fase: Knockout Stage (18 Tim / 3 Grup) lalu *Point Rush* lalu Grand Final *Champion Rush* (Standar Resmi FFWS 2024–2026):** Sirkuit pro puncak Garena dengan bonus *Headstart Points* dan syarat penguncian gelar via ambang `80`/`110` poin + *Booyah*.
3. **Sistem 2C — Direct Final / Akumulasi 6 Match (12 Tim Langsung):** Format 1 hari untuk tepat 12 squad tanpa kualifikasi awal.
4. **Sistem 2D — FFML / FFNS League Points Conversion -> Play-Ins (36 Tim) -> Grand Final:** Liga mingguan di mana akumulasi performa harian/mingguan dikonversi menjadi *League Points* (peringkat mingguan), sementara tim di luar tiket langsung bertarung di *Play-Ins* 3 grup isi 12.
5. **Sistem 2E — Mode Alternatif Pro: Clash Squad (CS) 4v4 (*Swiss Stage* / *Double Elimination BO3/BO5*):** Mode taktis 4 lawan 4 beronde (*First to 4* atau *First to 7* rounds per map) yang juga memiliki kejuaraan dunia resmi FFWS CS.
6. **Sistem 2F — Mode Alternatif Komunitas: *Lone Wolf* `1v1` & `2v2` (*Single/Double Elimination*):** Duel cepat *Iron Cage* berformat *First to 5/7* ronde senjata simetris.
7. **Sistem 2G — Mode Alternatif Battle Royale: Solo (48 Pemain/Lobby) & Duo (24 Tim/Lobby):** Turnamen platform online/komunitas menggunakan skala *Placement Point* 48 slot atau 24 slot + `+1 poin/kill`.

---

### 2.3 Bedah Detail Setiap Sistem Turnamen

#### Tabel Placement Point Resmi FFWS 12 Tim (Sistem 2A, 2B, 2C, 2D)

| Peringkat (#) | Status | Placement Point Resmi FFWS | Elimination Point |
| :---: | :--- | :---: | :---: |
| **#1** | **Booyah! (Juara Match)** | **12** | `+1 poin / kill` |
| **#2** | Posisi 2 | **9** | `+1 poin / kill` |
| **#3** | Posisi 3 | **8** | `+1 poin / kill` |
| **#4** | Posisi 4 | **7** | `+1 poin / kill` |
| **#5** | Posisi 5 | **6** | `+1 poin / kill` |
| **#6** | Posisi 6 | **5** | `+1 poin / kill` |
| **#7** | Posisi 7 | **4** | `+1 poin / kill` |
| **#8** | Posisi 8 | **3** | `+1 poin / kill` |
| **#9** | Posisi 9 | **2** | `+1 poin / kill` |
| **#10** | Posisi 10 | **1** | `+1 poin / kill` |
| **#11** | Posisi 11 | **0** | `+1 poin / kill` |
| **#12** | Posisi 12 | **0** | `+1 poin / kill` |

**Rumus Skor:** $\text{Skor Match} = \text{Placement Point}(\text{Rank } 1\text{–}12) + (\text{Jumlah Kill} \times 1)$.  
**Urutan Tie-Breaker Resmi FFWS:** `1. Total Poin -> 2. Jumlah Booyah (#1) -> 3. Total Kill Points -> 4. Peringkat Placement Match Terakhir` *(catatan: varian komunitas/S.U.P.E.R kadang menyisipkan Total Placement Points di antara Booyah dan Kill)*.

---

#### Sistem 2A: Kualifikasi Pot 12 Tim -> Grand Final
- **Fase 1 (Kualifikasi 2 Pot x 12 Tim = 24 Tim):** `4–6 match/Pot` (Bermuda, Purgatory, Alpine, Kalahari, NeXTerra). Cutoff: **Top 6 tiap Pot** lolos (`CUTOFF_KLASEMEN`), reset ke `0` poin. Visualisasi: `PanelLobbyPot` terpisah per Pot dengan garis batas lolos di bawah peringkat #6.
- **Fase 2 (Grand Final 12 Tim):** `6 match` dalam 1 hari penuh. Juara ditentukan dari Total Poin tertinggi + urutan tie-breaker FFWS.

#### Sistem 2B: FFWS Circuit 3 Fase (*Knockout -> Point Rush -> Grand Final Champion Rush*)
##### Fase 1 — Knockout Stage (18 Tim dalam 3 Grup @ 6 Tim)
- **Alur:** `[Grup A, B, C @ 6T] -> [Cross-Group A+B, B+C, A+C (12T/Lobby), 6 Match/Hari] -> [Klasemen Gabungan 18T -> Top 12 Lolos]`.

##### Fase 2 — Point Rush (12 Tim, 6–12 Match)
- **Alur:** `[12 Finalis] -> [Main 6 Match (atau 2 Hari x 6 Match)] -> [Klasemen Akhir Point Rush] -> [Konversi ke Headstart Points Grand Final]`.
- **Tabel Konversi *Headstart Points* Resmi:**
  `#1 = +10 pts`, `#2 = +7 pts`, `#3 = +5 pts`, `#4 = +3 pts`, `#5 = +2 pts`, `#6 = +1 pt`, `#7–#12 = 0 pt`. *(Tidak ada eliminasi di fase ini; seluruh 12 tim melaju sambil membawa modal awal Headstart).*

##### Fase 3 — Grand Final (*Champion Rush Format*)
- **Alur:**
  ```text
  [Modal Headstart Points] ---> [Kumpulkan Poin hingga >= Ambang Champion Rush (80 SEA / 110 Global)] ---> [Status: CHAMPION RUSH ELIGIBLE] ---> [Raih Booyah #1 Berikutnya] ---> [JUARA LANGSUNG & TURNAMEN BERAKHIR]
  ```
- **Mekanisme & Batas Keamanan:** Begitu total poin tim (`Headstart + Grand Final`) menyentuh/melampaui **80 poin** (FFWS SEA/regional) atau **110 poin** (FFWS Global Finals), tim berstatus *Eligible* pada match-match selanjutnya. Tim *Eligible* pertama yang meraih **Booyah (#1)** di match berikutnya langsung menyegel gelar Juara dan turnamen dihentikan! Jika sampai **batas maksimal 8–10 match** belum ada tim *Eligible* meraih Booyah, juara ditentukan oleh Total Poin tertinggi + tie-breaker FFWS.

#### Sistem 2C: Direct Final 12 Tim
Satu fase lobby utama isi 12 tim bertanding **6 match** dengan tabel poin FFWS 1–12.

#### Sistem 2D: FFML / FFNS *League Points Conversion -> Play-Ins (36 Tim)*
- **Fase 1 — League Weekdays & League Points:** Tim bertanding lintas grup selama beberapa pekan. Selain total poin harian, klasemen mingguan memberi konversi **League Points** tetap per peringkat minggu (misal `#1 = 20 LP`, `#2 = 17 LP`, menurun hingga `#12 = 1 LP`) untuk menjaga persaingan tetap terbuka antar-pekan.
- **Fase 2 — Play-Ins (36 Tim -> 3 Grup x 12 Tim):** Tim peringkat menengah bertarung 6 match di masing-masing grup; Top 2–4 tiap grup mengisi sisa tiket Grand Final 12 tim.

#### Sistem 2E: Mode Alternatif Pro — *Clash Squad (CS) 4v4* (*First to 4 / 7 Rounds*)
- **Peserta:** Tim `4v4` (`TIM`, 4 inti + 1 cadangan). Tidak menggunakan lobby 12 tim melainkan duel langsung **2 Tim** per pertandingan.
- **Struktur 1 Match:** Ekonomi ronde (*Cash* untuk beli senjata dan *Gloo Wall*).
  - **Varian Reguler / Kualifikasi:** *First to 4 rounds* (`4-0` s/d `4-3`, max 7 ronde) per map dalam seri **BO3** (menang 2 map) atau **BO5**.
  - **Varian Puncak (*Clash Squad Grand Final*):** *First to 7 rounds* (*tiebreak* kemenangan selisih 2 ronde jika perlu) dalam seri **BO5** / **BO7**.
- **Format Turnamen:** Memakai **Swiss Stage (4–5 Ronde)** di fase grup FFWS CS lalu **Single/Double Elimination Bracket** (`GUGUR_1X` / `GUGUR_2X`).
- **Skor & Tie-Breaker:** Menang seri `1` (atau `3` di grup), tie-breaker memakai **Selisih Ronde Menang-Kalah (*Round Difference* = `RW - RL`)**, identik secara mekanisme dengan `SkorBO`.

#### Sistem 2F: Mode Alternatif Komunitas — *Lone Wolf* `1v1` & `2v2`
- **Peserta:** `1v1 Solo` atau `2v2 Duo` pada peta simetris *Iron Cage*.
- **Aturan Main:** Setiap ronde kedua pihak bergantian memilih senjata yang dipakai bersama. Pemenang map adalah peraih **5 ronde** lebih dulu (*First to 5* atau *First to 7* di Final). Format turnamen: **Single / Double Elimination** (`BO1` babak awal, `BO3` Semifinal/Final).

#### Sistem 2G: Mode Alternatif Battle Royale — Solo (48 Pemain) & Duo (24 Tim)
- **Struktur 1 Lobby:** `48 pemain Solo` atau `24 tim Duo` turun bersama dalam 1 match di peta Bermuda/Purgatory/Alpine.
- **Tabel Placement Point Skala Solo 48 Pemain (Standar Platform Turnamen Online) + `+1 poin/kill`:**

  | Peringkat Finis | Placement Point | Peringkat Finis | Placement Point |
  | :---: | :---: | :---: | :---: |
  | **#1 (Booyah)** | **20** | **#11 – #15** | **4** |
  | **#2** | **16** | **#16 – #20** | **3** |
  | **#3** | **14** | **#21 – #25** | **2** |
  | **#4** | **12** | **#26 – #35** | **1** |
  | **#5** | **10** | **#36 – #48** | **0** |
  | **#6 – #10** | **6** | **Per Kill (All Rank)** | **`+1 poin / kill`** |

  *(Untuk **Duo 24 Tim**: peringkat `#1 = 15`, `#2 = 12`, `#3 = 10`, `#4 = 8`, `#5 = 7`, `#6 = 6`, `#7 = 5`, `#8 = 4`, `#9 = 3`, `#10 = 2`, `#11–#15 = 1`, `#16–#24 = 0`, ditambah `+1 poin/kill`)*.
- **Urutan Tie-Breaker:** Sama (`Total Poin -> Jumlah Booyah -> Total Kill -> Placement Match Terakhir`).

---

### 2.4 Contoh Skenario Singkat (Mini-Simulasi 12 Tim — Point Rush ke Champion Rush 80 Poin)
1. **Point Rush (6 Match):** *Phoenix Squad* finis `#1` (+10 Headstart), *Garuda Strike* `#2` (+7 Headstart), *Night Owls FF* `#3` (+5 Headstart).
2. **Grand Final Champion Rush (Ambang 80 Poin):**
   - Setelah Match 4, *Phoenix Squad* mengumpulkan `70 pts` (`10 + 60`) dan *Garuda Strike* mengumpulkan `81 pts` (`7 + 74` -> **Champion Rush Eligible!**).
   - Di Match 5, *Night Owls FF* (baru 65 pts) merebut Booyah (+12 + 6K -> `83 pts`, kini juga *Eligible*), sedangkan *Garuda Strike* finis `#3` (`+8 + 5K = 94 pts`). Turnamen lanjut karena pemenang Match 5 belum *Eligible* sebelum Match 5 dimulai.
   - Di Match 6, *Garuda Strike* meraih **Booyah (#1)** dengan 7 kill (`113 pts`) -> **Garuda Strike langsung menjadi Juara Resmi FFWS**!

---

## Bab 3: PUBG Mobile (PUBGM) — *PIC: Fahri*

**Referensi Resmi:** Rulebook resmi *PUBG Mobile Global Championship (PMGC)*, *PUBG Mobile Super League (PMSL SEA/EMEA/Americas)*, *PUBG Mobile World Cup (PMWC)*, *PMNC*, *SEA Games Esports PUBG Mobile Rules*, standar **S.U.P.E.R (Standard and Universal PUBG Esports Ruleset)** KRAFTON / Level Infinite, serta Liquipedia PUBG Mobile.

### 3.1 Identitas Peserta, Roster & Role

Selain mode utama **Squad TPP Battle Royale (16 Tim / 64 Pemain)**, skena resmi dan global PUBG Mobile juga mempertandingkan **PMGC/Community TDM 4v4 (*Warehouse / Ultimate Arena*)**, **SEA Games Individual Battle Royale (Solo 60–64 Pemain)**, serta **Duo Battle Royale (32 Tim)**.

| Atribut Kompetisi | BR Squad 4v4 (*PMGC / PMSL / Kampus*) | TDM 4v4 *Warehouse* (Tiebreaker/Arena) | Individual BR *Solo SEA Games* | BR Duo (32 Tim) |
| :--- | :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Tim (`TIM`) | Tim (`TIM`) | Solo (`SOLO`) | Tim Duo (`TIM 2v2`) |
| **Pemain Inti per Match** | 4 pemain (16 tim = 64 pemain/lobby) | 4 pemain vs 4 pemain (2 tim) | 1 pemain (60–64 pemain/lobby; maks. 6 atlet/negara) | 2 pemain (32 tim/lobby) |
| **Batas Cadangan** | 1–2 cadangan + Coach/Manager | 1 cadangan antar-match | `0` cadangan | `0` cadangan |
| **Role Standar** | *IGL*, *Fragger/Rusher*, *Support*, *Scout/Sniper* | *Assaulter M416*, *Peek Cover*, *Trade Fragger*, *Caller* | *Solo Macro Navigator* | *IGL/Driver*, *DMR/Fragger* |

---

### 3.2 Daftar Seluruh Kebiasaan Sistem Turnamen (7 Sistem Nyata)

1. **Sistem 3A — Group Stage Rotasi 3 Grup (24 Tim: `A+B`, `B+C`, `A+C`) ke Grand Final 16 Tim (PMSL / PMWC / PMNC):** Menjaga setiap lobby tetap penuh 16 tim meski jumlah peserta 24 tim.
2. **Sistem 3B — Direct Final / Akumulasi Match 16 Tim (S.U.P.E.R):** Satu lobby 16 tim memainkan 5–6 match akumulasi poin tanpa eliminasi tengah jalan.
3. **Sistem 3C — Grand Final *Smash Rule* / Match Point (PMSL SEA & PMGC Final Day):** Menetapkan ambang dinamis (`Poin Rank #1 setelah Match Penanda + 10 Poin`) + syarat wajib WWCD dalam batas maksimal 8 match.
4. **Sistem 3D — PMGC Multi-Stage 48 Tim & *The Gauntlet* (Group Stage 3x16 -> Survival Stage 24 Tim -> Last Chance 16 Tim -> Grand Finals 16 Tim):** Sirkuit dunia penuh dengan jalur degradasi berjenjang (*Safety Net Stages*).
5. **Sistem 3E — PMSL Weekly League Stage + *Super Weekend* + *Headstart Points*:** Setiap pekan tim bertanding di Group Stage demi tiket 16 tim ke *Super Weekend*, di mana poin *Super Weekend* diakumulasi untuk klasemen akhir & modal *Headstart* Grand Final.
6. **Sistem 3F — Mode Alternatif Arena: TDM 4v4 *Warehouse* (`BO3`, First to 15 / First to 40):** Dipakai resmi di *PMGC Tiebreaker* maupun turnamen arena jarak dekat dengan senjata kunci M416, tanpa *slide*, tanpa iPad/emulator.
7. **Sistem 3G — Mode Alternatif BR: *Solo Individual* (Standar SEA Games 60P) & *Duo* (32 Tim) + Perbandingan S.U.P.E.R Modern vs Legacy v1.**

---

### 3.3 Bedah Detail Setiap Sistem Turnamen

#### Tabel Placement Point Resmi S.U.P.E.R (16 Tim/Lobby — Modern vs Legacy v1)

| Peringkat (#) | Status | Placement Point **S.U.P.E.R Modern** (Standar Aktif) | Placement Point **S.U.P.E.R Legacy v1** (Varian Klasik 2019–2021) | Elimination Point |
| :---: | :--- | :---: | :---: | :---: |
| **#1** | **WWCD** | **10** | **15** | `+1 poin / elim` |
| **#2** | Posisi 2 | **6** | **12** | `+1 poin / elim` |
| **#3** | Posisi 3 | **5** | **10** | `+1 poin / elim` |
| **#4** | Posisi 4 | **4** | **8** | `+1 poin / elim` |
| **#5** | Posisi 5 | **3** | **6** | `+1 poin / elim` |
| **#6** | Posisi 6 | **2** | **4** | `+1 poin / elim` |
| **#7** | Posisi 7 | **1** | **2** | `+1 poin / elim` |
| **#8** | Posisi 8 | **1** | **1** | `+1 poin / elim` |
| **#9** | Posisi 9 | **0** | **1** | `+1 poin / elim` |
| **#10** | Posisi 10 | **0** | **1** | `+1 poin / elim` |
| **#11** | Posisi 11 | **0** | **1** | `+1 poin / elim` |
| **#12** | Posisi 12 | **0** | **1** | `+1 poin / elim` |
| **#13** | Posisi 13 | **0** | **0** | `+1 poin / elim` |
| **#14** | Posisi 14 | **0** | **0** | `+1 poin / elim` |
| **#15** | Posisi 15 | **0** | **0** | `+1 poin / elim` |
| **#16** | Posisi 16 | **0** | **0** | `+1 poin / elim` |

**Rumus Skor S.U.P.E.R:** $\text{Skor Match} = \text{Placement}(1\text{–}16) + (\text{Eliminasi} \times 1)$.  
**Urutan Tie-Breaker Resmi S.U.P.E.R:** `1. Total Poin -> 2. Total WWCD (#1) -> 3. Total Placement Points -> 4. Total Elimination Points -> 5. Peringkat Match Terakhir`.

---

#### Sistem 3A: Group Stage Rotasi 3 Grup (24 Tim) ke Grand Final 16 Tim
- **Fase 1 (Group Stage Rotasi A/B/C):** 24 tim dibagi ke Grup A (8T), Grup B (8T), Grup C (8T). Lobby diisi bergiliran `A+B`, `B+C`, `A+C` sehingga selalu 16 tim/lobby (total 6–18 match; setiap tim bermain jumlah match sama persis). Semua hasil tergabung ke **1 klasemen global 24 tim**; **Top 16 lolos** (`CUTOFF_KLASEMEN`), peringkat 17–24 gugur.
- **Fase 2 (Grand Final 16 Tim):** 6–18 match di lobby utama. Pemenang ditentukan oleh total poin tertinggi + tie-breaker S.U.P.E.R.

#### Sistem 3B: Direct Final 16 Tim (Komunitas & Kampus)
Satu fase lobby tunggal berisi 16 tim bertanding **5–6 match** dengan tabel S.U.P.E.R Modern.

#### Sistem 3C: Grand Final *Smash Rule* / Match Point (PMSL SEA & PMGC Final Day)
- **Alur:** `[Match Awal Reguler (1..M)] -> [Tetapkan Ambang: Poin Rank #1 + 10 Poin] -> [Status: MATCH POINT ELIGIBLE] -> [Eligible Meraih WWCD] -> [JUARA & BERHENTI]` (cap maks. **8 match** pada hari final; bila habis tanpa pemenang *Eligible* WWCD, juara diambil dari Total Poin tertinggi).
- **Simulasi Hitung:** Setelah Match 12 (Hari 2), Rank #1 punya `112 pts`. Ambang Smash Rule = `112 + 10 = 122 pts`. Tim yang menyentuh `122+ pts` berstatus *Eligible*; begitu tim *Eligible* meraih WWCD di match berikutnya, Grand Final selesai detik itu juga.

#### Sistem 3D: PMGC Multi-Stage 48 Tim & *The Gauntlet*
Format kejuaraan dunia 4 fase dengan jaring pengaman berlapis (*Survival* dan *Last Chance*):
```text
[Stage 1: Group Stage (48 Tim -> 3 Grup @ 16 Tim, masing-masing 24 Match)]
   |-- Rank #1 - #3 tiap grup (9 Tim) -----------------------> [GRAND FINALS 16 TIM (+ Host Seed)]
   |-- Rank #4 - #11 tiap grup (24 Tim) ---> [Stage 2: Survival Stage (3 Grup @ 8T, 18 Match Rotasi -> Top 16)]
   '-- Rank #12 - #16 tiap grup (15 Tim) -> [GUGUR]                             |
                                                                                v
                                                          [Stage 3: Last Chance (16 Tim, 12 Match -> Top 6)] ---> [GRAND FINALS]
                                                                                |
                                                                            (Rank #7-#16) -> [GUGUR]
```
*(Pada format **The Gauntlet** PMGC edisi terbaru, unggulan utama memasuki turnamen lewat liga *Gauntlet* singkat di awal sebelum dipisahkan antara tiket langsung Grand Final dan penurunan ke Group Stage).*

#### Sistem 3E: PMSL League Stage + *Super Weekend* + *Headstart Points*
- **Alur:** `[Weekdays Group Stage (24 Tim Rotasi)] -> [Top 16 Mingguan Masuk SUPER WEEKEND] -> [Akumulasi Poin Super Weekend 3 Pekan] -> [Konversi Rank Top 16 ke Headstart Points Grand Finals]`.
- **Aturan Penting:** Poin hari kerja hanya menjadi tiket saringan ke *Super Weekend*; klasemen liga dihitung dari *Super Weekend*, lalu dikonversi menjadi bonus *Headstart* pada Grand Finals (meski pada klasemen poin sirkuit kualifikasi PMGC tahunan, *Headstart Points* dikecualikan agar adil).

#### Sistem 3F: Mode Alternatif Arena — TDM 4v4 *Warehouse* (Tiebreaker Resmi PMGC / Arena Cup)
- **Struktur 1 Match:** 2 Tim 4v4 di map **Warehouse**, seri **BO3**.
- **Aturan Kunci Kompetisi:** Senjata wajib **M416** (tanpa senjata *shotgun/LMG* pemicu ketidakseimbangan), *slide* dimatikan, pemulihan HP otomatis khusus dinonaktifkan. Kemenangan 1 game diraih saat tim pertama menyentuh **15 eliminasi** (aturan tiebreaker cepat PMGC dalam **5 menit**) atau **40 eliminasi** (standar TDM Arena komunitas dalam 10 menit).
- **Skor & Format Turnamen:** Memakai **Single/Double Elimination (`SKOR_BO`)** dengan pemenang BO3 (`2-0` atau `2-1`) melaju.

#### Sistem 3G: Mode Alternatif BR — Individual Solo (SEA Games 60P) & Duo (32 Tim)
- **Struktur Solo Individual SEA Games:** `60–64 pemain Solo` (1 negara mengirim maksimal 6 pemain sebagai slot tunggal), bertanding **8 match dalam 1 hari**.
- **Tabel Placement Point SEA Games Individual (Skala Puncak `20` Poin + `+1/kill`):**

  | Peringkat Finis | Placement Point | Peringkat Finis | Placement Point |
  | :---: | :---: | :---: | :---: |
  | **#1 (WWCD)** | **20** | **#11 – #15** | **4** |
  | **#2** | **16** | **#16 – #20** | **3** |
  | **#3** | **15** | **#21 – #30** | **2** |
  | **#4** | **13** | **#31 – #40** | **1** |
  | **#5** | **11** | **#41 – #64** | **0** |
  | **#6 – #10** | **8 s/d 5** (turun 1 per posisi) | **Per Eliminasi** | **`+1 poin / kill`** |

  *(Untuk **Duo 32 Tim**: skala `15, 12, 10, 8, 7, 6, 5, 4, 3, 2, 1, 1, 0...` + `+1/kill`)*.

---

### 3.4 Contoh Skenario Singkat (Mini-Simulasi PMGC 48 Tim Menuju 16 Finalis)
1. **Group Stage:** 48 tim tersebar di Grup Hijau, Merah, Kuning (@ 16 tim). Peringkat 1–3 masing-masing grup (**9 tim**) langsung mengunci tiket Grand Finals; peringkat 12–16 (**15 tim**) langsung gugur.
2. **Survival Stage (24 Tim):** 24 tim peringkat #4–#11 dibagi menjadi 3 grup @ 8 tim dan bermain rotasi 18 match (`A+B`, `B+C`, `A+C`). *Nusantara Alpha* finis #4 dengan `112 pts`, lolos ke Last Chance bersama 15 tim lain (Top 16); posisi #17–#24 gugur.
3. **Last Chance (16 Tim, 12 Match):** *Nusantara Alpha* mempertahankan posisi #5 (`88 pts`, `2 WWCD`) -> masuk **Top 6** dan resmi mengamankan 6 tiket terakhir menuju Grand Finals (9 dari Group Stage + 6 dari Last Chance + 1 Host Invite = **16 Finalis Grand Finals**).

---

## Bab 4: Magic Chess: Go Go (MCGG) — *PIC: Randi*

**Referensi Resmi:** Regulasi turnamen resmi *Magic Chess: Go Go* Moonton (**Magic Chess: Go Go Rising Stars / MRS**, **GO1 World Championship** Januari 2026 Jakarta, **33rd SEA Games Demonstration Circuit**), dokumentasi Liquipedia Lab Wiki, standar turnamen *Auto-Battler* 8 pemain (*MCGG / TFT Esports*), serta aturan *Community Cup* mode **2v2 & 4v4 Squad Points**.

### 4.1 Identitas Peserta, Roster & Atribut Wajib

Mode utama *Magic Chess: Go Go* adalah **Solo Free-for-All (FFA) 8 pemain per lobby**, namun Moonton dan komunitas juga mengadaptasi permainan menjadi **Mode Beregu 2v2 Duos** (`4 tim x 2 pemain` per lobby) dan **4v4 Team Fight / Squad Lobby** (`2 tim x 4 pemain` memenuhi 1 lobby penuh).

| Atribut Kompetisi | Mode Utama: Solo FFA (*MRS / GO1*) | Mode Alternatif: Duos (`2v2` Squad Points) | Mode Alternatif: Squad (`4v4` Team Fight) |
| :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Solo (`SOLO`) | Tim Duo (`TIM`: `2 pemain inti`) | Tim Squad (`TIM`: `4 pemain inti`) |
| **Komposisi 1 Lobby** | 8 pemain individu | 4 tim berpasangan (8 pemain total) | 2 tim bertarung serentak (8 pemain total) |
| **Batas Cadangan** | `0` cadangan | `0–1` cadangan antar-ronde | `0–1` cadangan antar-ronde |
| **Atribut Wajib Daftar** | **Nickname In-Game**, **In-Game UID**, **Server ID**, Nama Lengkap | Nama Tim + UID & Server ID seluruh anggota | Nama Squad + UID & Server ID 4 pemain |
| **Aturan Commander** | Bebas pilih *Commander* legal di patch aktif | Koordinasi *Commander* & *Gold Economy* antar-partner | Pembagian peran ekonomi *early tempo* vs *late carry* |

---

### 4.2 Daftar Seluruh Kebiasaan Sistem Turnamen (6 Sistem Nyata)

1. **Sistem 4A — Multi-Lobby Cutoff (16 / 32 Pemain -> Top 4 tiap Lobby Lolos -> Final 8P):** Membagi peserta ke beberapa lobby 8P untuk bermain 3–4 ronde lalu memotong 50% teratas.
2. **Sistem 4B — Point Accumulation / Swiss-Lobby *Snake Reseed*:** Setiap 1–2 ronde, pemain dikelompokkan ulang ke lobby baru menggunakan pola *Snake Seeding* (`1,4,5,8,9,12,13,16` vs `2,3,6,7,10,11,14,15`) berdasarkan klasemen sementara agar komposisi lobby adil.
3. **Sistem 4C — *Checkmate Format* Grand Final (Standar Resmi MCGG Rising Stars & GO1 Finals):** Mencapai ambang **18 Check Points** untuk berstatus *Checkmate Eligible*, lalu **wajib finis #1** di ronde berikutnya untuk langsung mengunci gelar Juara.
4. **Sistem 4D — GO1 World Championship Multi-Tier Seeded Pipeline (Januari 2026 Jakarta):** Sirkuit dunia berjenjang (`Group Stage 16P -> Top 5/Grup = 10 Lolos + 6 Seed Undangan MRS S3 & SEA Games -> Semifinal 16P Top 4/Grup -> Grand Final 8P`).
5. **Sistem 4E — *Rapid 1-Game Sudden Death Cutoff* (Community Cup Kilat):** Format turnamen cepat 1 malam di mana setiap lobby hanya memainkan **1 game (BO1)** lalu langsung mengeliminasi paruh terbawah sebelum Grand Final 1 atau 3 game.
6. **Sistem 4F — Mode Alternatif Beregu: *2v2 Duos* & *4v4 Squad Points*:** Peringkat individu 1–8 tiap pemain tetap dicatat sebagai poin individu (`8..1`), lalu **dijumlahkan menjadi Total Poin Tim** per ronde!

---

### 4.3 Bedah Detail Setiap Sistem Turnamen

#### Tabel Poin Finis 1–8 Resmi (Solo FFA & Dasar Konversi 2v2 / 4v4)

| Peringkat Finis (#) | Poin Standar Resmi (*MRS / GO1 / ArenaForge*) | Varian Pihak Ketiga / Komunitas | Varian Cepat 2v2 / 4v4 (Skala Ringkas 5–0) |
| :---: | :---: | :---: | :---: |
| **#1** | **8 poin** | 8 poin | 5 poin |
| **#2** | **7 poin** | 6 poin | 4 poin |
| **#3** | **6 poin** | 5 poin | 3 poin |
| **#4** | **5 poin** | 4 poin | 2 poin |
| **#5** | **4 poin** | 3 poin | 1 poin |
| **#6** | **3 poin** | 2 poin | 0 poin |
| **#7** | **2 poin** | 1 poin | 0 poin |
| **#8** | **1 poin** | 0 poin | 0 poin |

**Urutan Tie-Breaker Resmi MCGG (Solo):** `1. Total Poin -> 2. Jumlah Finis #1 -> 3. Rata-rata Peringkat (Average Rank) / Jumlah Top 4 -> 4. Peringkat Ronde Terakhir`.

---

#### Sistem 4A: Multi-Lobby Cutoff (16 / 32 Pemain -> Top 4 tiap Lobby)
- **Alur:** `[16 atau 32 Pemain] -> [Lobby A, B (, C, D) @ 8P] -> [3–4 Ronde per Lobby] -> [Top 4 tiap Lobby Lolos] -> [Semifinal / Final Lobby 8P]`.
- **Visualisasi UI:** `PanelLobbyPot` menampilkan tab/kartu per lobby dan garis batas *Top 4 Lolos*.

#### Sistem 4B: Point Accumulation / Swiss-Lobby *Snake Reseed*
- **Alur:** `[Ronde 1-2 Lobby Awal] -> [Klasemen Gabungan Sementara] -> [Tombol: Generate Snake Reseed Ronde Berikutnya] -> [Ronde 3-4 / 5-6] -> [Top 8 ke Final]`.
- **Simulasi *Snake Reseed* 16 Pemain:** Urutan peringkat sementara `#1..#16` disebar zig-zag:
  - **Lobby A:** `#1, #4, #5, #8, #9, #12, #13, #16`
  - **Lobby B:** `#2, #3, #6, #7, #10, #11, #14, #15`
  Dengan demikian rata-rata kekuatan kedua lobby seimbang dan tidak terjadi pertemuan pemain yang persis sama berulang kali.

#### Sistem 4C: *Checkmate Format* Grand Final (18 Check Points)
- **Alur:** `[8 Finalis (0 Poin)] -> [Ronde 1..N] -> [Total >= 18 Poin -> CHECKMATE ELIGIBLE] -> [Finis #1 di Ronde Berikutnya] -> [JUARA LANGSUNG & STOP]`.
- **Batas Maksimal:** Umumnya 5–8 ronde; jika hingga ronde terakhir tidak ada pemain *Checkmate Eligible* yang finis #1, juara diambil dari total poin tertinggi.

#### Sistem 4D: *GO1 World Championship* Multi-Tier Seeded Pipeline
- **Alur Fase Lengkap (Terverifikasi Januari 2026):**
  ```text
  [Group Stage (16 Pemain MRS S4 & S3 -> 2 Grup @ 8P)] ---> [Top 5 tiap Grup = 10 Pemain Lolos]
                                                                    + (6 Pemain Seeded MRS S3 & 33rd SEA Games)
                                                                    v
  [Semifinal (16 Pemain -> 2 Grup @ 8P Multi-Round)] ---> [Top 4 tiap Grup = 8 Finalis] ---> [Grand Final 8P Offline]
  ```
- **Catatan Penting Arsitektur:** Berbeda dari Turnamen Kampus standar yang hanya memotong Top 4 (8 orang), **GO1 Group Stage mengambil Top 5 per grup (`10` orang)** untuk digabung dengan unggulan tahap berikutnya sebelum dipangkas kembali menjadi 8 finalis di Semifinal.

#### Sistem 4E: *Rapid 1-Game Sudden Death Cutoff*
- **Alur:** `[32 Pemain = 4 Lobby @ 8P] -> [Main 1 Game BO1 Saja] -> [Top 4 (16P)] -> [Semifinal 1 Game (Top 4 -> 8P)] -> [Grand Final BO3 (3 Ronde)]`.
- **Fungsi:** Dirancang untuk *event* kampus singkat atau turnamen *weekend* berdurasi total di bawah 3 jam.

#### Sistem 4F: Mode Alternatif Beregu — *2v2 Duos* & *4v4 Squad Points*
- **Struktur 1 Lobby:**
  - **2v2 Duos:** 4 Tim isi 2 pemain bermain dalam 1 lobby 8 pemain. Skor tim per ronde = $\text{Poin}(\text{Anggota 1}) + \text{Poin}(\text{Anggota 2})$.
  - **4v4 Team Fight:** 2 Squad isi 4 pemain memenuhi 1 lobby 8 pemain (total maksimal poin dalam satu lobby adalah `8+7+6+5+4+3+2+1 = 36 poin`, sehingga tim dengan skor **$\ge 19$ poin** langsung menang pada ronde tersebut!).
- **Simulasi Hitung 2v2 (1 Ronde):**
  - *Tim Garuda Duo*: Anggota A finis `#1` (`8 pts`) dan Anggota B finis `#5` (`4 pts`) -> Total Tim = **`12 poin`**.
  - *Tim Phoenix Duo*: Anggota A finis `#2` (`7 pts`) dan Anggota B finis `#3` (`6 pts`) -> Total Tim = **`13 poin`**.
  - *Tim Phoenix Duo* unggul `13 > 12`. Apabila poin sama (misal sama-sama `12`), tie-breaker resmi memakai **Peringkat Individu Tertinggi di Dalam Lobby** (finisher `#1` menang atas finisher `#2`), lalu *Lobby Tiebreaker 1 Game*.

---

### 4.4 Contoh Skenario Singkat (Mini-Simulasi 16 Pemain — *Snake Reseed* ke *Checkmate* 18 Poin)
1. **Ronde 1–2 (Kualifikasi 16P):** 16 pemain bertanding 2 ronde awal di Lobby A & B.
2. **Ronde 3 (*Snake Reseed*):** Peringkat sementara #1..#16 dibagi zig-zag (`1,4,5,8,9,12,13,16` di Lobby A; `2,3,6,7,10,11,14,15` di Lobby B). Seusai Ronde 4, **Top 8 klasemen gabungan** masuk ke Grand Final.
3. **Grand Final *Checkmate* 18 Poin (8 Finalis):** Setelah Ronde 3, *Randi* (`20 pts`) dan *Viter* (`19 pts`) sudah berstatus *Checkmate Eligible*. Pada Ronde 4, *Randi* finis `#1` (`28 pts`) dan langsung dinobatkan sebagai **Juara Resmi MCGG**.

---

## Bab 5: Catur (Chess) — *PIC: Juda*

**Referensi Resmi:** *FIDE Handbook* Section **C.04** (*Swiss System Dutch Rules*), Section **C.07** (*Tie-Break Regulations*), Section **E.I.01** (*Laws of Chess*), Regulasi **FIDE Chess Olympiad** & **FIDE World Fischer Random (Chess960)**, aturan platform **Lichess & Chess.com Arena**, sirkuit **Champions Chess Tour (CCT)**, serta Juklak/Juknis resmi **PB PERCASI**.

### 5.1 Identitas Peserta, Roster & Atribut Teknis

Selain format Solo 1v1 klasik/cepat/kilat yang sudah umum, dunia catur memiliki ragam format turnamen beregu dan berbasis waktu yang sangat kaya: **Team Chess Olympiad (4 Papan)**, **Scheveningen System**, **Online Timed Arena (Win Streak + Berserk)**, serta varian populer **Chess960 (Fischer Random)** dan **Bughouse 2v2**.

| Atribut Kompetisi | Solo 1v1 (*Swiss / RR / KO / Arena*) | Team Chess Olympiad / Liga Beregu (`TIM`) | Mode Alternatif: *Bughouse 2v2* (`TIM`) |
| :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Solo (`SOLO`: `1 inti`) | Tim (`TIM`: `4 Papan Inti + 1 Cadangan`) | Tim Duo (`TIM`: `2 pemain inti`, 2 papan serentak) |
| **Atribut Wajib** | ELO Rating, Warna **Putih vs Hitam**, *Time Control* (`Classical` $\ge 60\text{m}$, `Rapid` $10\text{–}60\text{m}$, `Blitz` $\le 10\text{m}$) | Urutan **Papan 1 s/d Papan 4** tetap sesuai ELO tertinggi ke terendah | Dua papan bersebelahan dengan warna berlawanan (*Papan A Putih, Papan B Hitam*) |

---

### 5.2 Daftar Seluruh Kebiasaan Sistem Turnamen (7 Sistem Nyata)

1. **Sistem 5A — Swiss System (*FIDE Dutch Rules* C.04):** Format standar open tournament PERCASI/kampus (`5–9 ronde`), `1.0 / 0.5 / 0`, *Pairing-Allocated Bye* (`1.0`), anti-rematch, keseimbangan warna, dan *Buchholz Cut-1*.
2. **Sistem 5B — Round Robin (*Berger Table* 1x/2x):** Semua bertemu semua dalam grup elite (4–12 pemain), tie-breaker *Direct Encounter -> Sonneborn-Berger -> Wins -> Koya System*.
3. **Sistem 5C — Knockout 1v1 (*FIDE World Cup Style* + Rapid/Blitz + *Armageddon*):** Jika partai reguler imbang, berlanjut Tiebreak Rapid -> Blitz -> **Armageddon** (**Putih 5 menit vs Hitam 4 menit**, dengan *Draw Odds*: **Remis = Hitam Menang**).
4. **Sistem 5D — Double Elimination + *Bracket Reset* (Standar *Champions Chess Tour*):** Babak gugur dua nyawa; di Grand Final, karena juara *Winners Bracket* belum pernah kalah, apabila juara *Losers Bracket* memenangkan Set 1 maka terjadi **Bracket Reset (Set 2 Penentuan)**!
5. **Sistem 5E — *Online Timed Arena* (*Lichess / Chess.com Arena Tournament*):** Turnamen **berbasis durasi waktu tetap** (misal 60 atau 90 menit tanpa jumlah ronde kaku) di mana pemain yang selesai bermain langsung dipasangkan ulang, dilengkapi skor dasar `2 - 1 - 0`, **Win Streak (*Flame Bonus*: `4 / 2`)**, dan **Berserk (`+1` bonus, potong 50% waktu)**!
6. **Sistem 5F — Mode Alternatif Beregu: *FIDE Team Olympiad* (4 Papan + Match Points `2-1-0`) & *Scheveningen System*:** Dua tim berhadapan di 4 papan serentak; kemenangan beregu (`2.5 - 1.5` s/d `4 - 0`) bernilai **2 Match Points**, imbang (`2 - 2`) bernilai **1 Match Point**, kalah **0 Match Point** (dan sistem *Scheveningen* mempertemukan setiap anggota Tim A melawan seluruh anggota Tim B).
7. **Sistem 5G — *Club Quads* (Grup 4P per Tier ELO) & Varian Resmi (*Chess960 / Fischer Random*):** *Quads* menyortir peserta berdasarkan ELO ke kotak isi 4 pemain untuk bermain *Single Round Robin* 3 ronde, sementara *Chess960* mengacak posisi perwira baris belakang sebelum ronde dimulai untuk meniadakan hafalan pembukaan.

---

### 5.3 Bedah Detail Setiap Sistem Turnamen

#### Sistem 5A: Swiss System (*FIDE Dutch Rules* C.04)
- **Alur:** `[Urutkan ELO] -> [R1: S1 vs S2] -> [Input 1 / 0.5 / 0] -> [R2..K: Score Bracket + Anti-Rematch + Alternasi Warna] -> [Klasemen Akhir]`.
- **Aturan Pairing & Bye:** Maksimal selisih warna $\pm 2$, dilarang warna sama 3x berturut-turut. Pemain ganjil terbawah yang belum pernah Bye mendapat *Pairing-Allocated Bye* (`+1.0 poin`); *Requested Bye* (izin panitia) bernilai `+0.5 poin`.
- **Urutan Tie-Breaker Resmi FIDE C.07 (Swiss):** `1. Direct Encounter -> 2. Buchholz Cut-1 (buang 1 skor lawan terendah) -> 3. Full Buchholz -> 4. Sonneborn-Berger -> 5. Jumlah Kemenangan`.
- **Contoh Simulasi:** *Juda* `4.0 pts` melawan 5 pemain yang skor akhirnya `3.5, 4.0, 2.5, 3.0, 1.5`: *Buchholz Penuh* = `14.5`, *Buchholz Cut-1* = `14.5 - 1.5 = 13.0`. Jika *Viter* `4.0 pts` memiliki *Buchholz Cut-1* = `12.5`, *Juda* lebih unggul.

#### Sistem 5B: Round Robin (*Berger Table*) & Sistem 5G (*Club Quads* & *Chess960*)
- **Struktur:** $N-1$ ronde (Single) atau $2(N-1)$ ronde (Double); *Club Quads* membagi $4K$ pemain berdasar ELO menjadi $K$ kelompok berisi tepat 4 pemain yang memainkan *Single Round Robin* (3 game/hari).
- **Urutan Tie-Breaker FIDE C.07 (Round Robin):** `1. Direct Encounter -> 2. Sonneborn-Berger (1.0 × skor lawan dikalahkan + 0.5 × skor lawan remis) -> 3. Number of Wins -> 4. Koya System (poin melawan lawan >= 50%)`.

#### Sistem 5C: Knockout 1v1 (*FIDE World Cup* + *Armageddon*)
- **Alur:** `[Reguler 2 Game Putih/Hitam (atau BO3)] --(Imbang)--> [Rapid 2 Game (15+10)] --(Imbang)--> [Blitz 2 Game (3+2)] --(Imbang)--> [Armageddon 5 Menit Putih vs 4 Menit Hitam]`.
- **Aturan Armageddon:** Putih mendapat waktu lebih banyak (5 menit vs 4 menit, tanpa increment awal), namun **jika permainan berakhir Remis (`0.5 - 0.5`), pemain Hitam otomatis menang (*Draw Odds*)** dan lolos ke babak berikutnya.

#### Sistem 5D: Double Elimination + *Bracket Reset* (*Champions Chess Tour*)
- **Alur:**
  ```text
  [Winners Bracket] ---> [Grand Final Set 1] --(Winners Champ Menang)--> [JUARA LANGSUNG]
         |                       |
    (Kalah 1x)          (Losers Champ Menang!)
         v                       v
  [Losers Bracket] ----> [GRAND FINAL RESET SET 2] ---> [JUARA SEJATI]
  ```
- **Perbedaan dari MLBB DE:** Pada catur CCT, peserta *Winners Bracket* berhak atas proteksi dua nyawa penuh hingga Grand Final: ia baru tersingkir jika kalah **2 kali**, sehingga kemenangan penantang *Losers Bracket* di `GF` memicu pertandingan penentuan ulang `GF-RESET`.

#### Sistem 5E: *Online Timed Arena* (*Lichess & Chess.com Arena*)
- **Alur Fase:**
  ```text
  [Buka Jam Arena (Durasi 60/90/120 Menit)] ---> [Pairing Dinamis Langsung Saat Selesai Partai] ---> [Skor Dasar 2/1/0 + Streak + Berserk] ---> [Jam Habis = Klasemen Terkunci]
  ```
- **Tabel Skor Resmi Lichess / Chess.com Arena:**

  | Kondisi Partai | Skor Dasar Arena (Lichess & Chess.com) | Skor Saat **Win Streak Flame** ($\ge 2$ Menang Beruntun) | Tambahan **Berserk** (Potong 50% Jam, Tanpa Increment — Khusus Lichess) |
  | :--- | :---: | :---: | :---: |
  | **Menang (`1.0`)** | **2 poin** | **4 poin** (*Lichess*) / **3–4 poin** (*Chess.com*) | **`+1 poin`** (Normal = `3`, saat *Streak* = **`5 poin`**!) |
  | **Remis (`0.5`)** | **1 poin** | **2 poin** (*Lichess*; memutus streak setelahnya) | `+0` (bonus Berserk hangus bila tidak menang) |
  | **Kalah (`0.0`)** | **0 poin** | `0 poin` (menghentikan *Win Streak*) | `0 poin` |

- **Simulasi Hitung 5 Partai Beruntun (*Lichess Arena*):**
  - Partai 1 Menang (`+2`, streak 1) -> Partai 2 Menang (`+2`, streak 2 -> *Flame Aktif!*) -> Partai 3 Menang (`+4`) -> Partai 4 Menang **+ Berserk** (`+4 + 1 = +5`) -> Partai 5 Remis (`+2`, mengakhiri streak). Total Poin Arena = `2 + 2 + 4 + 5 + 2 = 15 poin`.

#### Sistem 5F: Mode Alternatif Beregu — *FIDE Team Olympiad* & *Scheveningen System*
- **Struktur 1 Match (4 Papan Serentak):** Tim A dan Tim B memasang Papan 1 s/d Papan 4 (dengan 2 pemain Putih & 2 Hitam bergantian). Skor papan tiap pemain (`1 / 0.5 / 0`) dijumlahkan menjadi **Board Points** (total maksimal `4.0` per tim, misalnya `2.5 - 1.5` atau `2.0 - 2.0`).
- **Pengaturan Skor Beregu (*Match Points + Board Points*):**
  - **Menang Pertandingan** (`Board Pts > 2.0`, mis. `2.5-1.5` s/d `4-0`): **`2 Match Points`**
  - **Seri Pertandingan** (`Board Pts == 2.0 - 2.0`): **`1 Match Point`**
  - **Kalah Pertandingan** (`Board Pts < 2.0`): **`0 Match Point`**
- **Urutan Tie-Breaker Resmi Olimpiade Catur:** `1. Match Points -> 2. Olympiad Sonneborn-Berger (OSB, skor lawan × bobot hasil) -> 3. Total Board Points -> 4. Buchholz Match Points`.
- **Varian *Scheveningen System*:** Khusus duel 2 tim (misal Tim A 4 pemain vs Tim B 4 pemain) di mana setiap pemain Tim A wajib bertanding melawan ke-4 pemain Tim B dalam 4 ronde sehingga tidak ada pertemuan internal sesama rekan satu tim.

---

### 5.4 Contoh Skenario Singkat (Mini-Simulasi Timed Arena vs FIDE Olympiad)
- Pada **Catur Timed Arena 90 Menit (8 Pemain)** di ArenaForge, *Juda* menang 3 kali beruntun di 3 sesi pairing awal (sesi ke-3 dalam kondisi *Flame Streak*) lalu menang sesi ke-4 dengan klik tombol **Berserk** (`2 + 2 + 4 + 5 = 13 poin`). Meski jumlah kemenangannya sama dengan *Viter* yang menang 4 kali tidak beruntun (`2+2+1+2+2 = 9 pts`), *Juda* memuncaki papan klasemen Arena berkat *Streak Multiplier* dan bonus *Berserk*.

---

## Bab 6: eFootball — *PIC: Juda*

**Referensi Resmi:** Regulasi resmi **Konami *eFootball™ Championship Open* & *eFootball.Pro***, **FIFAe World Cup featuring eFootball™ (2024–2025)** (`fifa.gg` & Konami), **Indonesian Football Esports League (IFeL / IFeLeague 1)**, serta skena komunitas eFootball Indonesia (**EFCI** / *Clan War*).

### 6.1 Identitas Peserta, Roster & Aturan Klub

Kompetisi eFootball berlangsung dalam mode utama **Solo 1v1** (*Mobile, IFeL Mobile, eFootball Championship Open*) sekaligus mendukung mode beregu resmi internasional **2v2 Co-op** (*FIFAe World Cup Console PS5/Xbox/Steam*), **3v3 Co-op** (*eFootball.Pro Cup*), dan format komunitas **Clan War / Crew Battle (3v3 / 5v5 King of the Hill)**.

| Atribut Kompetisi | Solo 1v1 (*Mobile / Open / IFeL*) | Co-op 2v2 (*FIFAe Console*) | Multi-Mode Series (*IFeL* / *eFootball.Pro*) | *Clan War / Crew Battle* (`3v3` / `5v5`) |
| :--- | :--- | :--- | :--- | :--- |
| **Tipe Peserta** | Solo (`SOLO`) | Tim (`TIM`: `2 Inti + 1 Cadangan`) | Tim (`TIM`: `2–3 Inti + 1 Cadangan`) | Tim (`TIM`: `3–5 Inti`) |
| **Aturan Skuad** | *Authentic Team* (FIFAe/Pro) atau *Dream Team* berbatas rating (Open/Komunitas) | Wajib *Authentic Team* Timnas negara peserta | *Authentic Team* klub Liga 1 / partner resmi | Umumnya *Dream Team* berbatas *Team Strength* atau *Authentic Club* |
| **Match Settings** | `6 menit` (kualifikasi) atau **`10 menit`** (FIFAe/Playoff), Level Superstar/Legend, `5` subs (+1 ET), Panah Normal | `10 menit`, komunikasi tim sinkron di 1 tim | Game 1 (`1v1`), Game 2 (`2v2`), Game 3 (`1v1`) dalam 1 seri klub | `6–10 menit`, *Extra Time & Penalti ON* tiap duel estafet |

---

### 6.2 Daftar Seluruh Kebiasaan Sistem Turnamen (7 Sistem Nyata)

1. **Sistem 6A — Group Stage (1 Leg `3-1-0`) + Knockout 1 Leg (Kampus / Komunitas Standar):** Cepat dan langsung dipahami pemain sepak bola.
2. **Sistem 6B — *FIFAe World Cup* Global Format (*Double Round Robin* -> *2-Leg Aggregate Knockout* + *Golden Goal*):** Standar dunia FIFA & Konami (`2 Grup x 6 Tim` -> *Double Round Robin* `3-1-0` H2H-first -> Top 4/Grup ke Perempat Final `2 Leg Agregat` tanpa gol tandang -> seri dilanjut **Golden Goal** & Penalti).
3. **Sistem 6C — Liga Penuh 1 Leg / 2 Leg *Home-Away* & *IFeL Multi-Mode Series* (`1v1` + `2v2` + `1v1`):** Seluruh peserta bertanding penuh; pada varian *IFeL*, setiap pertemuan klub terdiri dari seri 3 partai (`1v1`, `2v2`, `1v1`) yang memberi poin tim gabungan.
4. **Sistem 6D — *Swiss League Stage* (Format Liga Modern 4–6 Ronde) + Knockout:** Peserta bermain melawan lawan dengan total poin sejajar tanpa mengulang lawan, memakai poin `3-1-0`, lalu Top 8 lolos ke babak gugur (diterapkan di sejumlah *FIFAe Regional Qualifiers*).
5. **Sistem 6E — Single / Double Elimination Knockout (Turnamen Cepat 1 Hari):** Seluruh match mewajibkan pemenang lewat Extra Time & Adu Penalti.
6. **Sistem 6F — Online Multi-Round Ladder (*Konami eFootball Championship Open*):** Berjalan bertingkat langsung di dalam klien game (`Round 1: Tour Event Akumulasi Poin -> Round 2: Challenge Event Terbatas -> Round 3: Ranking Leaderboard & Playoff Regional`).
7. **Sistem 6G — Mode Alternatif Beregu: *Co-op 2v2 / 3v3* & *Clan War / Crew Battle (King of the Hill Relay)*:** Dua klan mengirim pemain secara bergilir; pemenang bertahan di kursi (*stay on the hill*) menghadapi anggota klan lawan berikutnya hingga satu klan kehabisan roster.

---

### 6.3 Bedah Detail Setiap Sistem Turnamen

#### Sistem 6A: Group Stage 1 Leg + Knockout 1 Leg
- **Fase 1 (Group Stage):** `3` Menang, `1` Seri, `0` Kalah. Statistik `GF`, `GA`, `GD`. Tie-breaker standar Liga: `Poin -> Overall GD -> Overall GF -> Head-to-Head`.
- **Fase 2 (Knockout):** Jika 90 menit imbang -> *Extra Time* (2x15 menit *in-game*) -> *Adu Penalti* (5 penendang + *sudden death*).

#### Sistem 6B: *FIFAe World Cup* Global Format (DRR + 2-Leg Aggregate + *H2H-First*)
- **Fase 1 (Group Stage *Double Round Robin*):** Setiap pasangan bermain **2 kali (Home & Away)**.
- **Urutan Tie-Breaker Resmi FIFAe World Cup (H2H-First):**
  `1. Total Poin -> 2. Poin Head-to-Head (mini-klasemen antar tim imbang) -> 3. Selisih Gol Head-to-Head -> 4. Gol Memasukkan Head-to-Head -> 5. Selisih Gol Keseluruhan (Overall GD) -> 6. Gol Memasukkan Keseluruhan (Overall GF) -> 7. Fair Play (kartu kuning/merah) -> 8. Drawing / Playoff`.
- **Fase 2 (*2-Leg Aggregate Knockout*):**
  - Pemenang ditentukan oleh total gol `Leg 1 + Leg 2` (misal Leg 1 `2-1`, Leg 2 `1-1` -> Agregat `3-2`). **Aturan gol tandang (*away goals rule*) TIDAK berlaku**.
  - Bila agregat sama (misal total `3-3`), dimainkan **partai penentu *Golden Goal* (gol pertama langsung menang)** atau *Extra Time Golden Goal* diikuti *Penalty Shootout*.

#### Sistem 6C: Liga Penuh & *IFeL Multi-Mode Series* (`1v1 / 2v2 / 1v1`)
- Dalam seri multi-mode IFeL, 1 pertemuan antara Klub X vs Klub Y dimainkan dalam 3 partai (*Game 1: 1v1*, *Game 2: 2v2 Co-op*, *Game 3: 1v1*). Total skor partai (atau agregat poin tiap sub-game `3-1-0`) menentukan pemenang hari pertandingan tersebut.

#### Sistem 6D: *Swiss League Stage* (`3-1-0`) + Knockout
- **Alur:** `[Ronde 1 ELO/Acak] -> [Ronde 2..5 Pairing Skor Sama + Anti-Rematch (3-1-0)] -> [Klasemen Tunggal (Cutoff Top 4/8)] -> [Knockout + ET/Penalti]`.
- Menghemat jumlah pertandingan dibanding Liga Penuh ketika peserta berjumlah 16–32 pemain, sambil menghindari eliminasi dini.

#### Sistem 6E: Single / Double Elimination Knockout
Format gugur langsung 1x atau 2x dengan Extra Time & Adu Penalti di setiap ronde.

#### Sistem 6F: *Konami eFootball Championship Open* (Online Multi-Round Ladder)
1. **Round 1 (*Tour Event*):** Pemain bertanding melawan AI/Event untuk melewati ambang *Event Points* dasar agar lolos.
2. **Round 2 (*Challenge Event*):** Pemain harus menuntaskan serangkaian syarat kemenangan dalam jumlah match atau waktu terbatas untuk mencetak poin peringkat.
3. **Round 3 (*Ranking Leaderboard Event*):** Puncak klasemen *15–16 match leaderboard* regional (menggunakan perhitungan *win rate* + selisih gol) lolos ke Online/World Finals melawan pemain Pro.

#### Sistem 6G: *Clan War / Crew Battle* (*King of the Hill* Relay)
- **Alur Fase:**
  ```text
  [Clan A (P1, P2, P3) vs Clan B (Q1, Q2, Q3)] ---> [Duel 1: P1 vs Q1] --(P1 Menang)--> [P1 Bertahan Hadapi Q2] ---> ... ---> [Clan yang Habis Roster KALAH]
  ```
- Setiap duel estafet berlangsung 1 leg (dengan Extra Time & Penalti ON agar wajib ada pemenang).

---

### 6.4 Contoh Skenario Singkat (Mini-Simulasi FIFAe 12 Pemain — DRR H2H-First + 2-Leg Aggregate)
1. **Group Stage (2 Grup x 6 Pemain, *Double Round Robin*):**
   - *Juda* dan *Fahri* mengakhiri Grup A dengan total `17 poin` identik (`Overall GD` Fahri `+9` lebih baik dari Juda `+7`), namun dalam dua pertemuan langsung **Juda menang `2-0` dan imbang `1-1` (`4 pts vs 1 pt`)**. Mengacu tie-breaker resmi FIFAe (**H2H-first**), **Juda menempati peringkat lebih tinggi di atas Fahri**!
2. **Knockout Perempat Final (2 Leg Agregat):**
   - *Juda* vs *Randi*: Leg 1 berakhir `2 - 1` untuk *Randi*, Leg 2 berakhir `3 - 2` untuk *Juda* -> Agregat **`4 - 4`**! Karena aturan gol tandang tidak berlaku, pertandingan berlanjut ke **Golden Goal / Extra Time** dan *Juda* mencetak gol penentu `1 - 0` untuk melaju ke Semifinal.

---

## Bab 7: Desain Informasi Portal User — "Turnamen Saya" — *PIC: Viter*

Bab ini merinci peta antarmuka (*UX*) dan informasi wajib ketika pengguna masuk ke menu **Turnamen Saya -> Pilih Kartu Turnamen -> Ruang Turnamen** untuk seluruh **8 tipe fase** dan **7 strategi skor** hasil riset. Seluruh elemen UI dirancang dengan 100% Native Java Swing (`Graphics2D`) pada palet terkunci (`#000000`, `#700000`, `#C00000`, `#FF0000`, teks `#FFFFFF` / `#B8B8B8` / `#7A7A7A`).

### 7.1 Peta Informasi Ruang Turnamen untuk Seluruh 8 Tipe Fase

```text
[Menu: Turnamen Saya] ---> [Pilih Turnamen] ---> [BannerStatusTim (#700000->#000000 + strip 4px #FF0000)]
                                                            |
        +---------------------------------------------------+---------------------------------------------------+
        v                                                   v                                                   v
 [PanelStagePipeline]                       [Tab 1: Jadwal & Bracket / Lobby]                        [Tab 2: Klasemen]
 (Klik antar Fase 1..N)                     (Adaptif 8 Engine + Highlight #FF0000)                    (Adaptif 7 Strategi Skor)
```

### 7.2 Tab Jadwal & Bracket / Lobby Across All 8 Engine

| Keluarga Fase (`TipeFase`) | Komponen Visual Swing | Data Wajib Ditampilkan kepada User | Penandaan Posisi User (`#FF0000`) |
| :--- | :--- | :--- | :--- |
| **`KNOCKOUT`** (Single Elim, Double Elim, Hybrid 6-Tim, DE Bracket Reset) | `KanvasBagan` | Kotak match (`UPPER`, `LOWER`, `PLAY-IN`, `GRAND_FINAL`, `GF-RESET`), garis siku menang & garis putus-putus jalur turun, format (`BO3`/`BO5`/`BO7`, `FT4`/`FT15`), catatan (`Penalti`, `Armageddon`, `Agregat 2 Leg`). | Kotak laga user berborder `#FF0000`, strip kiri slot user `#FF0000`, garis jalur kemenangan user `#FF0000`, serta lencana `TIM ANDA`. |
| **`GSL_GROUP`** (MLBB 4-Tim DE Grup) | `PanelGslGroup` | Per grup menampilkan 5 slot mini-bracket (`M1`, `M2`, `WINNERS`, `ELIMINATION`, `DECIDER`) plus penanda `Seed 1 LOLOS` & `Seed 2 LOLOS`. | Kartu laga milik tim user disorot border `#FF0000` dengan badge `TIM ANDA`. |
| **`GAUNTLET`** (Stepladder / KOTH / Crew Battle) | `KanvasBagan` (Layout *Stepladder*) | Anak tangga berurut dari Seed terendah menuju Seed #1 (*King Seat*) lengkap dengan nomor seed & skor seri. | Jalur naik peserta user di kanvas bercahaya merah terang `#FF0000`. |
| **`GROUP_ROBIN`** (Liga / Grup / *Quads* / *2-Leg*) | `PanelKlasemenGrup` | Kartu klasemen per grup + kartu match (`Leg 1` / `Leg 2` bila 2-leg) menampilkan skor utama dan agregat. | Baris klasemen & kartu laga user disorot `#FF0000`. |
| **`SWISS`** (Catur FIDE Dutch & MLBB Swiss `3W/3L`) | `PanelPairingSwiss` | *Catur:* Ronde 1..K (`[Putih]` vs `[Hitam]`, Bye `+1.0`).<br>*MLBB:* Dikelompokkan per pool (`Pool 2-0 BO3`, `Pool 1-1 BO1`, `Pool 0-2 BO3`) + lencana `LOLOS` / `GUGUR`. | Kartu meja & baris klasemen milik user ditandai `#FF0000` dan lencana `ANDA`. |
| **`LOBBY_POINTS`** (FF 12T/48P, PUBGM 16T/60P, MCGG 8P/2v2/4v4) | `PanelLobbyPot` | Banner ambang aktif (`Champion Rush >= 80/110`, `Smash Rule`, `Checkmate >= 18`, `Headstart`), kartu lobby 8–48 peserta (`#Rank`, `Pts`, `Kill`), plus tombol *Snake Reseed* untuk panitia. | Kartu lobby yang diikuti user & baris peringkat user di dalam klasemen disorot `#FF0000`. |
| **`ARENA_TIMED`** (Lichess/Chess.com Timed Arena) | `PanelArenaTimed` | Header durasi aktif (mis. `90 Menit`), kartu pairing sesi dinamis dengan lencana `BERSERK` & `STREAK`, tombol tambah sesi arena untuk panitia. | Baris pemain di leaderboard Arena & kartu partai terbaru diberi highlight `#FF0000`. |
| **`TEAM_MATCH_SERIES`** (FIDE Olympiad 4 Papan / IFeL Multi-Mode) | `PanelKlasemenGrup` | Kartu pertemuan antar tim menampilkan skor papan (`2.5 - 1.5` atau `2 - 1`), Match Points (`2-1-0`), dan catatan papan/sub-mode. | Baris tim yang menaungi user ditandai tag `TIM ANDA` & `#FF0000`. |

### 7.3 Tab Klasemen: Matriks Struktur Kolom Seluruh 7 Strategi Skor

| `TipeSkor` | Game Pengguna Utama | Kolom Tabel Klasemen di Portal User & Admin | Urutan Tie-Breaker Eksak |
| :--- | :--- | :--- | :--- |
| **`SKOR_BO`** | MLBB, FF Clash Squad/Lone Wolf, PUBGM TDM | `#`, `Peserta`, `Main`, `M`, `S`, `K`, `GW-GL`, `NGW`, `Poin`, `Status` | `Poin/MP -> NGW -> Direct H2H -> GW -> Win%` |
| **`SKOR_GOL`** | eFootball (1v1, 2v2, Liga, FIFAe) | `#`, `Peserta`, `Main`, `M`, `S`, `K`, `GF`, `GA`, `GD`, `Poin`, `Status` | Standar: `Poin -> GD -> GF -> H2H`; Mode FIFAe (`TIEBREAK_FIFAE_H2H_FIRST`): `Poin -> H2H Pts/GD/GF -> Overall GD -> Overall GF` |
| **`SKOR_SWISS_CATUR`** | Catur (Swiss, Round Robin, Quads, Chess960) | `#`, `Pemain`, `Main`, `M`, `Remis`, `K`, `Poin`, `BH Cut-1`, `Buchholz`, `SB`, `Status` | Swiss: `Poin -> Direct Encounter -> Buchholz Cut-1 -> Buchholz -> SB -> Wins`; Round Robin: `Poin -> Direct Encounter -> SB -> Wins` |
| **`SKOR_BATTLE_ROYALE`** | Free Fire (BR 12T/48P), PUBG Mobile (S.U.P.E.R 16T/60P) | `#`, `Tim/Peserta`, `Match`, `Win/#1`, `Place Pts`, `Kill`, `Headstart`, `Total Poin`, `Status` | FFWS (`TIEBREAK_FFWS_KILL_FIRST`): `Total -> Booyah -> Kill -> Last Match`; S.U.P.E.R: `Total -> WWCD -> Place Pts -> Kill -> Last Match` |
| **`SKOR_SOLO_LOBBY`** | Magic Chess: Go Go (Solo 8P, 2v2, 4v4) | `#`, `Peserta`, `Ronde`, `Finis #1`, `Top 4`, `Rata2 Rank`, `Total Poin`, `Status` | `Total Poin -> Finis #1 -> Top 4 -> Rata2 Rank -> Ronde Terakhir` |
| **`SKOR_ARENA_STREAK`** | Catur *Online Timed Arena* | `#`, `Pemain`, `Main`, `M`, `S`, `K`, `Streak`, `Poin Arena`, `Status` | `Poin Arena (2/1/0 + Flame 4/2 + Berserk +1) -> Jumlah Menang -> Streak Tertinggi` |
| **`SKOR_TEAM_BOARD`** | FIDE *Team Chess Olympiad*, *IFeL Multi-Mode Series* | `#`, `Tim`, `Main`, `M`, `S`, `K`, `Board Pts`, `OSB/SB`, `Match Pts`, `Status` | `Match Points (2-1-0) -> Olympiad Sonneborn-Berger -> Total Board Points -> H2H` |

### 7.4 Siklus Status Peserta Lengkap & Teks Banner Dinamis

| Status UX | Pemicu Teknis (`TournamentService.hitungBannerUser`) | Badge & Warna | Contoh Teks Banner di Portal User |
| :--- | :--- | :--- | :--- |
| **`TERDAFTAR`** | `turnamen.status == PENDAFTARAN` | Marun (`#700000`) | **"Terdaftar — Menunggu panitia memulai turnamen & menyusun jadwal."** |
| **`MENUNGGU_JADWAL`** | `statusPeserta == AKTIF` dan laga berikutnya berstatus `MENUNGGU`/`SIAP` | Marun (`#700000`) | **"Menunggu Jadwal — Peringkat #3 Grup A (4 pts). Laga: [GA-4] pukul 19:00."** |
| **`SEDANG_BERTANDING`** | `statusPeserta == AKTIF` dan ada match berstatus `BERLANGSUNG` | Merah Terang (`#FF0000`) | **"SEDANG BERTANDING (LIVE) — [ROT-M3] Lobby A+C sedang berlangsung."** |
| **`ELIGIBLE_KUNCI`** | Poin saat ini $\ge$ ambang *Champion Rush* / *Smash Rule* / *Checkmate* | Crimson (`#C00000`) + Border `#FF0000` | **"MATCH POINT ELIGIBLE (83 Poin) — Raih Booyah/WWCD/#1 di match berikut untuk langsung JUARA!"** |
| **`UPPER_BRACKET`** | Double Elim (`StatusPeserta.UPPER`) | Crimson (`#C00000`) | **"Upper Bracket — 0 kekalahan. Menang lanjut ke Upper Final; kalah turun ke Lower."** |
| **`LOWER_BRACKET`** | Double Elim (`StatusPeserta.LOWER`) | Marun + Border `#FF0000` | **"Lower Bracket (Zona Rawan) — Sisa 1 nyawa! Wajib menangi laga berikut."** |
| **`LOLOS_FASE`** | Lolos *cutoff* grup, GSL *WIN/DEC*, atau Swiss *3-Win* (`LOLOS`) | Crimson (`#C00000`) | **"LOLOS FASE — Selamat! Anda mengamankan tiket ke fase berikutnya."** |
| **`GUGUR`** | Tereliminasi di bracket / di luar *cutoff* / Swiss *3-Loss* (`GUGUR`) | Abu Gelap (`#7A7A7A`) | **"TERELIMINASI — Selesai di Peringkat #9 Grup. Terima kasih telah bertanding."** |
| **`JUARA`** | Menang Grand Final / Peringkat #1 Liga / Kunci Juara (`JUARA`) | Gradien Merah Terang | **"JUARA TURNAMEN (#1) — Selamat atas kemenangan mutlak!"** |

---

## Bab 8: Matriks Pemetaan ke Arsitektur ArenaForge (Admin System Builder & Audit Implementasi) — *PIC: Daffa*

Bab ini memetakan **seluruh 41 sistem turnamen nyata** ke dalam arsitektur generik ArenaForge (*Database MariaDB -> OOP Models -> 8 StageEngine -> 7 AturanSkor -> 7 AturanEliminasi -> WizardSistemBaru & Portal User*).

### 8.1 Matriks Pemetaan 41 Sistem Turnamen ke Blok Bangunan ArenaForge

| Kode | Game | Sistem Turnamen | `KategoriSistem` | Mode Efektif (`TIM`/`SOLO`) | Urutan Fase -> `TipeFase` (`StageEngine`) | `TipeSkor` (`AturanSkor`) | `AturanEliminasi` | Parameter & Mekanisme Khusus |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `1A` | MLBB | Single Elimination Playoff | `KOMUNITAS` | `TIM` (5+2) | F1: `KNOCKOUT` | `SKOR_BO` | `GUGUR_1X` | `BO1/BO3`, GF `BO5` |
| `1B` | MLBB | Group Stage + Double Elimination | `PRO_RESMI` | `TIM` (5+2) | F1: `GROUP_ROBIN`<br>F2: `KNOCKOUT` | `SKOR_BO` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_2X` | F1 `BO3`/`BO2`, F2 `BO5` + GF `BO7` |
| `1C` | MLBB | MPL League (DRR) + Hybrid 6T Playoff | `PRO_RESMI` | `TIM` (5+2) | F1: `GROUP_ROBIN` (2 Leg)<br>F2: `KNOCKOUT` | `SKOR_BO` | F1: `CUTOFF_KLASEMEN`<br>F2: `HYBRID_PLAYOFF` | F1 `poin_menang=1.0`, `jumlah_leg=2`, F2 Play-In 1x -> DE `BO5`/GF `BO7` |
| `1D` | MLBB | M6 Swiss Stage (3W/3L) + Playoff | `PRO_RESMI` | `TIM` (5+2) | F1: `SWISS`<br>F2: `KNOCKOUT` | `SKOR_BO` | F1: `SWISS_3W_3L`<br>F2: `GUGUR_2X` | `target_menang=3`, `batas_kalah=3`, `BO1->BO3` + Buchholz |
| `1E` | MLBB | GSL Group Stage 4T + Knockout | `KUALIFIKASI` | `TIM` (5+2) | F1: `GSL_GROUP`<br>F2: `KNOCKOUT` | `SKOR_BO` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_2X` | 5 match DE per grup 4T -> Top 2 lolos + `FEARLESS_DRAFT` |
| `1F` | MLBB | Gauntlet / Stepladder Playoff | `PRO_RESMI` | `TIM` (5+2) | F1: `GAUNTLET` | `SKOR_BO` | `GUGUR_1X` | Seed bawah naik melawan Seed #1 (`BO5`/GF `BO7`) |
| `1G` | MLBB | 1v1 *"By One"* Mid Lane | `MODE_ALTERNATIF` | **`SOLO`** (1+0) | F1: `KNOCKOUT` | `SKOR_BO` | `GUGUR_1X` | `FT1/BO3` (First Blood / First Turret), `FEARLESS_DRAFT` opsional |
| `2A` | Free Fire | Kualifikasi Pot 12T -> Grand Final | `KOMUNITAS` | `TIM` (4+2) | F1–F2: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | 12T/Lobby, `12..0` + `1/kill`, `TIEBREAK_FFWS_KILL_FIRST` |
| `2B` | Free Fire | FFWS Knockout -> Point Rush -> Champion Rush | `PRO_RESMI` | `TIM` (4+1/2) | F1–F3: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | F1 `ROTASI_GRUP`, F2 `POINT_RUSH_HEADSTART` (`+10..+1`), F3 `CHAMPION_RUSH` (`80`/`110` + `maks=10`) |
| `2C` | Free Fire | Direct Final 12 Tim | `KOMUNITAS` | `TIM` (4+2) | F1: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | 6 match langsung di 1 lobby 12T |
| `2D` | Free Fire | FFML League + Play-Ins (36T -> 12T) | `KUALIFIKASI` | `TIM` (4+2) | F1–F3: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | 3 Pot Play-Ins isi 12T -> Top 4 tiap Pot ke GF |
| `2E` | Free Fire | Clash Squad 4v4 Tactical | `MODE_ALTERNATIF` | `TIM` (4+1/2) | F1: `SWISS`<br>F2: `KNOCKOUT` | `SKOR_BO` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_2X` | Ekonomi ronde `FT4`/`FT7` per map, seri `BO3`/`BO5` |
| `2F` | Free Fire | Lone Wolf 1v1 / 2v2 Showdown | `MODE_ALTERNATIF` | **`SOLO`** / `TIM` (2) | F1: `KNOCKOUT` | `SKOR_BO` | `GUGUR_1X` / `GUGUR_2X` | *Iron Cage* `FT5`, GF `FT7` |
| `2G` | Free Fire | Battle Royale Solo 48P & Duo 24T | `MODE_ALTERNATIF` | **`SOLO`** (48/Lobby) | F1: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | Skala `20,16,14,12,10,6..` + `1/kill` |
| `3A` | PUBG Mobile | Group Rotasi 3 Grup (24T) -> GF 16T | `PRO_RESMI` | `TIM` (4+2) | F1–F2: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | `ROTASI_GRUP` (`A+B`,`B+C`,`A+C`), S.U.P.E.R `10..0` + `1/elim` |
| `3B` | PUBG Mobile | Direct Final 16 Tim S.U.P.E.R | `KOMUNITAS` | `TIM` (4+2) | F1: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | 16T/Lobby, 5–6 match |
| `3C` | PUBG Mobile | Grand Final *Smash Rule* | `PRO_RESMI` | `TIM` (4+2) | F1: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | `mode_kunci_juara=SMASH_RULE`, ambang `77` atau `Top1+10`, maks 8 match |
| `3D` | PUBG Mobile | PMGC 48T: Group -> Survival -> Last Chance -> GF | `KUALIFIKASI` | `TIM` (4+2) | F1–F4: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | F1 3 Grup 16T -> F2 Survival 24T `ROTASI_GRUP` -> F3 Last Chance 16T -> GF 16T |
| `3E` | PUBG Mobile | PMSL Weekly + Super Weekend + Headstart | `PRO_RESMI` | `TIM` (4+2) | F1–F3: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | F2 `POINT_RUSH_HEADSTART` menuju GF |
| `3F` | PUBG Mobile | TDM 4v4 *Warehouse* Arena | `MODE_ALTERNATIF` | `TIM` (4+1/2) | F1: `KNOCKOUT` | `SKOR_BO` | `GUGUR_1X` | Kunci M416, `FT15` (5 menit) / `FT40`, seri `BO3` |
| `3G` | PUBG Mobile | Solo Individual SEA Games & Duo 32T | `MODE_ALTERNATIF` | **`SOLO`** (60/Lobby) | F1: `LOBBY_POINTS` | `SKOR_BATTLE_ROYALE` | `CUTOFF_KLASEMEN` | Skala SEA Games `#1=20, #2=16, #3=15...` + `1/kill` |
| `4A` | MCGG | Multi-Lobby Cutoff (Top 4 -> Final) | `KOMUNITAS` | `SOLO` (1+0) | F1–F2: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | 8P/Lobby, poin `8,7,6,5,4,3,2,1`, UID + Server ID |
| `4B` | MCGG | Swiss-Lobby *Snake Reseed* -> Final | `PRO_RESMI` | `SOLO` (1+0) | F1–F2: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | F1 `mode_reseed=SNAKE_RESEED` (`1,4,5,8...` vs `2,3,6,7...`) |
| `4C` | MCGG | Grand Final *Checkmate* 18 Poin | `PRO_RESMI` | `SOLO` (1+0) | F1: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | `mode_kunci_juara=CHECKMATE`, ambang `18.0`, wajib finis `#1` |
| `4D` | MCGG | GO1 World Championship Multi-Tier | `KUALIFIKASI` | `SOLO` (1+0) | F1–F3: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | F1 2 Grup 8P (Top 5/grup=10) -> F2 Semifinal 16P (Top 4/grup=8) -> GF *Checkmate* |
| `4E` | MCGG | Rapid 1-Game Sudden Death Cutoff | `KOMUNITAS` | `SOLO` (1+0) | F1–F2: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | 1 game per babak potong Top 4 |
| `4F` | MCGG | Duos 2v2 & Squad 4v4 Team Points | `MODE_ALTERNATIF` | **`TIM`** (2+0 atau 4+0) | F1: `LOBBY_POINTS` | `SKOR_SOLO_LOBBY` | `CUTOFF_KLASEMEN` | Akumulasi poin individu `8..1` seluruh anggota tim |
| `5A` | Catur | FIDE Swiss System (*Dutch Rules*) | `PRO_RESMI` | `SOLO` (1+0) | F1: `SWISS` | `SKOR_SWISS_CATUR` | `TANPA_GUGUR_SWISS` | `1/0.5/0`, Bye `+1.0`, anti-rematch, `Direct -> BH Cut-1 -> BH -> SB` |
| `5B` | Catur | Round Robin (*Berger Table*) | `PRO_RESMI` | `SOLO` (1+0) | F1: `GROUP_ROBIN` | `SKOR_SWISS_CATUR` | `CUTOFF_KLASEMEN` | Single/Double RR, `Direct -> Sonneborn-Berger -> Wins` |
| `5C` | Catur | Knockout 1v1 (*FIDE World Cup + Armageddon*) | `PRO_RESMI` | `SOLO` (1+0) | F1: `KNOCKOUT` | `SKOR_SWISS_CATUR` | `GUGUR_1X` | Reguler/Rapid/Blitz + flag `ARMAGEDDON` (5v4, Remis = Hitam Menang) |
| `5D` | Catur | Double Elimination + *Bracket Reset* (CCT) | `PRO_RESMI` | `SOLO` (1+0) | F1: `KNOCKOUT` | `SKOR_SWISS_CATUR` | **`GUGUR_2X_RESET`** | Juara LB menang `GF` memicu `GF-RESET` |
| `5E` | Catur | Online Timed Arena (*Lichess/Chess.com*) | `MODE_ALTERNATIF` | `SOLO` (1+0) | **`ARENA_TIMED`** | **`SKOR_ARENA_STREAK`** | `TANPA_GUGUR_SWISS` | `durasi_menit=90`, dasar `2-1-0`, Flame Streak `4-2-0`, Berserk `+1` |
| `5F` | Catur | FIDE Team Olympiad (4 Papan) & *Scheveningen* | `MODE_ALTERNATIF` | **`TIM`** (4+1) | **`TEAM_MATCH_SERIES`** / `SWISS` | **`SKOR_TEAM_BOARD`** | `TANPA_GUGUR_SWISS` | 4 Papan (`0..4.0` Board Pts), Match Pts `2-1-0`, OSB tie-breaker |
| `5G` | Catur | Club Quads (4P/Tier) & Chess960 / Bughouse 2v2 | `KOMUNITAS` | `SOLO` / `TIM` (2) | `GROUP_ROBIN` | `SKOR_SWISS_CATUR` | `CUTOFF_KLASEMEN` | Banyak grup kecil isi 4 pemain sesuai peringkat ELO |
| `6A` | eFootball | Group Stage 1 Leg + Knockout 1 Leg | `KOMUNITAS` | `SOLO` (1+0) | F1: `GROUP_ROBIN`<br>F2: `KNOCKOUT` | `SKOR_GOL` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_1X` | `3-1-0`, ET + Penalti di Knockout |
| `6B` | eFootball | *FIFAe World Cup* (DRR H2H-First + 2-Leg Agregat) | `PRO_RESMI` | `SOLO` / **`TIM`** (2+1) | F1: `GROUP_ROBIN` (2 Leg)<br>F2: `KNOCKOUT` (2 Leg) | `SKOR_GOL` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_1X` | `jumlah_leg=2`, `TIEBREAK_FIFAE_H2H_FIRST`, tanpa gol tandang + *Golden Goal* |
| `6C` | eFootball | Liga Penuh 1/2 Leg & *IFeL Multi-Mode* | `PRO_RESMI` | `SOLO` / `TIM` | `GROUP_ROBIN` (`1`/`2` Leg) atau `TEAM_MATCH_SERIES` | `SKOR_GOL` / `SKOR_TEAM_BOARD` | `CUTOFF_KLASEMEN` | 1v1 + 2v2 + 1v1 per seri klub atau Liga Klasik `3-1-0` |
| `6D` | eFootball | *Swiss League Stage* + Knockout | `KUALIFIKASI` | `SOLO` (1+0) | F1: `SWISS`<br>F2: `KNOCKOUT` | `SKOR_GOL` | F1: `CUTOFF_KLASEMEN`<br>F2: `GUGUR_1X` | 5 Ronde Swiss `3-1-0` (GD + Buchholz) -> Top 8 Knockout |
| `6E` | eFootball | Single / Double Elimination Cepat | `KOMUNITAS` | `SOLO` (1+0) | F1: `KNOCKOUT` | `SKOR_GOL` | `GUGUR_1X` / `GUGUR_2X` | Setiap laga wajib berlanjut ke ET/Penalti bila seri |
| `6F` | eFootball | Konami *Championship Open* Ladder (Tour-Challenge-Rank) | `KUALIFIKASI` | `SOLO` (1+0) | F1–F2: `LOBBY_POINTS`<br>F3: `GROUP_ROBIN` | `SKOR_GOL` | `CUTOFF_KLASEMEN` | Akumulasi poin event berjenjang menuju Top 16 Ranking |
| `6G` | eFootball | Co-op 2v2/3v3 & *Clan War King of the Hill* | `MODE_ALTERNATIF` | **`TIM`** (2–5 inti) | F1: `GAUNTLET` / `KNOCKOUT` | `SKOR_GOL` / `SKOR_TEAM_BOARD` | `GUGUR_1X` | Estafet anggota klan (*King of the Hill*) & mode kooperatif tim |

---

### 8.2 Arsitektur Implementasi Fase 3 pada Codebase ArenaForge (Java Swing + MariaDB)

Seluruh temuan pada Bab 1 s/d Bab 8 tidak berhenti sebagai teori dokumen, melainkan langsung diimplementasikan secara terpadu ke dalam arsitektur ArenaForge:
1. **Database MariaDB (`database/schema.sql` & `database/seed.sql`):** Skema diperluas secara ternormalisasi dengan kolom *mode override*, *kategori sistem*, aturan *2-leg*, *Grand Final format override*, *Swiss 3W/3L*, *Mode Kunci Juara* (`CHAMPION_RUSH`, `SMASH_RULE`, `CHECKMATE`, `POINT_RUSH_HEADSTART`), *Mode Reseed* (`SNAKE_RESEED`, `ROTASI_GRUP`), *Durasi Arena*, `ingame_uid`/`server_id`, `poin_headstart`, `skor_leg2`, serta **36 sistem turnamen bawaan** yang mencakup seluruh temuan utama ke-6 game.
2. **8 `StageEngine` & 7 `AturanSkor` Polimorfik:** Penambahan `GslGroupEngine`, `GauntletEngine`, `ArenaTimedEngine`, `TeamSeriesEngine`, `SkorArenaStreak`, `SkorTeamBoard`, plus pengayaan `BracketGenerator` (*Bracket Reset* & *Hybrid 6-Team*), `GroupRobinEngine` (*2-Leg*), `SwissPairingService` (*3W/3L + BO1->BO3*), `LobbyPointsEngine` (*Snake Reseed*), `StandingsService` (*Buchholz Cut-1, Sonneborn-Berger, Direct Encounter/H2H-First, Streak Flame, Eligible Unlock*), `MatchService` (*Kunci Juara Instan & GSL/Swiss 3W-3L*), dan `StageTransitionService` (*Point Rush Headstart Carryover*).
3. **Antarmuka Native Java Swing & Portal User:** Pembaruan `SystemExplorerPanel` (filter kategori + pencarian), `WizardSistemBaru` (komposer parameter penuh + semua preset baru), `PanelGslGroup`, `PanelArenaTimed`, `KanvasBagan` (*Gauntlet/Hybrid/GF-Reset*), `PanelPairingSwiss` (mode *Pool 3W/3L*), `PanelLobbyPot` (indikator *Eligible* + *Snake Reseed*), `DialogInputSkorH2H` (*Armageddon*, *Berserk*, *2-Leg Aggregate*, *Golden Goal*, *Team Board*), `DialogDaftarTurnamen` (*UID/Server ID* & *Mode Override*), serta `BannerStatusTim` yang menyorot posisi user dengan warna `#FF0000`.

---

## Daftar Referensi / Sumber Resmi

1. **Mobile Legends: Bang Bang (MLBB):**
   - MPL Indonesia Official Portal & Rules Overview — `https://id-mpl.com/`
   - Liquipedia Mobile Legends: *MPL Indonesia, MPL Philippines, MDL, M6 World Championship (Swiss Stage), MSC / EWC, & ESL Snapdragon Pro Series (GSL & Gauntlet Formats)* — `https://liquipedia.net/mobilelegends/`
2. **Free Fire (FF):**
   - Liquipedia Free Fire: *Free Fire World Series (FFWS Global Finals, FFWS SEA, FFWS Clash Squad), FFML, FFNS, Point Rush, Champion Rush & Placement Tables* — `https://liquipedia.net/freefire/`
   - Garena Free Fire Official Esports Rulebooks (Battle Royale Squad/Solo & Clash Squad Rules)
3. **PUBG Mobile (PUBGM):**
   - KRAFTON / Tencent Level Infinite — *PUBG Mobile Esports S.U.P.E.R (Standard and Universal PUBG Esports Ruleset)* — `https://www.krafton.com/`
   - Liquipedia PUBG Mobile: *PMGC (48-Team Survival & Last Chance, The Gauntlet, Warehouse 4v4 Tiebreaker), PMSL SEA (Super Weekend & Smash Rule), PMWC & SEA Games Rules* — `https://liquipedia.net/pubgmobile/`
4. **Magic Chess: Go Go (MCGG):**
   - Moonton Games — *Magic Chess: Go Go Rising Stars (MRS) & GO1 World Championship (Januari 2026 Jakarta)* — `https://www.moonton.com/`
   - Liquipedia Lab Wiki — *Magic Chess: Go Go (GO1 Stages, Checkmate 18 Points & 8-Player Lobby Tables)* — `https://liquipedia.net/`
5. **Catur (Chess):**
   - FIDE Handbook — *Section C.04 (Swiss Dutch Rules), Section C.07 (Tie-Break Regulations), Section E.I.01 (Laws of Chess & Armageddon), FIDE Chess Olympiad Team Rules, & FIDE World Fischer Random (Chess960)* — `https://handbook.fide.com/`
   - Lichess & Chess.com Official Documentation — *Arena Tournaments (2-1-0 Scoring, Win Streak Flame & Berserk Mechanics)* — `https://lichess.org/` & `https://www.chess.com/`
   - Champions Chess Tour (Double Elimination Bracket Reset Rules) & PB PERCASI Juklak/Juknis Nasional
6. **eFootball:**
   - Konami Official — *eFootball™ Championship Open (Round 1 Tour, Round 2 Challenge, Round 3 Ranking) & eFootball.Pro Co-op* — `https://www.konami.com/efootball/`
   - FIFA.GG — *FIFAe World Cup featuring eFootball™ (Mobile 1v1, Console 2v2, DRR Group H2H-First, 2-Leg Aggregate & Golden Goal)* — `https://www.fifa.gg/`
   - Indonesian Football Esports League (IFeL) & EFCI Community Crew Battle / Clan War Formats
