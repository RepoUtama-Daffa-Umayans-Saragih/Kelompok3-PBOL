-- ============================================================================
-- ArenaForge — MariaDB Schema (Single Source of Truth — Full 41-System Spec)
-- Kompatibel dengan MariaDB 10.4+ (Laragon / XAMPP / DBeaver / HeidiSQL / phpMyAdmin)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS arenaforge
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE arenaforge;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS hasil_peserta_match;
DROP TABLE IF EXISTS pertandingan;
DROP TABLE IF EXISTS peserta_turnamen;
DROP TABLE IF EXISTS turnamen;
DROP TABLE IF EXISTS team_members;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS aturan_poin_peringkat;
DROP TABLE IF EXISTS fase_sistem;
DROP TABLE IF EXISTS sistem_turnamen;
DROP TABLE IF EXISTS game_roles;
DROP TABLE IF EXISTS games;
DROP TABLE IF EXISTS users;

-- 1. Pengguna
CREATE TABLE users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(60) NOT NULL UNIQUE,
    password_hash   VARCHAR(128) NOT NULL,
    nama_lengkap    VARCHAR(120) NOT NULL,
    role_akun       VARCHAR(20) NOT NULL CHECK (role_akun IN ('PANITIA', 'USER', 'PENONTON')),
    elo_rating      INT NOT NULL DEFAULT 1200,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Master Game
CREATE TABLE games (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    kode_game       VARCHAR(12) NOT NULL UNIQUE,
    nama_game       VARCHAR(100) NOT NULL UNIQUE,
    tipe_peserta    VARCHAR(10) NOT NULL CHECK (tipe_peserta IN ('TIM', 'SOLO')),
    jml_inti        INT NOT NULL CHECK (jml_inti >= 1),
    maks_cadangan   INT NOT NULL DEFAULT 0 CHECK (maks_cadangan >= 0),
    badge_mode      VARCHAR(40) NOT NULL,
    deskripsi       TEXT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Role per Game
CREATE TABLE game_roles (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    game_id         INT NOT NULL,
    nama_role       VARCHAR(60) NOT NULL,
    UNIQUE KEY uq_game_role (game_id, nama_role),
    CONSTRAINT fk_game_roles_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Blueprint Sistem Turnamen (Bawaan & Buatan Admin — Mendukung Mode Alternatif Override)
CREATE TABLE sistem_turnamen (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    game_id                 INT NOT NULL,
    nama_sistem             VARCHAR(140) NOT NULL,
    deskripsi               TEXT NULL,
    dibuat_oleh             INT NULL,
    is_bawaan               TINYINT(1) NOT NULL DEFAULT 0,
    kategori_sistem         VARCHAR(30) NOT NULL DEFAULT 'PRO_RESMI'
                            CHECK (kategori_sistem IN ('PRO_RESMI', 'KUALIFIKASI', 'MODE_ALTERNATIF', 'KOMUNITAS')),
    mode_peserta_override   VARCHAR(10) NULL CHECK (mode_peserta_override IN ('TIM', 'SOLO')),
    jml_inti_override       INT NULL CHECK (jml_inti_override IS NULL OR jml_inti_override >= 1),
    maks_cadangan_override  INT NULL CHECK (maks_cadangan_override IS NULL OR maks_cadangan_override >= 0),
    label_mode_override     VARCHAR(60) NULL,
    aturan_khusus_ringkas   VARCHAR(240) NULL,
    created_at              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sistem_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    CONSTRAINT fk_sistem_user FOREIGN KEY (dibuat_oleh) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tahapan/Fase Sistem Turnamen (8 Engine Fase, 7 Strategi Skor, 7 Aturan Eliminasi)
CREATE TABLE fase_sistem (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    sistem_id               INT NOT NULL,
    urutan_fase             INT NOT NULL,
    nama_fase               VARCHAR(120) NOT NULL,
    tipe_fase               VARCHAR(30) NOT NULL
                            CHECK (tipe_fase IN ('KNOCKOUT', 'GROUP_ROBIN', 'SWISS', 'LOBBY_POINTS', 'GSL_GROUP', 'GAUNTLET', 'ARENA_TIMED', 'TEAM_MATCH_SERIES')),
    tipe_skor               VARCHAR(30) NOT NULL
                            CHECK (tipe_skor IN ('SKOR_BO', 'SKOR_GOL', 'SKOR_SWISS_CATUR', 'SKOR_BATTLE_ROYALE', 'SKOR_SOLO_LOBBY', 'SKOR_ARENA_STREAK', 'SKOR_TEAM_BOARD')),
    peserta_per_match       INT NOT NULL DEFAULT 2,
    kapasitas_fase          INT NOT NULL DEFAULT 8,
    jumlah_grup_atau_pot    INT NOT NULL DEFAULT 1,
    format_bo_atau_ronde    VARCHAR(40) NOT NULL DEFAULT 'BO3',
    jml_ronde               INT NOT NULL DEFAULT 1,
    jml_lolos               INT NOT NULL DEFAULT 1,
    aturan_eliminasi        VARCHAR(30) NOT NULL
                            CHECK (aturan_eliminasi IN ('GUGUR_1X', 'GUGUR_2X', 'GUGUR_2X_RESET', 'HYBRID_PLAYOFF', 'CUTOFF_KLASEMEN', 'TANPA_GUGUR_SWISS', 'SWISS_3W_3L')),
    aturan_tiebreaker       VARCHAR(200) NOT NULL,
    jumlah_leg              INT NOT NULL DEFAULT 1 CHECK (jumlah_leg >= 1),
    format_grand_final      VARCHAR(30) NULL,
    poin_menang_grup        DECIMAL(5, 2) NOT NULL DEFAULT 3.00,
    target_menang_lolos     INT NOT NULL DEFAULT 0,
    batas_kalah_gugur       INT NOT NULL DEFAULT 0,
    mode_kunci_juara        VARCHAR(30) NOT NULL DEFAULT 'TIDAK_ADA'
                            CHECK (mode_kunci_juara IN ('TIDAK_ADA', 'CHAMPION_RUSH', 'SMASH_RULE', 'CHECKMATE', 'POINT_RUSH_HEADSTART')),
    ambang_kunci_juara      DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    maks_match_kunci        INT NOT NULL DEFAULT 0,
    mode_reseed             VARCHAR(20) NOT NULL DEFAULT 'TETAP'
                            CHECK (mode_reseed IN ('TETAP', 'SNAKE_RESEED', 'ROTASI_GRUP')),
    durasi_menit            INT NOT NULL DEFAULT 0,
    aturan_tambahan         VARCHAR(180) NULL,
    UNIQUE KEY uq_sistem_urutan (sistem_id, urutan_fase),
    CONSTRAINT fk_fase_sistem FOREIGN KEY (sistem_id) REFERENCES sistem_turnamen(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Tabel Poin Placement & Kill (untuk Battle Royale 12/16/24/48/60 Slot & Solo/Duo Lobby)
CREATE TABLE aturan_poin_peringkat (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    fase_sistem_id  INT NOT NULL,
    peringkat       INT NOT NULL CHECK (peringkat >= 1),
    poin_placement  DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    poin_per_kill   DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    UNIQUE KEY uq_fase_peringkat (fase_sistem_id, peringkat),
    CONSTRAINT fk_poin_fase FOREIGN KEY (fase_sistem_id) REFERENCES fase_sistem(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Tim
CREATE TABLE teams (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    game_id         INT NOT NULL,
    nama_tim        VARCHAR(100) NOT NULL,
    tag_tim         VARCHAR(12) NOT NULL,
    kapten_user_id  INT NULL,
    UNIQUE KEY uq_game_nama_tim (game_id, nama_tim),
    CONSTRAINT fk_teams_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    CONSTRAINT fk_teams_kapten FOREIGN KEY (kapten_user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Anggota Roster Tim
CREATE TABLE team_members (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    team_id         INT NOT NULL,
    user_id         INT NULL,
    nickname_ingame VARCHAR(80) NOT NULL,
    game_role_id    INT NULL,
    is_cadangan     TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_tm_team FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    CONSTRAINT fk_tm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_tm_role FOREIGN KEY (game_role_id) REFERENCES game_roles(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Eksekusi Turnamen
CREATE TABLE turnamen (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    kode_turnamen   VARCHAR(20) NOT NULL UNIQUE,
    game_id         INT NOT NULL,
    sistem_id       INT NOT NULL,
    nama_turnamen   VARCHAR(140) NOT NULL,
    tanggal_mulai   DATE NOT NULL,
    kuota_peserta   INT NOT NULL DEFAULT 8,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDAFTARAN' CHECK (status IN ('PENDAFTARAN', 'BERLANGSUNG', 'SELESAI')),
    fase_aktif_id   INT NULL,
    created_by      INT NULL,
    CONSTRAINT fk_turnamen_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE RESTRICT,
    CONSTRAINT fk_turnamen_sistem FOREIGN KEY (sistem_id) REFERENCES sistem_turnamen(id) ON DELETE RESTRICT,
    CONSTRAINT fk_turnamen_fase FOREIGN KEY (fase_aktif_id) REFERENCES fase_sistem(id) ON DELETE SET NULL,
    CONSTRAINT fk_turnamen_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Peserta Turnamen (Mendukung TIM, SOLO, UID/Server ID, dan Poin Headstart)
CREATE TABLE peserta_turnamen (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    turnamen_id     INT NOT NULL,
    team_id         INT NULL,
    user_id         INT NULL,
    nama_tampilan   VARCHAR(100) NOT NULL,
    grup_awal       VARCHAR(40) NULL,
    seed_nomor      INT NOT NULL DEFAULT 0,
    status_peserta  VARCHAR(20) NOT NULL DEFAULT 'TERDAFTAR'
                    CHECK (status_peserta IN ('TERDAFTAR', 'AKTIF', 'UPPER', 'LOWER', 'LOLOS', 'GUGUR', 'JUARA')),
    posisi_akhir    INT NULL,
    ingame_uid      VARCHAR(60) NULL,
    server_id       VARCHAR(30) NULL,
    poin_headstart  DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_peserta_turnamen FOREIGN KEY (turnamen_id) REFERENCES turnamen(id) ON DELETE CASCADE,
    CONSTRAINT fk_peserta_team FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE SET NULL,
    CONSTRAINT fk_peserta_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Pertandingan
CREATE TABLE pertandingan (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    turnamen_id             INT NOT NULL,
    fase_sistem_id          INT NOT NULL,
    kode_match              VARCHAR(40) NOT NULL,
    kode_grup_atau_lobby    VARCHAR(50) NULL,
    ronde_ke                INT NOT NULL DEFAULT 1,
    slot_urutan             INT NOT NULL DEFAULT 1,
    jadwal_waktu            TIMESTAMP NULL DEFAULT NULL,
    status_match            VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU' CHECK (status_match IN ('MENUNGGU', 'SIAP', 'BERLANGSUNG', 'SELESAI')),
    catatan_hasil           VARCHAR(140) NULL,
    next_win_match_id       INT NULL,
    next_win_slot           INT NOT NULL DEFAULT 1,
    next_lose_match_id      INT NULL,
    next_lose_slot          INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_match_turnamen FOREIGN KEY (turnamen_id) REFERENCES turnamen(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_fase FOREIGN KEY (fase_sistem_id) REFERENCES fase_sistem(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_next_win FOREIGN KEY (next_win_match_id) REFERENCES pertandingan(id) ON DELETE SET NULL,
    CONSTRAINT fk_match_next_lose FOREIGN KEY (next_lose_match_id) REFERENCES pertandingan(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. Hasil Peserta per Match (Mendukung 2 hingga 64 peserta, Leg-2 Agregat, Berserk, Penalti)
CREATE TABLE hasil_peserta_match (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    pertandingan_id     INT NOT NULL,
    peserta_id          INT NULL,
    slot_ke             INT NOT NULL DEFAULT 1,
    placeholder_teks    VARCHAR(80) NULL,
    skor_utama          DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    skor_leg2           DECIMAL(6, 2) NULL,
    poin_diperoleh      DECIMAL(8, 2) NOT NULL DEFAULT 0.00,
    peringkat_lobby     INT NULL,
    jumlah_kill         INT NOT NULL DEFAULT 0,
    gol_masuk           INT NOT NULL DEFAULT 0,
    gol_kebobolan       INT NOT NULL DEFAULT 0,
    skor_penalti        INT NULL,
    is_berserk          TINYINT(1) NOT NULL DEFAULT 0,
    catatan_slot        VARCHAR(80) NULL,
    status_hasil        VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU' CHECK (status_hasil IN ('MENUNGGU', 'MENANG', 'SERI', 'KALAH')),
    CONSTRAINT fk_hasil_match FOREIGN KEY (pertandingan_id) REFERENCES pertandingan(id) ON DELETE CASCADE,
    CONSTRAINT fk_hasil_peserta FOREIGN KEY (peserta_id) REFERENCES peserta_turnamen(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indexes untuk performa query
CREATE INDEX idx_game_roles_game ON game_roles(game_id);
CREATE INDEX idx_sistem_game ON sistem_turnamen(game_id);
CREATE INDEX idx_fase_sistem ON fase_sistem(sistem_id);
CREATE INDEX idx_aturan_poin_fase ON aturan_poin_peringkat(fase_sistem_id);
CREATE INDEX idx_teams_game ON teams(game_id);
CREATE INDEX idx_team_members_team ON team_members(team_id);
CREATE INDEX idx_turnamen_game ON turnamen(game_id);
CREATE INDEX idx_turnamen_sistem ON turnamen(sistem_id);
CREATE INDEX idx_peserta_turnamen ON peserta_turnamen(turnamen_id);
CREATE INDEX idx_peserta_user ON peserta_turnamen(user_id);
CREATE INDEX idx_pertandingan_turnamen_fase ON pertandingan(turnamen_id, fase_sistem_id);
CREATE INDEX idx_hasil_pertandingan ON hasil_peserta_match(pertandingan_id);
CREATE INDEX idx_hasil_peserta ON hasil_peserta_match(peserta_id);

SET FOREIGN_KEY_CHECKS = 1;
