# ArenaForge: Game Tournament Manager (100% Native Java Swing + MariaDB)

Aplikasi desktop manajemen turnamen e-sports berbasis **100% Java & native Java Swing (`javax.swing`, `java.awt`, `Graphics2D`)** dengan penyimpanan **Single Source of Truth di MariaDB (`mariadb-java-client` JDBC)**.

## Fitur Utama

- **6 Cabang Game Wajib & Role Resmi:** Mobile Legends (`MLBB`), Free Fire (`FF`), PUBG Mobile (`PUBGM`), Magic Chess: Go Go (`MCGG`), Catur, dan eFootball.
- **Alur UX Game-First:** `Game Hub (Grid 3x2)` → `System Explorer (Split-View 32%:68% + Stage Pipeline + Live Preview)` → `Ruang Turnamen Terpadu`.
- **4 Engine Fase Polimorfik (`StageEngine`):** `KNOCKOUT` (Single & Double Elimination interaktif drag-to-pan), `GROUP_ROBIN`, `SWISS` (anti-ulang lawan + Buchholz), dan `LOBBY_POINTS` (8/12/16 peserta serentak).
- **5 Strategi Skor (`AturanSkor`):** `SkorBO`, `SkorGol` (+ Extra Time & Adu Penalti), `SkorSwissCatur` (`1`/`0.5`/`0`), `SkorBattleRoyale` (Placement + Kill), dan `SkorSoloLobby`.
- **Wizard Admin 4 Langkah:** Membuat sistem pertandingan kustom secara dinamis dan menyimpannya ke MariaDB.
- **Portal User Terintegrasi:** Menu *Turnamen Saya*, *Banner Status Tim*, dan *auto-highlight* `#FF0000` pada bracket/klasemen/lobby.

## Alur Sync Database Tim setelah Git Pull

Setiap kali menarik update terbaru dari Git, jalankan 3 langkah ini:

```powershell
git pull
.\sync-db.bat
cd tampilan-awal; .\mvnw.cmd exec:java
```

*(Untuk macOS/Linux/Git Bash, ganti baris kedua menjadi `./sync-db.sh`)*

Jika lupa menjalankan skrip, aplikasi juga otomatis mendeteksi pembaruan skema/data SQL saat **jendela Login** dibuka dan menawarkan tombol **Sinkronkan DB Sekarang**.

### Sebelum `git push` (jika Anda mengubah data lewat GUI)

```powershell
.\export-db.bat
git add database/team_snapshot.sql
git commit -m "Update snapshot database tim" && git push
```

## Setup Database MariaDB (Laragon / XAMPP)

1. Nyalakan layanan **MySQL / MariaDB** (port default `3306`, user `root`, password kosong).
2. Dari root folder `Kelompok3-PBOL`, jalankan `.\sync-db.bat` (Windows) atau `./sync-db.sh` (macOS/Linux/Git Bash) untuk membuat database `arenaforge`, tabel, dan data awal secara otomatis melalui JDBC murni (tanpa perlu `mysql.exe` / HeidiSQL).
   - `.\sync-db.bat` — sinkronkan `database/schema.sql` + `database/team_snapshot.sql` (atau `database/seed.sql` bila belum ada snapshot)
   - `.\sync-db.bat --seed` — reset ulang ke data awal `database/seed.sql` saja
   - `.\sync-db.bat --sim` — isi `seed.sql` lalu jalankan simulasi lengkap (`user1`..`user72`, tim, turnamen)
   - `.\sync-db.bat --status` — cek apakah DB lokal sudah sinkron dengan versi Git
3. Jika port/user/password MariaDB di laptop Anda berbeda, ubah melalui tombol **Pengaturan DB** di jendela Login atau buat `db.local.properties` di root repo (sudah ada di `.gitignore` agar tidak bentrok saat `git pull`).

## Menjalankan Aplikasi

- **Maven Wrapper (dari folder `tampilan-awal`):**
  ```powershell
  .\mvnw.cmd clean compile exec:java
  ```
- **IntelliJ IDEA:** Buka folder **`tampilan-awal`** sebagai proyek Maven (bukan hanya folder root) agar dependency `org.mariadb.jdbc:mariadb-java-client` terbaca di classpath, lalu jalankan `arenaforge.Main`.

Akun demo bawaan:
- **Panitia (Admin):** `admin` / `admin`
- **Player (User):** `player` / `player`
- **Penonton:** masuk langsung tanpa akun
