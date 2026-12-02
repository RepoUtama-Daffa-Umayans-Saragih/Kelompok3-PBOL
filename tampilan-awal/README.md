# ArenaForge: Game Tournament Manager (100% Native Java Swing + MariaDB)

Aplikasi desktop manajemen turnamen e-sports berbasis **100% Java & native Java Swing (`javax.swing`, `java.awt`, `Graphics2D`)** dengan penyimpanan **Single Source of Truth di MariaDB (`mariadb-java-client` JDBC)**.

## Fitur Utama

- **6 Cabang Game Wajib & Role Resmi:** Mobile Legends (`MLBB`), Free Fire (`FF`), PUBG Mobile (`PUBGM`), Magic Chess: Go Go (`MCGG`), Catur, dan eFootball.
- **Alur UX Game-First:** `Game Hub (Grid 3x2)` → `System Explorer (Split-View 32%:68% + Stage Pipeline + Live Preview)` → `Ruang Turnamen Terpadu`.
- **4 Engine Fase Polimorfik (`StageEngine`):** `KNOCKOUT` (Single & Double Elimination interaktif drag-to-pan), `GROUP_ROBIN`, `SWISS` (anti-ulang lawan + Buchholz), dan `LOBBY_POINTS` (8/12/16 peserta serentak).
- **5 Strategi Skor (`AturanSkor`):** `SkorBO`, `SkorGol` (+ Extra Time & Adu Penalti), `SkorSwissCatur` (`1`/`0.5`/`0`), `SkorBattleRoyale` (Placement + Kill), dan `SkorSoloLobby`.
- **Wizard Admin 4 Langkah:** Membuat sistem pertandingan kustom secara dinamis dan menyimpannya ke MariaDB.
- **Portal User Terintegrasi:** Menu *Turnamen Saya*, *Banner Status Tim*, dan *auto-highlight* `#FF0000` pada bracket/klasemen/lobby.

## Setup Database MariaDB (Laragon / XAMPP)

1. Nyalakan layanan **MySQL / MariaDB** (port default `3306`, user `root`, password kosong).
2. Buka DBeaver, HeidiSQL, atau phpMyAdmin, lalu impor berurutan dari folder `database/`:
   - `database/schema.sql` (otomatis membuat database `arenaforge` dan 12 tabel InnoDB `utf8mb4`).
   - `database/seed.sql` (mengisi 6 game, 12 sistem bawaan, tim, roster, dan 4 turnamen aktif).
3. Sesuaikan konfigurasi bila diperlukan di `tampilan-awal/src/arenaforge/db.properties` atau langsung melalui tombol **Pengaturan DB** di jendela Login.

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
