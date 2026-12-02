# PROMPT RISET MENDALAM GAME & SISTEM TURNAMEN — ARENAFORGE (ANTIGRAVITY)

Kamu adalah **Senior Esports Tournament Analyst, Technical Researcher, dan Software Architect** untuk proyek **ArenaForge (Kelompok 3 — PBOL)**.

Tugas utamamu adalah melakukan **riset mendalam secara otonom menggunakan internet (web search, browsing, dan seluruh tool yang tersedia)** terhadap **6 game** yang dipertandingkan di ArenaForge, lalu menyusun seluruh hasil riset tersebut ke dalam satu file dokumentasi Markdown baru yang **sangat lengkap, akurat, terverifikasi, dan mudah dipahami**.

> **Catatan Kualitas:** Tidak perlu terburu-buru. Gunakan seluruh waktu dan tool pencarian yang dibutuhkan untuk memverifikasi *rulebook* resmi terbaru (esports internasional, nasional, maupun standar turnamen kampus/komunitas) agar hasilnya benar-benar matang dan siap dipakai langsung oleh tim developer maupun dicantumkan ke laporan proyek.

---

## 1. TARGET OUTPUT FILE
Setelah seluruh riset selesai, kamu **WAJIB** membuat dan menyimpan file output di dalam repositori ini dengan path:
`laporan/RISET_MENDALAM_GAME_ARENAFORGE.md`

*(Jika folder `laporan/` belum ada, buat foldernya terlebih dahulu).*

---

## 2. DAFTAR 6 GAME & FOKUS RISET WAJIB

Lakukan pencarian internet dan verifikasi aturan resmi untuk keenam game berikut. Setiap game wajib dibedah dari **aturan peserta & role**, lalu **minimal 2 hingga 3 sistem turnamen yang paling umum dipakai** (mulai dari skala kecil/komunitas hingga skala besar/resmi), beserta seluruh **"anak-anak" (sub-aturan)** di dalam setiap sistemnya:

### Game 1: Mobile Legends: Bang Bang (MLBB) — *PIC: Juda*
- **Referensi yang wajib dicari:** Rulebook MPL (Indonesia/Global), M-Series World Championship, MSC, dan standar turnamen kampus/komunitas.
- **Detail wajib dibedah:**
  - Roster: jumlah pemain inti (5), batas cadangan resmi, role standar (*EXP Laner, Jungler, Mid Laner, Gold Laner, Roamer*).
  - Sistem Turnamen:
    1. *Single Elimination* (Turnamen Cepat / Kualifikasi Terbuka).
    2. *Group Stage / Regular Season (Round Robin) + Double Elimination Playoff* (Upper & Lower Bracket).
    3. *Swiss Stage + Playoff* (seperti format M-Series terbaru — cek aturan 3-win lolos / 3-loss gugur).
  - Rincian per fase: BO1/BO3/BO5/BO7, aturan *Match Point* vs *Net Game Win (NGW)*, urutan *tie-breaker* resmi, serta alur turun dari Upper ke Lower Bracket.

### Game 2: Free Fire (FF) — *PIC: Viter*
- **Referensi yang wajib dicari:** Rulebook FFWS (Free Fire World Series), FFML, dan turnamen komunitas 12 tim.
- **Detail wajib dibedah:**
  - Roster: jumlah pemain inti (4), batas cadangan, role umum (*Rusher, Support, Sniper, Flanker/IGL*).
  - Sistem Turnamen:
    1. *Kualifikasi Pot/Grup (12 Tim/Lobby) -> Grand Final*.
    2. *League / Knockout Stage -> Point Rush -> Grand Final (Champion Rush)*.
  - Rincian per fase: Tabel resmi **Placement Point peringkat 1 sampai 12** + **Kill Point**, jumlah match/map per hari, aturan *cutoff* lolos antar pot, penjelasan mekanisme *Point Rush* & *Champion Rush* (jika diterapkan), dan urutan *tie-breaker* resmi (Booyah -> Placement -> Kill -> Posisi match terakhir).

### Game 3: PUBG Mobile (PUBGM) — *PIC: Fahri*
- **Referensi yang wajib dicari:** Rulebook PMGC, PMSL, PMNC, dan sistem poin resmi **S.U.P.E.R**.
- **Detail wajib dibedah:**
  - Roster: jumlah pemain inti (4), batas cadangan, role umum (*IGL, Fragger/Rusher, Support, Scout/Sniper*).
  - Sistem Turnamen:
    1. *Group Stage (Rotasi Grup, misal 24 tim dibagi 3 grup A/B/C main bergantian di lobby 16 tim) -> Grand Final*.
    2. *Direct Final / Akumulasi Match (16 Tim)*.
    3. *Smash Rule* (jika dipakai di Grand Final resmi — jelaskan syarat poin ambang batas + WWCD).
  - Rincian per fase: Tabel resmi **S.U.P.E.R Placement Point peringkat 1 sampai 16** + **Elimination Point**, jumlah match per hari, mekanisme rotasi grup, aturan *cutoff*, dan urutan *tie-breaker* resmi (WWCD -> Placement -> Elimination -> Posisi match terakhir).

### Game 4: Magic Chess: Go Go (MCGG) — *PIC: Randi*
- **Referensi yang wajib dicari:** Rulebook turnamen resmi Magic Chess: Go Go / Magic Chess (Moonton) serta standar turnamen *Auto-Battler* 8 pemain (*TFT / MCGG*).
- **Detail wajib dibedah:**
  - Roster: Solo (1 pemain = 1 slot), cek apakah ada atribut pendaftaran tambahan (misal ID Server, *Commander*, atau cukup Nickname/ID).
  - Sistem Turnamen:
    1. *Multi-Lobby Cutoff* (misal 32/16 pemain dibagi ke lobby isi 8, Top 4 tiap lobby lolos ke babak selanjutnya).
    2. *Point Accumulation / Swiss-Lobby Reseed* (beberapa ronde dengan pengacakan ulang lobby berdasarkan poin).
    3. *Checkmate Format* di Grand Final (mencapai ambang poin tertentu lalu wajib finis #1 untuk mengunci gelar juara).
  - Rincian per fase: Tabel poin resmi untuk **posisi finis 1 sampai 8** dalam 1 lobby, jumlah ronde sebelum eliminasi, syarat lolos, dan urutan *tie-breaker* resmi (jumlah finis #1, rata-rata peringkat, posisi match terakhir).

### Game 5: Catur (Chess) — *PIC: Juda*
- **Referensi yang wajib dicari:** Standar FIDE / PERCASI untuk turnamen catur klasik, rapid, dan blitz.
- **Detail wajib dibedah:**
  - Roster: Solo (1v1), atribut penting (Rating/ELO, penentuan bidak **Putih vs Hitam** tiap ronde, dan kontrol waktu seperti *Rapid/Blitz*).
  - Sistem Turnamen:
    1. *Swiss System* (paling umum di turnamen catur).
    2. *Round Robin* (setengah kompetisi / kompetisi penuh).
    3. *Knockout* (Sistem Gugur — cek aturan *Armageddon* atau *Tiebreak Rapid/Blitz* jika skor seri).
  - Rincian per fase: Skor `1` (Menang), `0.5` (Remis/Seri), `0` (Kalah), aturan *Bye*, prinsip **pairing Swiss** (poin sama bertemu, tidak mengulang lawan, keseimbangan Putih/Hitam), dan urutan *tie-breaker* resmi (*Direct Encounter*, *Buchholz*, *Sonneborn-Berger*).

### Game 6: eFootball — *PIC: Juda*
- **Referensi yang wajib dicari:** Rulebook *eFootball Championship Open*, *IFeL*, dan *FIFAe World Cup*.
- **Detail wajib dibedah:**
  - Roster: Solo (1v1) dan cek standar mode 2v2 (*Co-op*) jika ada, serta aturan pemilihan klub/tim (*Authentic Team* vs *Dream Team*).
  - Sistem Turnamen:
    1. *Group Stage (Round Robin) + Knockout*.
    2. *League (Round Robin penuh / 1 leg atau 2 leg)*.
    3. *Single / Double Elimination Knockout*.
  - Rincian per fase: Sistem poin `3 - 1 - 0`, durasi match standar, urutan *tie-breaker* klasemen (Poin -> *Head-to-Head* -> Selisih Gol/GD -> Gol Memasukkan/GF), dan aturan seri di fase gugur (*Extra Time* -> *Penalty Shootout* / *Golden Goal*).

---

## 3. RISET TAMBAHAN (UX PORTAL USER & PEMETAAN SISTEM ADMIN)

Selain 6 game di atas, tambahkan 2 bab khusus di bagian akhir dokumen hasil riset:

1. **Riset UX Portal User — "Turnamen Saya" (*PIC: Viter*):**
   - Peta informasi lengkap ketika User masuk ke menu **Turnamen Saya -> Pilih Game/Turnamen**:
     - **Tab Jadwal & Bracket/Lobby:** Data wajib apa yang tampil untuk game 1v1 vs game Lobby 8–16 peserta.
     - **Tab Klasemen:** Perbandingan struktur kolom tabel klasemen untuk setiap tipe game (MLBB, eFootball, Catur, FF, PUBG, MCGG).
     - **Status Tim / Peserta:** Daftar lengkap seluruh kemungkinan status (`TERDAFTAR`, `MENUNGGU_JADWAL`, `SEDANG_BERTANDING`, `UPPER_BRACKET`, `LOWER_BRACKET`, `LOLOS_FASE`, `GUGUR`, `JUARA`) beserta arti dan contoh teks banner status untuk user.
2. **Pemetaan ke Arsitektur ArenaForge — Admin System Builder (*PIC: Daffa*):**
   - Buat **tabel pemetaan (mapping matrix)** yang menghubungkan seluruh sistem turnamen hasil riset dari ke-6 game ke dalam blok bangunan ArenaForge (Java Swing + MariaDB):
     - `TipePeserta` (`TIM` / `SOLO`)
     - `TipeFase` (`KNOCKOUT`, `GROUP_ROBIN`, `SWISS`, `LOBBY_POINTS`)
     - `TipeSkor` (`SkorBO`, `SkorGol`, `SkorSwissCatur`, `SkorBattleRoyale`, `SkorSoloLobby`)
     - `AturanEliminasi` (`GUGUR_1X`, `GUGUR_2X`, `CUTOFF_KLASEMEN`, `TANPA_GUGUR_SWISS`)
   - Catat jika ada aturan khusus hasil riset (seperti *Smash Rule*, *Point Rush*, *Checkmate*, atau *Swiss MLBB*) yang bisa diwujudkan lewat konfigurasi `WizardSistemBaru` atau perlu pengembangan tambahan di masa depan.

---

## 4. STANDAR FORMAT DOKUMEN OUTPUT (`laporan/RISET_MENDALAM_GAME_ARENAFORGE.md`)

Agar dokumen hasil riset sangat enak dibaca oleh seluruh anggota kelompok (Juda, Viter, Fahri, Randi, Daffa) sekaligus mudah dijadikan rujukan teknis:

1. **Daftar Isi** di bagian paling atas.
2. **Ringkasan Perbandingan 6 Game (Quick Reference Table):** 1 tabel ringkas membandingkan keenam game (Mode, Roster, Jumlah Peserta/Match, Format Utama, Rumus Skor, Tipe Bracket).
3. **Bab Khusus per Game (Bab 1 s/d Bab 6):** Setiap game WAJIB mengikuti struktur 6 poin seragam:
   - **1. Identitas Peserta, Roster & Role** (tabel jelas).
   - **2. Daftar Kebiasaan Sistem Turnamen** (minimal 2–3 sistem).
   - **3. Bedah Detail Setiap Sistem Turnamen** — untuk *setiap* sistem (Sistem A, Sistem B, Sistem C), jelaskan per fasenya:
     - *Alur Fase (Diagram teks horizontal)*
     - *Struktur 1 Match (Jumlah peserta & format BO/ronde)*
     - *Pengaturan Skor & Tabel Poin Lengkap* (wajib pakai tabel Markdown untuk Placement Point FF/PUBG/MCGG)
     - *Urutan Tie-Breaker (1 -> 2 -> 3 -> dst.)*
     - *Bentuk Bracket / Visualisasi UI*
     - *Sistem Eliminasi & Syarat Lolos*
   - **4. Contoh Skenario Singkat (Mini-Simulasi):** Berikan 1 contoh konkret alur turnamen (misal 16 tim atau 24 tim) dari awal sampai ketemu juara agar pembaca langsung paham cara kerjanya.
4. **Bab 7: Desain Informasi Portal User (Viter)** & **Bab 8: Matriks Pemetaan ke Sistem Admin ArenaForge (Daffa)**.
5. **Daftar Referensi / Sumber Resmi:** Cantumkan tautan atau nama *rulebook* resmi yang ditemukan saat browsing agar riset bisa dipertanggungjawabkan secara akademis.

---

## 5. ATURAN EKSEKUSI
- **Wajib gunakan internet/browsing** untuk memastikan angka tabel poin (FFWS 1–12, PUBGM S.U.P.E.R 1–16, MCGG 1–8, FIDE Swiss, MPL/M-Series, eFootball) benar-benar akurat dan bukan sekadar tebakan.
- Gunakan bahasa Indonesia yang jelas, rapi, teknis namun mudah dipahami mahasiswa.
- Setelah file `laporan/RISET_MENDALAM_GAME_ARENAFORGE.md` selesai ditulis, lakukan pengecekan ulang kelengkapan seluruh 6 game, tabel poin, dan pemetaan ke ArenaForge, lalu berikan ringkasan singkat hasil risetnya di akhir jawaban.