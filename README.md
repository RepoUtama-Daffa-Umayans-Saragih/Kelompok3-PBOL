# ArenaForge — Manajemen Turnamen Multi-Game (Native Java Swing + MariaDB)

Aplikasi desktop manajemen turnamen esports dan kompetisi multi-disiplin berbasis **100% Java & native Java Swing** dengan backend **MariaDB (`mariadb-java-client` JDBC)**.

---

## Alur Sync Database Tim setelah Git Pull

Pastikan layanan **MySQL / MariaDB** (Laragon / XAMPP) sudah menyala, lalu jalankan 3 langkah berikut dari root folder `Kelompok3-PBOL`:

```powershell
git pull
.\sync-db.bat
cd tampilan-awal; .\mvnw.cmd exec:java
```

- **Windows Explorer:** cukup klik 2x file `sync-db.bat` di root folder `Kelompok3-PBOL`.
- **macOS / Linux / Git Bash:** jalankan `./sync-db.sh` di baris kedua.
- **Auto-Detect GUI:** bila lupa menjalankan skrip, jendela Login otomatis mendeteksi perubahan skrip SQL Git lewat checksum SHA-256 (`arenaforge_sync_meta`) dan memunculkan tombol **Sinkronkan DB Sekarang**.

---

## Alur Ekspor Data GUI sebelum Git Push

Jika Anda menambah/mengubah turnamen, sistem, atau tim melalui aplikasi GUI dan ingin membagikannya ke anggota tim lain:

```powershell
.\export-db.bat
git add database/team_snapshot.sql
git commit -m "Update snapshot database tim" && git push
```

Anda juga dapat mengekspor atau menyinkronkan database langsung dari tombol **Pengaturan DB -> Ekspor Snapshot Tim / Sinkronkan DB Terbaru** di GUI.

---

## Opsi CLI `sync-db.bat` / `sync-db.sh`

| Perintah | Fungsi |
| :--- | :--- |
| `.\sync-db.bat` | Sinkronkan `schema.sql` + `team_snapshot.sql` (atau `seed.sql` jika snapshot belum ada) |
| `.\sync-db.bat --status` | Cek status kesesuaian DB lokal vs file SQL terbaru di Git |
| `.\sync-db.bat --seed` | Reset & isi ulang DB dari `database/schema.sql` + `database/seed.sql` saja |
| `.\sync-db.bat --sim` | Sinkronkan `schema.sql` + `seed.sql` lalu jalankan `DeepSimulationRunner` (`user1`..`user72`) |
| `.\sync-db.bat --export` | Ekspor isi seluruh tabel DB lokal ke `database/team_snapshot.sql` |

---

## Konfigurasi Koneksi Lokal (`db.local.properties`)

Jika port, username, atau password MariaDB di laptop Anda berbeda dengan default (`localhost:3306`, DB `arenaforge`, user `root`, password kosong):

- Ubah langsung melalui tombol **Pengaturan DB** di jendela Login/Topbar; pengaturan otomatis tersimpan ke `db.local.properties` (sudah di-ignore oleh `.gitignore` sehingga aman saat `git pull` / `git push`).
- Panduan lengkap aplikasi dan struktur modul tersedia di [`tampilan-awal/README.md`](tampilan-awal/README.md).
