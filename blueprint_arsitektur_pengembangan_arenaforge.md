# Blueprint Arsitektur, Alur UX, Logika & Database — ArenaForge

Dokumen ini menjadi acuan utama pengembangan aplikasi desktop **ArenaForge** (Kelompok 3 — PBOL) menggunakan **100% Java & Java Swing** (tanpa JavaFX/framework web) yang terhubung dengan database **PostgreSQL (JDBC)**.

---

## 1. Kondisi Saat Ini vs. Target Pengembangan (Gap Analysis)

Struktur awal repositori `Kelompok3-PBOL` sudah memiliki pondasi Java Swing yang modular (`model`, `halaman`, `user`, `ui`), tetapi masih memiliki beberapa keterbatasan yang perlu diselesaikan untuk mencapai target baru:

| Aspek | Kondisi Sekarang di Repo | Target (Goal) Baru | Celah yang Harus Diselesaikan |
| :--- | :--- | :--- | :--- |
| **Jenis Game & Role** | Masih generik (`Game`, `Player`, `Team`) tanpa aturan spesifik per game. | 6 game spesifik: **MLBB, Free Fire, PUBG Mobile, MCGG, Catur, eFootball**, lengkap dengan role & validasi roster. | Membuat `GameProfile` dengan aturan solo/tim, jumlah pemain inti/cadangan, dan daftar role per game. |
| **Mesin Pertandingan** | Terbatas pada format 1v1 (`Match`, `GroupMatch`, `KnockoutMatch`) dan satu tipe bagan (`BaganGugur`). | Mendukung Head-to-Head Tim (BO), Solo dengan Remis/Swiss (Catur), Gol (eFootball), hingga **Multi-Team/Solo Lobby** (FF, PUBG, MCGG). | Membangun 4 mesin fase generik (`KNOCKOUT`, `GROUP_ROBIN`, `SWISS`, `LOBBY_POINTS`) dan strategi skor polimorfik. |
| **Navigasi & UX** | Pola CRUD sidebar terpisah (9 menu), area kosong lebar, panitia harus bolak-balik menu. | Alur **Game-First, System-Driven**: `Pilih Game -> Pilih/Buat Sistem -> Live Preview Bracket -> Ruang Turnamen`. | Memangkas sidebar menjadi 4 menu utama + navigasi *drill-down* dengan *Breadcrumb* dan *Split-View*. |
| **Portal User** | Model data User (`DataPortal`, `Lomba`, `Laga`) terpisah dari Admin (`DataSementara`, `Tournament`, `Match`). | User melihat daftar lomba yang diikuti, masuk ke detail game, lalu melihat **Jadwal & Bracket, Klasemen, dan Status Tim** secara *real-time*. | Menyatukan sumber data Admin dan User ke satu database **PostgreSQL** (*Single Source of Truth*). |
| **Fitur Admin** | Format turnamen masih di-*hardcode* di `TurnamenPanel` & `TurnamenFormDialog`. | **Admin bisa membuat sistem pertandingan baru** secara dinamis (aturan, fase, skor, dan bracket) lewat antarmuka Java Swing. | Membangun *Wizard System Builder* (4 langkah) dan renderer bracket dinamis berbasis `Graphics2D`. |

---

## 2. Identitas Visual & Color Palette Resmi (100% Native Swing)

Aplikasi tetap mempertahankan **4 warna resmi Hitam–Merah** sebagai identitas *esports* ArenaForge. Agar tampilan terasa modern, tegas, dan tidak melelahkan mata, pemakaian warna diatur menggunakan **hierarki porsi layar dan transparansi (*alpha*)** di `Tema.java`.

### A. Pembagian Peran 4 Warna Resmi

| Lapisan Palet | Hex Code | Porsi Layar | Peran di UI ArenaForge |
| :--- | :--- | :--- | :--- |
| **1. Hitam Pekat** | `#000000` | ~65–70% | Latar belakang utama (*canvas*), area kanvas bracket, dan ruang bernapas (*whitespace*). |
| **2. Merah Marun Gelap** | `#700000` | ~20% | Permukaan kartu (dengan *alpha*), header tabel, kotak match normal, dan border tipis. |
| **3. Merah Crimson** | `#C00000` | ~8% | Tombol aksi utama (*Simpan Sistem*, *Buat Turnamen*, *Generate Bracket*) dan header fase aktif. |
| **4. Merah Terang** | `#FF0000` | ~2% | **Aksen fokus saja:** indikator aktif 3px, border saat *hover*, badge `LIVE`, garis jalur pemenang, dan highlight `TIM ANDA`. |

* **Warna Teks Pendukung:** Putih (`#FFFFFF`) untuk judul & nama tim, Abu Terang (`#BDBDBD`) untuk label/subjudul, Abu Gelap (`#6E6E6E`) untuk status gugur/nonaktif.

### B. Teknik Membuat Java Swing Terlihat Modern & Smooth

1. **Layering dengan Transparansi (*Alpha*):**
   * Permukaan kartu normal: `new Color(112, 0, 0, 42)` di atas `#000000` dengan border 1px `#700000` dan sudut melengkung (`radius 12px`).
   * Kondisi *hover*: naik ke `new Color(192, 0, 0, 55)` dengan border 1.5px `#FF0000` dan kursor `Cursor.HAND_CURSOR`.
   * Gunakan `GradientPaint` miring (`#000000` ke `new Color(112, 0, 0, 140)`) pada Kartu Game dan Banner Status Tim User.
2. **Wajib Anti-Aliasing di `paintComponent`:**
~~~java
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
~~~
3. **Pembeda Status Tanpa Keluar Palet:**
   * **Sedang Main / Tim Anda / Juara:** Latar solid `#FF0000` atau `#C00000`, teks `#FFFFFF` tebal.
   * **Lolos / Aktif:** Latar marun `#700000`, border `#C00000`, teks `#FFFFFF`.
   * **Menunggu:** Transparan, border `#700000`, teks `#BDBDBD`.
   * **Gugur / Selesai:** Meredup (*dimmed*), border `new Color(112, 0, 0, 90)`, teks `#6E6E6E`.
4. **Anti-Lag dengan `SwingWorker`:** Semua query PostgreSQL wajib dijalankan di dalam `SwingWorker<T, Void>` (bukan langsung di *Event Dispatch Thread*), sehingga *hover*, *scroll*, dan animasi tidak pernah *freeze*.
5. **Interaksi Halus:**
   * Semua `JScrollPane` wajib memakai `getVerticalScrollBar().setUnitIncrement(16)`.
   * Kanvas bracket mendukung **drag-to-pan** (geser kanvas dengan klik-tahan mouse) dan **hitbox klik** (`Map<Rectangle, Pertandingan>`).
   * Gunakan **Toast Notification** mengambang di pojok kanan bawah (`JLayeredPane` + `javax.swing.Timer` 2,5 detik) untuk konfirmasi simpan data, bukan `JOptionPane` berulang.
   * Sediakan **Empty State** rapi (kartu terpusat + 1 tombol aksi) saat daftar turnamen kosong.

---

## 3. Alur Aplikasi (UX Flow: Game-First, System-Driven)

Sidebar kiri dipangkas menjadi **4 menu utama** agar area kerja lega, dibantu **Breadcrumb** di bagian atas layar (contoh: `Pilih Game > Mobile Legends > Sistem: Group + Double Elim`):

* **Sidebar Panitia:** `Beranda` | `Game & Sistem` | `Turnamen Aktif` | `Data Tim & Player`
* **Sidebar User:** `Turnamen Saya` | `Cari Game & Lomba` | `Tim & Roster Saya` | `Profil & Statistik`

### Diagram Alur Utama
~~~text
[ 1. GAME HUB ]               [ 2. SYSTEM EXPLORER (SPLIT VIEW) ]               [ 3. RUANG TURNAMEN ]
Grid 6 Kartu Game  --(klik)--> Kiri : Daftar Sistem + Info Role/Roster  --(aksi)--> Ruang Terpadu 1 Layar
(ML, FF, PUBG,                 Kanan: Alur Fase (Stage Pipeline)                    • Panitia: Klik match
 MCGG, Catur,                         + Preview Visual Bracket/Lobby                  langsung input skor
 eFootball)                           secara LIVE saat fase diklik                  • User: Banner Status Tim
                                                                                      & Highlight posisi
~~~

### Tahap 1 — Game Hub (Layar Pilih Game)
Menampilkan **6 kartu game dalam grid 3x2** (MLBB, Free Fire, PUBG Mobile, MCGG, Catur, eFootball). Setiap kartu menampilkan nama game, badge mode (`5v5 Tim`, `4v4 Squad`, `8P Solo Lobby`, `1v1 Solo`), jumlah sistem pertandingan yang tersedia, serta jumlah turnamen aktif.

### Tahap 2 — System Explorer (Split-View Interaktif)
Saat masuk ke satu game, layar terbagi dua (**Kiri 32% : Kanan 68%**):
* **Panel Kiri (Info Game & Daftar Sistem):**
  * Ringkasan kompak aturan game (jumlah pemain inti/cadangan & kapsul Role).
  * Daftar sistem turnamen milik game tersebut (item aktif ditandai bar vertikal 4px `#FF0000`).
  * Khusus Panitia: tombol **`+ Buat Sistem Baru`** di bagian bawah.
* **Panel Kanan (Blueprint & Live Bracket Preview):**
  * Begitu sebuah sistem di kiri diklik, panel kanan langsung menampilkan:
    1. **4 Metrik Aturan Ringkas:** Format Match, Rumus Skor, Tie-Breaker, dan Sistem Eliminasi.
    2. **Stage Pipeline (Anak-anak Sistem):** Diagram alur fase horizontal yang bisa diklik, misalnya:
       `[ Fase 1: Group Stage (16 Tim) ] ---> [ Top 8 Lolos ] ---> [ Fase 2: Double Elim Playoff ]`
    3. **Kanvas Live Preview Bracket:** Mengklik setiap kotak fase di atas langsung menggambar pratinjau visualnya di kanvas bawah (bagan pohon Upper/Lower, tabel grup dengan garis zona lolos, grid Pot/Lobby 8–16 peserta, atau meja pairing Swiss).
    4. **Tombol Aksi Utama:**
       * Panitia: **`Gunakan Sistem Ini`** (langsung membuka form buat turnamen tanpa atur ulang aturan).
       * User: **`Lihat Turnamen dengan Sistem Ini`** (melihat daftar lomba aktif untuk mendaftar).

### Tahap 3 — Ruang Turnamen Terpadu (Panitia vs. User)
Saat masuk ke turnamen aktif, Panitia dan User melihat struktur layar yang sama dengan **Stage Switcher** (pindah Fase 1 / Fase 2 / Final) dan **Tab Kontekstual** (`Jadwal & Bracket/Lobby`, `Klasemen`, `Peserta`):

* **Pengalaman Panitia:**
  * **Input Skor di Tempat (*In-Place Editing*):** Klik langsung kotak match di kanvas bracket (atau kartu Lobby) untuk membuka dialog input skor/peringkat & kill. Saat disimpan, PostgreSQL diperbarui, klasemen dihitung ulang otomatis, dan pemenang melaju ke slot ronde berikutnya.
  * **Transisi Fase 1 Klik:** Saat semua laga di Fase $N$ selesai, tombol **`Kunci & Lanjut ke Fase Berikutnya`** menyala untuk memindahkan Top $X$ peserta sesuai tie-breaker ke Fase $N+1$.
* **Pengalaman User:**
  * **Menu `Turnamen Saya`:** Menampilkan kartu lomba yang sedang diikuti user.
  * **Banner Status Tim (Paling Atas):** Menampilkan status instan, contoh:
    `Tim Anda: Garuda Esports | Status: LOLOS SEMIFINAL (Upper) | Laga Berikutnya: vs Phoenix (19:00)`
  * **Auto-Highlight:** Kotak tim user di Bracket, baris di Klasemen, maupun slot di Lobby otomatis disorot dengan border `#FF0000` dan tag `TIM ANDA`.
  * **Validasi Pendaftaran Otomatis:** Form otomatis menyesuaikan tipe game (wajib isi 5 pemain + role untuk MLBB; pendaftaran 1 klik untuk Solo Catur/MCGG).

### Tahap 4 — Alur Wizard Admin: Buat Sistem Pertandingan Baru (4 Langkah `CardLayout`)
1. **Step 1 — Identitas Sistem:** Pilih Game (atau buat game baru), nama sistem, dan deskripsi singkat.
2. **Step 2 — Susun Fase (*Multi-Stage*):** Tambah 1 atau lebih fase secara berurutan (misal: *Group Stage* -> *Playoff*), tentukan tipe mesin fase, kapasitas peserta, dan batas lolos (*cutoff*) ke fase berikutnya.
3. **Step 3 — Aturan Skor, Tie-Breaker & Eliminasi:** Pilih mesin skor (`SkorBO`, `SkorGol`, `SkorSwissCatur`, `SkorBattleRoyale`, `SkorSoloLobby`), isi tabel poin placement/kill jika bertipe lobby, pilih tie-breaker, dan atur syarat gugur.
4. **Step 4 — Live Preview & Simpan:** Tampilkan simulasi kanvas bracket/tabel dari konfigurasi yang dibuat, lalu simpan utuh ke PostgreSQL agar langsung muncul di *System Explorer*.

---

## 4. Arsitektur OOP & Mesin Turnamen (Murni Java)

Hindari percabangan `if (game.equals("MLBB"))` yang kaku. Gunakan pola **Komposisi, Strategy Pattern, dan Factory Pattern**.

### A. Hierarki Model Data (`arenaforge.model`)
~~~text
GameProfile (MLBB, FF, PUBG, MCGG, Catur, eFootball)
 ├── tipePeserta: TIM / SOLO
 ├── jumlahInti, maksCadangan
 ├── daftarRole: List<String>
 └── daftarSistem: List<SistemTurnamen>

SistemTurnamen (Blueprint bawaan atau buatan Admin)
 ├── namaSistem
 ├── deskripsi
 └── daftarFase: List<FaseTurnamen>

FaseTurnamen (Satu tahapan di dalam sistem)
 ├── urutanFase, namaFase
 ├── tipeFase: Enum (KNOCKOUT, GROUP_ROBIN, SWISS, LOBBY_POINTS)
 ├── pesertaPerMatch, formatBoAtauRonde, batasLolos
 ├── aturanSkor: Interface AturanSkor (Polimorfisme)
 └── aturanEliminasi: Enum (GUGUR_1X, GUGUR_2X, CUTOFF_KLASEMEN, TANPA_GUGUR_SWISS)
~~~

### B. 4 Tipe Mesin Fase (`TipeFase`) & Komponen Visual (`RendererFactory`)

| Tipe Engine (`TipeFase`) | Cocok Untuk | Struktur Match | Komponen Swing (`RendererFactory`) |
| :--- | :--- | :--- | :--- |
| **`KNOCKOUT`** *(Single / Double Elim)* | MLBB, Catur, eFootball | 2 peserta per match (BO1/BO3/BO5/BO7) | `KanvasBaganPohon` (`JPanel` + `Graphics2D`, garis siku Upper/Lower) |
| **`GROUP_ROBIN`** *(Liga / Fase Grup)* | MLBB, eFootball, Catur | 2 peserta per match, saling bertemu di grup | `PanelKlasemenGrup` (kartu per grup + garis batas zona lolos) |
| **`SWISS`** *(Pairing Poin)* | Catur (opsional MLBB) | 2 peserta per meja, pairing dinamis per ronde tanpa ulang lawan | `PanelPairingSwiss` (daftar Meja Putih vs Hitam + tombol ronde berikutnya) |
| **`LOBBY_POINTS`** *(Multi-Peserta)* | FF (12 Tim), PUBG (16 Tim), MCGG (8 Solo) | 8–16 peserta bermain serentak dalam 1 room selama $N$ ronde | `PanelLobbyPot` (grid kartu Pot/Lobby + tabel klasemen akumulasi poin) |

### C. 5 Implementasi Strategi Skor (`Interface AturanSkor`)
* **`SkorBO` (MLBB):** Hitung menang/kalah seri BO, *Match Point*, *Net Game Win*, tie-breaker *Head-to-Head*.
* **`SkorGol` (eFootball):** Poin `3 - 1 - 0`, Selisih Gol (GD), Gol Memasukkan (GF), dukungan *Extra Time* & Adu Penalti di fase gugur.
* **`SkorSwissCatur` (Catur):** Poin `1.0` (Menang), `0.5` (Remis), `0.0` (Kalah) bertipe `double`/`BigDecimal`, tie-breaker *Buchholz* (jumlah skor lawan yang pernah dihadapi).
* **`SkorBattleRoyale` (FF & PUBG):** Tabel *Placement Point* (peringkat 1–12 atau 1–16) + `(jumlah_kill * bobot_kill)`, tie-breaker: jumlah *Booyah/WWCD* -> total *Placement* -> total *Kill* -> posisi match terakhir.
* **`SkorSoloLobby` (MCGG):** Tabel poin finis peringkat 1–8 per match, tie-breaker: jumlah finis #1 -> rata-rata peringkat -> posisi match terakhir.

### D. Alur Otomatis `StageTransitionService`
1. Panitia menyimpan skor pertandingan ke PostgreSQL.
2. `MatchService` memproses hasil sesuai `TipeFase`:
   * **`KNOCKOUT`:** Pemenang otomatis mengisi `next_win_match_id`; yang kalah turun ke `next_lose_match_id` (jika *Double Elimination*) atau berubah status menjadi `GUGUR` (jika *Single Elimination*).
   * **`GROUP_ROBIN` / `LOBBY_POINTS` / `SWISS`:** `StandingsService` menghitung ulang klasemen dan mengurutkan berdasarkan *tie-breaker*.
3. Saat seluruh pertandingan di Fase $N$ selesai, transisi fase mengambil Top $X$ sesuai `batasLolos`, mengubah status mereka menjadi `LOLOS`, sisanya `GUGUR`, lalu men-generate jadwal/bracket Fase $N+1$.

---

## 5. Arsitektur Database PostgreSQL (Single Source of Truth)

Untuk menghapus duplikasi antara sisi Admin (`DataSementara`) dan sisi User (`DataPortal`), seluruh aplikasi menggunakan arsitektur 3 lapis dengan JDBC murni (`org.postgresql:postgresql` di `pom.xml`):

~~~text
[ Swing UI (halaman / user / ui) ]  --> Tampilan & event klik (via SwingWorker)
                |
                v
[ Service & Engine (arenaforge.service) ]  --> Logika bracket, skor, validasi, transisi fase
                |
                v
[ Repository / DAO (arenaforge.dao) ]  --> Query SQL via JDBC (PreparedStatement)
                |
                v
[ PostgreSQL Database ]
~~~

### Skema Tabel Relasional Inti

1. **Pengguna & Master Game**
   * `users` (`id`, `username`, `password_hash`, `nama_lengkap`, `role_akun` [`PANITIA`/`USER`])
   * `games` (`id`, `nama_game`, `tipe_peserta` [`TIM`/`SOLO`], `jml_inti`, `maks_cadangan`, `deskripsi`)
   * `game_roles` (`id`, `game_id`, `nama_role`)
2. **Blueprint Sistem Pertandingan (Dinamis — Mendukung Sistem Buatan Admin)**
   * `sistem_turnamen` (`id`, `game_id`, `nama_sistem`, `deskripsi`, `dibuat_oleh`, `is_bawaan`)
   * `fase_sistem` (`id`, `sistem_id`, `urutan_fase`, `nama_fase`, `tipe_fase`, `tipe_skor`, `peserta_per_match`, `format_bo_atau_ronde`, `jml_lolos`, `aturan_eliminasi`, `aturan_tiebreaker`)
   * `aturan_poin_peringkat` (`id`, `fase_sistem_id`, `peringkat`, `poin_placement`, `poin_per_kill`)
3. **Tim, Roster & Pendaftaran**
   * `teams` (`id`, `game_id`, `nama_tim`, `tag_tim`, `kapten_user_id`)
   * `team_members` (`id`, `team_id`, `user_id`, `nickname_ingame`, `game_role_id`, `is_cadangan`)
4. **Eksekusi Turnamen & Pertandingan**
   * `turnamen` (`id`, `game_id`, `sistem_id`, `nama_turnamen`, `tanggal_mulai`, `status` [`PENDAFTARAN`/`BERLANGSUNG`/`SELESAI`], `fase_aktif_id`)
   * `peserta_turnamen` (`id`, `turnamen_id`, `team_id`, `user_id`, `status_peserta` [`TERDAFTAR`/`AKTIF`/`UPPER`/`LOWER`/`LOLOS`/`GUGUR`/`JUARA`], `posisi_akhir`)
   * `pertandingan` (`id`, `turnamen_id`, `fase_sistem_id`, `kode_grup_atau_lobby`, `ronde_ke`, `slot_urutan`, `jadwal_waktu`, `status_match`, `next_win_match_id`, `next_lose_match_id`)
   * `hasil_peserta_match` (`id`, `pertandingan_id`, `peserta_id`, `skor_utama`, `poin_diperoleh`, `peringkat_lobby`, `jumlah_kill`, `gol_masuk`, `gol_kebobolan`, `status_hasil` [`MENANG`/`SERI`/`KALAH`])

> **Alasan Desain Tabel `hasil_peserta_match`:** Memisahkan peserta dari tabel `pertandingan` (tidak memakai kolom statis `tim_a_id` dan `tim_b_id`) memungkinkan satu baris `pertandingan` menampung **2 peserta** (MLBB, Catur, eFootball) maupun **8, 12, hingga 16 peserta sekaligus** (MCGG, Free Fire, PUBG Mobile) dalam skema SQL yang identik.

---

## 6. Panduan Riset Materi Game (Tahap 1 Tim)

Sebelum menulis kode per game, setiap anggota wajib menyusun dokumen riset menggunakan **6 poin wajib** berikut agar hasilnya bisa langsung dipetakan ke tabel `fase_sistem` dan `AturanSkor`:

### Checklist 6 Poin Wajib per Game
1. **Aturan Pemain & Role:** Mode (*Solo* vs *Tim*), jumlah pemain inti wajib, batas maksimal cadangan, serta daftar role resmi (atau atribut pengganti jika solo).
2. **Kebiasaan Sistem Turnamen:** Minimal 2 format turnamen yang paling sering dipakai (beserta urutan anak fasenya, misal *Fase Grup -> Playoff*).
3. **Struktur 1 Pertandingan (Match):** Jumlah peserta yang bertanding bersamaan dalam 1 match (2, 8, 12, atau 16) dan format seri (BO1/BO3/BO5, jumlah ronde/map, atau 1/2 leg).
4. **Pengaturan Skor & Tie-Breaker:** Rumus poin utama serta urutan penentu peringkat jika total poin sama.
5. **Bentuk Bracket / Visualisasi:** Apakah memakai Bagan Pohon (*Single/Double Elim*), Tabel Grup, Daftar Pairing Ronde (*Swiss*), atau Tabel Pot/Lobby.
6. **Sistem Eliminasi & Syarat Lolos:** Kondisi gugur dan syarat lolos ke babak berikutnya (*cutoff* Top $X$, kalah 1x/2x, atau akumulasi poin penuh).

### Acuan Validasi per Game

* **Mobile Legends (MLBB) — Juda:** 5 inti + 1–2 cadangan | Role: EXP, Jungler, Mid, Gold, Roam | Sistem: *Single Elimination* & *Group Stage + Double Elimination* (BO1/BO3/BO5/BO7) | Skor: Match Point + Net Game Win.
* **Catur — Juda:** Solo 1v1 | Atribut opsional: Rating/ELO, Bidak Putih-Hitam | Sistem: *Swiss System*, *Round Robin*, *Knockout* | Skor: `1` / `0.5` / `0`, tie-breaker *Buchholz* / *Direct Encounter*.
* **eFootball — Juda:** Solo 1v1 (opsional 2v2) | Sistem: *Group Stage + Knockout* & *League* | Skor: `3 - 1 - 0`, tie-breaker Selisih Gol (GD), Gol Memasukkan (GF), *Extra Time* & Penalti di fase gugur.
* **Free Fire (FF) — Viter:** 4 inti + 1–2 cadangan | Role: Rusher, Support, Sniper, Flanker/IGL | Sistem: *Kualifikasi Pot (12 Tim/Lobby) -> Grand Final* (+ opsional *Point/Champion Rush*) | Skor: Placement Point (1–12) + 1 Poin/Kill, tie-breaker jumlah *Booyah*.
* **PUBG Mobile — Fahri:** 4 inti + 1–2 cadangan | Role: IGL, Fragger/Rusher, Support, Scout/Sniper | Sistem: *Group Stage Rotasi Grup (16 Tim/Lobby) -> Grand Final* | Skor: Standar S.U.P.E.R (WWCD = 10, dst.) + 1 Poin/Eliminasi, tie-breaker jumlah WWCD.
* **Magic Chess: Go Go (MCGG) — Randi:** Solo (8 pemain/lobby) | Sistem: *Multi-Lobby Cutoff* (Top 4 lolos), *Point Accumulation*, opsional *Checkmate* | Skor: Poin berdasarkan posisi finis 1–8 per match, tie-breaker jumlah finis #1.

### Format Standar Pengumpulan Riset
~~~text
NAMA GAME: [Nama Game]
PIC: [Nama Anggota]

1. PESERTA & ROLE
- Tipe: [Tim / Solo] (... inti, maks ... cadangan)
- Role: [...]

2. SISTEM TURNAMEN A: [Nama Sistem]
- Fase 1 ([Nama Fase]):
  * Struktur Match: [Jumlah peserta per match & format BO/ronde]
  * Pengaturan Skor: [Rumus poin & tabel placement/kill jika ada]
  * Tie-Breaker: [Urutan 1 -> 2 -> 3]
  * Bentuk Bracket/Tampilan: [Bagan Pohon / Tabel Grup / Lobby / Pairing Swiss]
  * Sistem Eliminasi & Syarat Lolos: [...]
- Fase 2 ([Nama Fase, jika multi-stage]):
  * ...
~~~

---

## 7. Pembagian Tugas Tim & Roadmap Eksekusi

| Anggota | Fokus Utama | Output Tahap 1 (Riset & Desain) | Output Tahap 2 (Implementasi Java Swing + PostgreSQL) |
| :--- | :--- | :--- | :--- |
| **Daffa** | **Admin System Builder, UI/UX Bracket, Arsitektur DB & Color Palette** | Rancangan skema PostgreSQL, kontrak OOP (`model` & `service`), serta standarisasi 4 warna resmi di `Tema.java`. | • `DatabaseConnection`, skema SQL & DAO inti.<br>• `Tema.java` (palet `#000000`, `#700000`, `#C00000`, `#FF0000`), `GameHubPanel`, `SystemExplorerPanel`.<br>• `WizardSistemBaru` (Admin buat sistem pertandingan baru) & `KanvasBaganPohon` (`Graphics2D` interaktif). |
| **Viter** | **Game Free Fire + Portal User (Lomba Diikuti)** | Dokumen riset 6 poin Free Fire + rancangan alur layar User (*Jadwal & Bracket, Klasemen, Status Tim*). | • Seed data & konfigurasi aturan Free Fire di PostgreSQL.<br>• **Portal User (`arenaforge.user`):** `TurnamenSayaPanel`, `BannerStatusTim`, tampilan detail lomba yang terhubung langsung ke PostgreSQL, serta mode *read-only + highlight `TIM ANDA`* pada bracket & klasemen. |
| **Juda** | **Game MLBB, Catur, eFootball** | Dokumen riset 6 poin untuk MLBB, Catur, dan eFootball. | • Implementasi `SkorBO` (MLBB), `SkorSwissCatur` + generator pairing Swiss (Catur), dan `SkorGol` (eFootball).<br>• Panel input skor Head-to-Head (termasuk opsi Remis & Extra Time/Penalti) + seed data ketiga game di PostgreSQL. |
| **Fahri** | **Game PUBG Mobile** | Dokumen riset 6 poin PUBG Mobile (16 tim/lobby, rotasi grup, sistem S.U.P.E.R). | • Membangun pondasi bersama Randi untuk `SkorBattleRoyale`, `PanelLobbyPot`, dan dialog input hasil lobby (peringkat + kill) yang juga dipakai ulang untuk Free Fire.<br>• Seed data & konfigurasi rotasi grup PUBG Mobile. |
| **Randi** | **Game Magic Chess: Go Go (MCGG)** | Dokumen riset 6 poin MCGG (8 pemain solo/lobby, poin 1–8, aturan cutoff/checkmate). | • Implementasi `SkorSoloLobby` (peringkat 1–8) & logika pembagian ulang lobby per ronde (cutoff Top 4 / akumulasi poin).<br>• Dialog input peringkat 1–8 solo lobby + seed data MCGG di PostgreSQL. |

### Urutan Eksekusi Tim (Agar Minim Konflik Git)
1. **Fase 1 — Riset & Pondasi (Hari 1–3):** Juda, Viter, Fahri, dan Randi menyelesaikan dokumen riset 6 poin. Daffa menyiapkan `schema.sql` PostgreSQL, `Tema.java`, serta *interface* inti (`AturanSkor`, `StageEngine`, DAO dasar) lalu *push* ke branch utama.
2. **Fase 2 — Pengembangan Paralel (Hari 4–8):**
   * Daffa membangun `GameHubPanel`, `SystemExplorerPanel`, `KanvasBaganPohon`, dan `WizardSistemBaru`.
   * Juda membangun 3 kelas skor Head-to-Head + pairing Swiss.
   * Fahri & Randi membangun `PanelLobbyPot` + strategi skor Battle Royale & Solo Lobby.
   * Viter membangun `TurnamenSayaPanel`, `BannerStatusTim`, dan integrasi *read-only highlight* untuk Portal User.
3. **Fase 3 — Integrasi & Uji End-to-End (Hari 9–10):** Pengujian skenario penuh: Admin membuat sistem baru di PostgreSQL -> tampil otomatis di *System Explorer* -> Panitia membuka turnamen -> User mendaftar -> Panitia klik bracket/lobby untuk input skor -> Portal User menampilkan pembaruan jadwal, klasemen, dan status tim secara *real-time*.