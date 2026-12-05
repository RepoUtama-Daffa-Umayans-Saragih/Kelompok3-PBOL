-- ============================================================================
-- ArenaForge — MariaDB Seed Data (6 Game Wajib, 36 Sistem Bawaan, Tim, Turnamen Aktif)
-- Aman dijalankan berulang kali di DBeaver, HeidiSQL, maupun phpMyAdmin.
-- Password akun demo:
--   admin  -> admin  (SHA-256: 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918)
--   player -> player (SHA-256: cdb59355f3ba293977fc0945fb85f11822d412c45c7520c7121bd2234f6c1f48)
--   lainnya-> 123456 (SHA-256: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92)
-- ============================================================================

USE arenaforge;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE hasil_peserta_match;
TRUNCATE TABLE pertandingan;
TRUNCATE TABLE peserta_turnamen;
TRUNCATE TABLE turnamen;
TRUNCATE TABLE team_members;
TRUNCATE TABLE teams;
TRUNCATE TABLE aturan_poin_peringkat;
TRUNCATE TABLE fase_sistem;
TRUNCATE TABLE sistem_turnamen;
TRUNCATE TABLE game_roles;
TRUNCATE TABLE games;
TRUNCATE TABLE users;

-- 1. USERS
INSERT INTO users (id, username, password_hash, nama_lengkap, role_akun, elo_rating) VALUES
(1,  'admin',  '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'Admin Panitia ArenaForge', 'PANITIA', 1200),
(2,  'player', 'cdb59355f3ba293977fc0945fb85f11822d412c45c7520c7121bd2234f6c1f48', 'Viter Pratama',            'USER',    1650),
(3,  'raka',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Raka Wijaya',              'USER',    1580),
(4,  'dimas',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Dimas Anggara',            'USER',    1540),
(5,  'sasa',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Sasa Putri',               'USER',    1610),
(6,  'bima',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Bima Sakti',               'USER',    1520),
(7,  'fajar',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Fajar Nugroho',            'USER',    1490),
(8,  'gilang', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Gilang Ramadhan',          'USER',    1560),
(9,  'putri',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Putri Maharani',           'USER',    1530),
(10, 'yoga',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Yoga Pratama',             'USER',    1510),
(11, 'fahri',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Fahri Alamsyah',           'USER',    1630),
(12, 'randi',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Randi Kurniawan',          'USER',    1600),
(13, 'juda',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Juda Sembiring',           'USER',    1680),
(14, 'daffa',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Daffa Mahendra',           'USER',    1620),
(15, 'citra',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Citra Lestari',            'USER',    1470),
(16, 'dewa',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Dewa Kusuma',              'USER',    1595),
(17, 'hana',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Hana Pertiwi',             'USER',    1460),
(18, 'indra',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Indra Gunawan',            'USER',    1550);

-- 2. 6 GAME WAJIB
INSERT INTO games (id, kode_game, nama_game, tipe_peserta, jml_inti, maks_cadangan, badge_mode, deskripsi) VALUES
(1, 'MLBB',      'Mobile Legends',     'TIM',  5, 2, '5v5 Tim',       'MOBA 5v5 kompetitif (MPL, M-Series Swiss 3W/3L, GSL, Gauntlet, Double Elim) hingga mode alternatif 1v1 By One.'),
(2, 'FF',        'Free Fire',          'TIM',  4, 2, '4v4 Squad',     'Battle Royale 12T/Lobby FFWS (Knockout, Point Rush, Champion Rush), Clash Squad 4v4, Lone Wolf 1v1/2v2, & BR Solo 48P.'),
(3, 'PUBGM',     'PUBG Mobile',        'TIM',  4, 2, '4v4 Squad',     'Battle Royale S.U.P.E.R 16T/Lobby (Rotasi Grup, Smash Rule, PMGC Survival/Last Chance), TDM 4v4 Warehouse, & SEA Games Solo.'),
(4, 'MCGG',      'Magic Chess: Go Go', 'SOLO', 1, 0, '8P Solo Lobby', 'Auto-battler 8P/Lobby (Multi-Lobby, Snake Reseed, Checkmate 18 Poin, GO1 Multi-Tier) plus mode beregu 2v2 Duos / 4v4 Squad.'),
(5, 'CATUR',     'Catur',              'SOLO', 1, 0, '1v1 Solo',      'Catur kompetitif FIDE Swiss (Buchholz Cut-1), Berger Round Robin, Armageddon, Double Elim Bracket Reset, Timed Arena, & Olympiad 4 Papan.'),
(6, 'EFOOTBALL', 'eFootball',          'SOLO', 1, 0, '1v1 Solo',      'Simulasi sepak bola FIFAe World Cup (DRR + 2-Leg Agregat + Golden Goal), Liga 1/2 Leg, Swiss League, 2v2 Co-op, & Clan War KOTH.');

-- 3. GAME ROLES
INSERT INTO game_roles (id, game_id, nama_role) VALUES
(1,  1, 'EXP'), (2, 1, 'Jungle'), (3, 1, 'Mid'), (4, 1, 'Gold'), (5, 1, 'Roam'),
(6,  2, 'Rusher'), (7, 2, 'Support'), (8, 2, 'Sniper'), (9, 2, 'Flanker/IGL'),
(10, 3, 'IGL'), (11, 3, 'Fragger'), (12, 3, 'Support'), (13, 3, 'Scout/Sniper'),
(14, 4, 'Strategist (Solo)'),
(15, 5, 'Pemain Catur (Solo)'),
(16, 6, 'Pemain eFootball (Solo)');

-- 4. 36 SISTEM TURNAMEN BAWAAN (LENGKAP MENCAPAI SELURUH 5 LENSA RISET)
INSERT INTO sistem_turnamen (id, game_id, nama_sistem, deskripsi, dibuat_oleh, is_bawaan, kategori_sistem, mode_peserta_override, jml_inti_override, maks_cadangan_override, label_mode_override, aturan_khusus_ringkas) VALUES
-- MLBB (7 Preset)
(1,  1, 'Group Stage + Double Elimination (MSC/Pro)',   'Fase Grup BO3 (2 Grup) dilanjutkan Double Elimination Playoff BO5 dengan Grand Final BO7.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'GF BO7; Cross-drop Lower Bracket tanpa Bracket Reset'),
(2,  1, 'Single Elimination Playoff (Kampus)',          'Bagan gugur langsung 1x kalah gugur (BO3 hingga Semifinal, BO5 di Grand Final).', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Gugur 1x langsung; seeding 1v8 standar'),
(3,  1, 'MPL Franchise League + Hybrid 6-Tim Playoff',  'Regular Season Double Round Robin (BO3, 1 Match Point + NGW) ke Playoff Hybrid 6 Tim (Play-In 1x -> DE BO5/BO7).', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, '1 Match Point/menang seri; Seed 1-2 Bye ke UB-SF'),
(4,  1, 'M6 Swiss Stage (3W/3L) + Double Elim Playoff', 'Swiss 16 Tim (3 Menang Lolos, 3 Kalah Gugur; BO1 normal & BO3 match penentuan) ke 8 Tim Double Elimination.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, '3-Win Lolos / 3-Loss Gugur; Buchholz Seeding'),
(5,  1, 'GSL Group Stage (4T/Grup) + Knockout (ESL)',   'Format GSL 4 tim per grup (5 match DE: M1, M2, Winners, Elim, Decider -> Top 2) + Fearless Draft Playoff.', 1, 1, 'KUALIFIKASI', NULL, NULL, NULL, NULL, 'GSL Anti-Tie; Fearless Draft (Global Ban Hero Terpakai)'),
(6,  1, 'Gauntlet / Stepladder Playoff (King of Hill)', 'Peringkat bawah berjuang naik anak tangga satu per satu hingga menantang Seed #1 di Grand Final.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Stepladder BO5 -> Grand Final BO7'),
(7,  1, 'Mode Alternatif: 1v1 "By One" Mid Lane',        'Duel solo 1v1 jalur Mid Lane (First Blood / First Turret / FT2) format Single Elimination.', 1, 1, 'MODE_ALTERNATIF', 'SOLO', 1, 0, '1v1 By One Solo', 'Jalur Mid saja; First Blood atau First Turret menang'),

-- Free Fire (6 Preset)
(8,  2, 'Kualifikasi Pot 12 Tim -> Grand Final (FFWS)', 'Kualifikasi 2 Pot (12 tim/lobby) mengambil Top 6 tiap Pot ke Grand Final 12 tim (12..0 + 1/kill).', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Tiebreak FFWS: Total -> Booyah -> Kill -> Last Match'),
(9,  2, 'Direct Final Lobby 12 Tim (6 Match)',          'Satu fase akumulasi poin 12 tim dalam 6 match standar FFWS (Placement 1-12 + 1 poin/kill).', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Placement 12,9,8,7,6,5,4,3,2,1,0,0 + 1/kill'),
(10, 2, 'FFWS Circuit: Knockout -> Point Rush -> Champion Rush', 'Sirkuit pro 3 fase: Knockout 18T (Top 12) -> Point Rush (+10..+1 Headstart) -> Grand Final Champion Rush 80 Poin + Booyah.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Ambang Champion Rush 80 pts + Booyah instan (maks. 10 match)'),
(11, 2, 'Mode Alternatif: Clash Squad 4v4 Tactical',    'Pertarungan taktis 4v4 ekonomi senjata (First to 4 ronde per map, Swiss 4R -> Double Elim BO3/BO5).', 1, 1, 'MODE_ALTERNATIF', 'TIM', 4, 1, '4v4 Clash Squad', 'First to 4 Rounds per map; seri BO3 / BO5'),
(12, 2, 'Mode Alternatif: Lone Wolf 1v1 Showdown',      'Duel 1v1 simetris di map Iron Cage berformat First to 5 ronde (Single Elimination).', 1, 1, 'MODE_ALTERNATIF', 'SOLO', 1, 0, '1v1 Lone Wolf Solo', 'Map Iron Cage; senjata mirror; First to 5 rounds'),
(13, 2, 'Mode Alternatif: Battle Royale Solo 48 Pemain','Lobby tunggal 48 pemain Solo dengan skala Placement 1-48 (Juara 20 poin) + 1 poin/kill.', 1, 1, 'MODE_ALTERNATIF', 'SOLO', 1, 0, '48P Solo BR', '48 Pemain serentak dalam 1 lobby; skala 20..0 + 1/kill'),

-- PUBG Mobile (6 Preset)
(14, 3, 'Rotasi 3 Grup (24T) -> Grand Final 16T (S.U.P.E.R)', 'Rotasi 3 Grup A/B/C (A+B, B+C, A+C = 16T/lobby) mengambil Top 16 menuju Grand Final S.U.P.E.R.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'S.U.P.E.R: 10,6,5,4,3,2,1,1,0..0 + 1/elim'),
(15, 3, 'Direct Final Lobby 16 Tim (S.U.P.E.R)',        'Satu lobby utama berisi 16 tim bertanding 5 match menggunakan poin resmi S.U.P.E.R.', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Tiebreak: WWCD -> Placement -> Elim -> Match Terakhir'),
(16, 3, 'Grand Final Smash Rule / Match Point (PMSL)',  'Lobby 16 tim dengan ambang Smash Rule (77 poin / Top 1 + 10) + wajib WWCD untuk kunci juara instan.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Match Point Eligible wajib meraih WWCD (maks. 8 match)'),
(17, 3, 'PMGC 48T: Group -> Survival -> Last Chance -> GF', 'Format dunia berjenjang 48 tim: Group 3x16 (Top 9) -> Survival 24T (Top 16) -> Last Chance 16T (Top 6) -> Grand Finals.', 1, 1, 'KUALIFIKASI', NULL, NULL, NULL, NULL, 'Jalur pengaman Survival & Last Chance menuju 16 Finalis'),
(18, 3, 'Mode Alternatif: TDM 4v4 Warehouse Arena',     '4v4 Warehouse BO3 (First to 15 eliminasi dalam 5 menit, kunci M416 — standar tiebreaker PMGC).', 1, 1, 'MODE_ALTERNATIF', 'TIM', 4, 1, '4v4 TDM Warehouse', 'Senjata M416 saja; slide OFF; First to 15 kills BO3'),
(19, 3, 'Mode Alternatif: Individual Solo SEA Games',   '60 Pemain Solo dalam 1 lobby (skala SEA Games #1=20, #2=16, #3=15...) sebanyak 8 match.', 1, 1, 'MODE_ALTERNATIF', 'SOLO', 1, 0, 'Solo BR SEA Games', 'Skala individu SEA Games #1=20..#40=1 + 1/kill'),

-- Magic Chess: Go Go (5 Preset)
(20, 4, 'Multi-Lobby Cutoff (Top 4 -> Final 8P)',       '16 pemain dibagi ke 2 lobby 8P selama 3 ronde, Top 4 tiap lobby melaju ke Final Lobby 8P.', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Wajib In-Game UID & Server ID; Poin 8..1'),
(21, 4, 'Point Accumulation Lobby 8P (5 Ronde)',        '8 pemain bertanding 5 ronde penuh; peringkat ditentukan total poin finis 1-8.', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Tiebreak: #1 finishes -> Top 4 -> Rata2 Rank -> Ronde Akhir'),
(22, 4, 'Swiss-Lobby Snake Reseed -> Checkmate 18 Poin','Pengacakan ulang lobby pola Snake tiap ronde -> Grand Final Checkmate 18 Check Points + wajib finis #1.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Snake Seeding (1,4,5,8...) & Checkmate 18 Poin + Finis #1'),
(23, 4, 'GO1 World Championship Multi-Tier (Top 5/Top 4)', 'Sirkuit dunia GO1: Group 16P (Top 5/grup -> 10 lolos + Seeded) -> Semifinal 16P (Top 4/grup) -> Grand Final 8P.', 1, 1, 'KUALIFIKASI', NULL, NULL, NULL, NULL, 'Advancement Top 5 per grup ke Semifinal -> Final Checkmate'),
(24, 4, 'Mode Alternatif: 2v2 Duos Squad Points',       '4 Tim Duo (2 pemain per tim) mengisi 1 lobby 8P; poin individu 8..1 dijumlahkan jadi skor tim.', 1, 1, 'MODE_ALTERNATIF', 'TIM', 2, 0, '2v2 Duos Squad Lobby', 'Skor tim = penjumlahan poin finis anggota 2v2 (maks 8..1)'),

-- Catur (6 Preset)
(25, 5, 'FIDE Swiss System Dutch (5 Ronde)',            'Pairing otomatis tanpa ulang lawan sebanyak 5 ronde; skor 1 / 0.5 / 0 dengan Buchholz Cut-1 & Sonneborn-Berger.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Dutch Split-Half S1/S2; Bye +1.0; Direct -> BH Cut-1 -> BH -> SB'),
(26, 5, 'Knockout 1v1 + Armageddon Tiebreak',           'Sistem gugur 1v1 BO3; bila skor seri masuk Armageddon (Putih 5m vs Hitam 4m, Remis = Hitam Menang).', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Armageddon: Draw Odds Hitam Menang saat seri 0.5-0.5'),
(27, 5, 'Round Robin Berger Table (Sonneborn-Berger)',  'Kompetisi penuh semua bertemu semua memakai rotasi Berger dengan tie-breaker Sonneborn-Berger.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Tiebreak FIDE RR: Direct Encounter -> Sonneborn-Berger -> Wins'),
(28, 5, 'Double Elimination + Bracket Reset (CCT)',     'Format Champions Chess Tour: dua nyawa penuh dengan Grand Final Reset bila Juara Lower menang Set 1.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Bracket Reset (GF-RESET) wajib bila juara Lower menang GF Set 1'),
(29, 5, 'Mode Alternatif: Online Timed Arena (90m)',    'Turnamen bebas-ronde berbasis jam Arena: skor 2-1-0, Flame Win Streak (4/2) & Berserk (+1).', 1, 1, 'MODE_ALTERNATIF', 'SOLO', 1, 0, 'Timed Arena 90m', 'Streak >=2 memberi 4 pts/menang & 2 pts/remis; Berserk +1'),
(30, 5, 'Mode Alternatif: FIDE Team Chess Olympiad (4 Papan)', 'Pertandingan beregu 4 Papan + 1 Cadangan; skor tim memakai Match Points 2-1-0 dan Board Points (0..4.0).', 1, 1, 'MODE_ALTERNATIF', 'TIM', 4, 1, 'Team 4 Papan + 1 Cad', 'Match Points (2-1-0) -> Olympiad SB -> Total Board Points'),

-- eFootball (6 Preset)
(31, 6, 'Group Stage + Knockout (1 Leg)',               'Fase Grup poin 3-1-0 (tie-breaker GD -> GF) dilanjutkan Knockout 1 Leg + Extra Time & Adu Penalti.', 1, 1, 'KOMUNITAS', NULL, NULL, NULL, NULL, 'Authentic Team; Durasi 10 menit; Extra Time + Penalti'),
(32, 6, 'Liga Penuh 1 Leg (3-1-0)',                     'Kompetisi liga satu grup penuh poin 3-1-0 berdasarkan Selisih Gol (GD) dan Gol Memasukkan (GF).', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'Rotasi Berger 1 Leg poin 3-1-0'),
(33, 6, 'FIFAe World Cup (DRR H2H-First + 2-Leg Agregat)', 'Standar FIFAe: Double Round Robin Grup (H2H-First) ke Knockout 2-Leg Agregat tanpa gol tandang + Golden Goal.', 1, 1, 'PRO_RESMI', NULL, NULL, NULL, NULL, 'H2H-First tie-breaker; 2-Leg agregat tanpa away goals + Golden Goal'),
(34, 6, 'Swiss League Stage (5 Ronde) + Knockout',      'Format Swiss 3-1-0 sebanyak 5 ronde diikuti babak gugur Top 4 / Top 8 dengan Extra Time & Penalti.', 1, 1, 'KUALIFIKASI', NULL, NULL, NULL, NULL, 'Swiss 3-1-0 + GD -> Knockout'),
(35, 6, 'Mode Alternatif: eFootball 2v2 Co-op Cup',     'Mode kooperatif 2v2 Konsol (2 inti + 1 cadangan) memakai Authentic Team dan aturan Golden Goal Knockout.', 1, 1, 'MODE_ALTERNATIF', 'TIM', 2, 1, '2v2 Co-op Skuad', 'FIFAe Console Style: 2 Inti + 1 Cadangan; Group + Knockout'),
(36, 6, 'Mode Alternatif: Clan War Crew Battle (KOTH)', 'Duel estafet antar klan 3 pemain (King of the Hill Gauntlet): pemenang bertahan melawan anggota klan berikutnya.', 1, 1, 'MODE_ALTERNATIF', 'TIM', 3, 2, 'Clan War KOTH 3v3', 'Gauntlet estafet wajib ada pemenang (Extra Time + Penalti)');

-- 5. FASE SISTEM UNTUK SELURUH 36 SISTEM
INSERT INTO fase_sistem (
    id, sistem_id, urutan_fase, nama_fase, tipe_fase, tipe_skor, peserta_per_match, kapasitas_fase,
    jumlah_grup_atau_pot, format_bo_atau_ronde, jml_ronde, jml_lolos, aturan_eliminasi, aturan_tiebreaker,
    jumlah_leg, format_grand_final, poin_menang_grup, target_menang_lolos, batas_kalah_gugur,
    mode_kunci_juara, ambang_kunci_juara, maks_match_kunci, mode_reseed, durasi_menit, aturan_tambahan
) VALUES
-- Sistem 1: MLBB Group + DE
(1,  1, 1, 'Fase Grup',                      'GROUP_ROBIN',       'SKOR_BO',            2,  8,  2, 'BO3',     1, 4,  'CUTOFF_KLASEMEN',   'Match Point -> NGW -> Direct H2H -> GW', 1, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
(2,  1, 2, 'Double Elimination Playoff',     'KNOCKOUT',          'SKOR_BO',            2,  4,  1, 'BO5',     1, 1,  'GUGUR_2X',          'Upper/Lower Bracket -> Grand Final BO7', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 2: MLBB Single Elim
(3,  2, 1, 'Playoff Single Elimination',     'KNOCKOUT',          'SKOR_BO',            2,  8,  1, 'BO3',     1, 1,  'GUGUR_1X',          'Kalah 1x Gugur -> Grand Final BO5', 1, 'BO5', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 3: MPL DRR + Hybrid 6-Tim
(4,  3, 1, 'Regular Season (DRR BO3)',       'GROUP_ROBIN',       'SKOR_BO',            2,  8,  1, 'BO3',     2, 6,  'CUTOFF_KLASEMEN',   '1 Match Point -> NGW -> H2H -> GW%', 2, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'MPL_MATCH_POINT'),
(5,  3, 2, 'Hybrid 6-Team Playoff',          'KNOCKOUT',          'SKOR_BO',            2,  6,  1, 'BO5',     1, 1,  'HYBRID_PLAYOFF',    'Play-In 1x -> Double Elim BO5 -> GF BO7', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'HYBRID_6_TIM'),
-- Sistem 4: MLBB M6 Swiss 3W/3L + DE
(6,  4, 1, 'Swiss Stage (3W Lolos / 3L Gugur)', 'SWISS',          'SKOR_BO',            2,  16, 1, 'BO1/BO3', 5, 8,  'SWISS_3W_3L',       'Rekor W-L -> Buchholz -> H2H -> NGW', 1, NULL, 1.00, 3, 3, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'SWISS_BO1_TO_BO3'),
(7,  4, 2, 'Knockout Stage 8 Tim',           'KNOCKOUT',          'SKOR_BO',            2,  8,  1, 'BO5',     1, 1,  'GUGUR_2X',          'Upper/Lower Bracket -> Grand Final BO7', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 5: MLBB GSL + Knockout
(8,  5, 1, 'GSL Group Stage (4 Tim/Grup)',   'GSL_GROUP',         'SKOR_BO',            2,  8,  2, 'BO3',     1, 4,  'CUTOFF_KLASEMEN',   'Winners (Seed 1) & Decider (Seed 2) Lolos', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'FEARLESS_DRAFT'),
(9,  5, 2, 'Playoff Knockout + Fearless',    'KNOCKOUT',          'SKOR_BO',            2,  4,  1, 'BO5',     1, 1,  'GUGUR_2X',          'Double Elimination + Fearless Draft', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'FEARLESS_DRAFT'),
-- Sistem 6: MLBB Gauntlet
(10, 6, 1, 'Gauntlet Stepladder Playoff',    'GAUNTLET',          'SKOR_BO',            2,  6,  1, 'BO5',     1, 1,  'GUGUR_1X',          'Stepladder Naik vs Seed #1 (GF BO7)', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 7: MLBB 1v1 By One
(11, 7, 1, 'By One Mid Lane 1v1',            'KNOCKOUT',          'SKOR_BO',            2,  16, 1, 'BO1',     1, 1,  'GUGUR_1X',          'First Blood / First Turret Mid Lane', 1, 'BO3', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'BY_ONE_MID'),

-- Sistem 8: FF Kualifikasi Pot -> GF
(12, 8, 1, 'Kualifikasi Pot 12 Tim',         'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 24, 2, '4 Match', 4, 12, 'CUTOFF_KLASEMEN',   'Total Poin -> Jumlah Booyah -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
(13, 8, 2, 'Grand Final Lobby 12 Tim',       'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 12, 1, '6 Match', 6, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> Jumlah Booyah -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
-- Sistem 9: FF Direct Final 12T
(14, 9, 1, 'Grand Final 12 Tim',             'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 12, 1, '6 Match', 6, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> Jumlah Booyah -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
-- Sistem 10: FFWS 3 Fase (Knockout -> Point Rush -> Champion Rush 80)
(15, 10, 1, 'Knockout Stage 18T (Rotasi)',   'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 18, 3, '6 Match', 6, 12, 'CUTOFF_KLASEMEN',   'Total Poin -> Booyah -> Kill -> Last Match', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'ROTASI_GRUP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
(16, 10, 2, 'Point Rush (Headstart 12T)',    'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 12, 1, '6 Match', 6, 12, 'CUTOFF_KLASEMEN',   'Headstart: #1 +10, #2 +7, #3 +5, #4 +3, #5 +2, #6 +1', 1, NULL, 1.00, 0, 0, 'POINT_RUSH_HEADSTART', 0, 0, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
(17, 10, 3, 'Grand Final Champion Rush 80',  'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 12, 12, 1, '8 Match CR', 8, 1, 'CUTOFF_KLASEMEN', 'Capai >= 80 Poin lalu raih Booyah #1!', 1, NULL, 1.00, 0, 0, 'CHAMPION_RUSH', 80.00, 10, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),
-- Sistem 11: FF Clash Squad 4v4
(18, 11, 1, 'Swiss Stage Clash Squad 4v4',   'SWISS',             'SKOR_BO',            2,  8,  1, 'BO3 (FT4)', 4, 4, 'CUTOFF_KLASEMEN',  'Match Point -> Selisih Ronde/Map -> Buchholz', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'CLASH_SQUAD_FT4'),
(19, 11, 2, 'Playoff Double Elim CS 4v4',    'KNOCKOUT',          'SKOR_BO',            2,  4,  1, 'BO5 (FT4)', 1, 1, 'GUGUR_2X',         'BO5 (GF BO5/FT7) tanpa remis', 1, 'BO7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'CLASH_SQUAD_FT4'),
-- Sistem 12: FF Lone Wolf 1v1
(20, 12, 1, 'Lone Wolf 1v1 Iron Cage',       'KNOCKOUT',          'SKOR_BO',            2,  16, 1, 'FT5',       1, 1, 'GUGUR_1X',         'First to 5 Rounds (GF FT7)',      1, 'FT7', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'LONE_WOLF'),
-- Sistem 13: FF BR Solo 48P
(21, 13, 1, 'Solo Battle Royale 48 Pemain',  'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 48, 48, 1, '4 Match', 4, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> Booyah -> Kill -> Last Match', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'TIEBREAK_FFWS_KILL_FIRST'),

-- Sistem 14: PUBGM Rotasi 3 Grup -> GF
(22, 14, 1, 'Group Stage Rotasi (S.U.P.E.R)','LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 24, 3, '6 Match', 6, 16, 'CUTOFF_KLASEMEN',   'Total Poin -> WWCD -> Placement -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'ROTASI_GRUP', 0, NULL),
(23, 14, 2, 'Grand Final 16 Tim (S.U.P.E.R)','LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 16, 1, '6 Match', 6, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> WWCD -> Placement -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 15: PUBGM Direct Final 16T
(24, 15, 1, 'Lobby Akumulasi 16 Tim',        'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 16, 1, '5 Match', 5, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> WWCD -> Placement -> Kill -> Match Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
-- Sistem 16: PUBGM Smash Rule
(25, 16, 1, 'Grand Final Smash Rule (16T)',  'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 16, 1, '8 Match SR', 8, 1, 'CUTOFF_KLASEMEN', 'Capai Ambang Smash Rule (77 pts) + WWCD -> JUARA', 1, NULL, 1.00, 0, 0, 'SMASH_RULE', 77.00, 8, 'TETAP', 0, 'SMASH_RULE'),
-- Sistem 17: PUBGM PMGC 48T Multi-Stage
(26, 17, 1, 'PMGC Group Stage (3x16 Tim)',   'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 48, 3, '12 Match',12, 24,'CUTOFF_KLASEMEN',  'Top 3/Grup ke GF; #4-#11 ke Survival Stage', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
(27, 17, 2, 'Survival Stage (Rotasi 24T)',   'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 24, 3, '6 Match', 6, 16, 'CUTOFF_KLASEMEN',   'Top 16 ke Last Chance; #17-#24 Gugur', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'ROTASI_GRUP', 0, NULL),
(28, 17, 3, 'Last Chance (16 Tim -> Top 6)', 'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 16, 1, '6 Match', 6, 6,  'CUTOFF_KLASEMEN',   'Top 6 Melaju ke Grand Finals PMGC', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),
(29, 17, 4, 'PMGC Grand Finals 16 Tim',      'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 16, 16, 1, '8 Match SR', 8, 1, 'CUTOFF_KLASEMEN', 'S.U.P.E.R + Smash Rule', 1, NULL, 1.00, 0, 0, 'SMASH_RULE', 77.00, 8, 'TETAP', 0, 'SMASH_RULE'),
-- Sistem 18: PUBGM TDM 4v4 Warehouse
(30, 18, 1, 'TDM 4v4 Warehouse Arena',       'KNOCKOUT',          'SKOR_BO',            2,  8,  1, 'BO3 (FT15)',1, 1, 'GUGUR_1X',         'M416 Only, 5 Menit / First to 15 Kills', 1, 'BO5', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 5, 'TDM_WAREHOUSE'),
-- Sistem 19: PUBGM SEA Games Solo
(31, 19, 1, 'Solo Individual SEA Games 60P', 'LOBBY_POINTS',      'SKOR_BATTLE_ROYALE', 60, 60, 1, '8 Match', 8, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> WWCD -> Placement -> Eliminasi', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, NULL),

-- Sistem 20: MCGG Multi-Lobby Cutoff
(32, 20, 1, 'Kualifikasi Multi-Lobby 8P',    'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  16, 2, '3 Ronde', 3, 8,  'CUTOFF_KLASEMEN',   'Total Poin -> Finis #1 -> Rata2 Rank -> Ronde Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'UID_SERVER_REQUIRED'),
(33, 20, 2, 'Final Lobby 8P',                'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  8,  1, '4 Ronde', 4, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> Finis #1 -> Rata2 Rank -> Ronde Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'UID_SERVER_REQUIRED'),
-- Sistem 21: MCGG Point Accumulation
(34, 21, 1, 'Lobby Akumulasi Poin 8P',       'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  8,  1, '5 Ronde', 5, 1,  'CUTOFF_KLASEMEN',   'Total Poin -> Finis #1 -> Rata2 Rank -> Ronde Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'UID_SERVER_REQUIRED'),
-- Sistem 22: MCGG Snake Reseed -> Checkmate 18
(35, 22, 1, 'Swiss-Lobby Snake Reseed 16P',  'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  16, 2, '4 Ronde', 4, 8,  'CUTOFF_KLASEMEN',   'Snake Seeding tiap ronde -> Top 8 Final', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'SNAKE_RESEED', 0, 'UID_SERVER_REQUIRED'),
(36, 22, 2, 'Grand Final Checkmate 18 Poin', 'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  8,  1, '6 Ronde CM',6, 1, 'CUTOFF_KLASEMEN',   'Capai >= 18 Check Points lalu Finis #1!', 1, NULL, 1.00, 0, 0, 'CHECKMATE', 18.00, 6, 'TETAP', 0, 'CHECKMATE_18'),
-- Sistem 23: MCGG GO1 World Championship
(37, 23, 1, 'GO1 Group Stage (Top 5/Grup)',  'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  16, 2, '4 Ronde', 4, 10, 'CUTOFF_KLASEMEN',   'Top 5 tiap grup lolos ke Semifinal', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'UID_SERVER_REQUIRED'),
(38, 23, 2, 'GO1 Semifinal (Top 4/Grup)',    'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  16, 2, '4 Ronde', 4, 8,  'CUTOFF_KLASEMEN',   'Top 4 tiap grup menuju Grand Final 8P', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'SNAKE_RESEED', 0, 'UID_SERVER_REQUIRED'),
(39, 23, 3, 'GO1 Grand Final Checkmate',     'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  8,  1, '6 Ronde CM',6, 1, 'CUTOFF_KLASEMEN',   'Checkmate 18 Poin + Finis #1', 1, NULL, 1.00, 0, 0, 'CHECKMATE', 18.00, 6, 'TETAP', 0, 'CHECKMATE_18'),
-- Sistem 24: MCGG 2v2 Duos
(40, 24, 1, 'Lobby 2v2 Duos Squad Points',   'LOBBY_POINTS',      'SKOR_SOLO_LOBBY',    8,  8,  1, '4 Ronde', 4, 1,  'CUTOFF_KLASEMEN',   'Total Poin Tim -> Top Individual Rank -> Ronde Akhir', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 0, 'DUO_SQUAD_MCGG'),

-- Sistem 25: Catur Swiss FIDE
(41, 25, 1, 'Swiss System 5 Ronde (Dutch)',  'SWISS',             'SKOR_SWISS_CATUR',   2,  8,  1, '5 Ronde', 5, 1,  'TANPA_GUGUR_SWISS', 'Direct Encounter -> Buchholz Cut-1 -> Buchholz -> SB', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 15, 'FIDE_DUTCH_BYE_1'),
-- Sistem 26: Catur Knockout + Armageddon
(42, 26, 1, 'Knockout 1v1 + Armageddon',     'KNOCKOUT',          'SKOR_SWISS_CATUR',   2,  8,  1, 'BO3',     1, 1,  'GUGUR_1X',          'Reguler/Rapid/Blitz -> Armageddon 5v4 (Draw=Hitam)', 1, 'BO3', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 15, 'ARMAGEDDON'),
-- Sistem 27: Catur Round Robin Berger
(43, 27, 1, 'Round Robin Berger (SB)',       'GROUP_ROBIN',       'SKOR_SWISS_CATUR',   2,  8,  1, '1 Leg',   1, 1,  'CUTOFF_KLASEMEN',   'Direct Encounter -> Sonneborn-Berger -> Wins', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 25, 'TIEBREAK_SB_FIRST'),
-- Sistem 28: Catur Double Elim + Bracket Reset
(44, 28, 1, 'Double Elim + Bracket Reset',   'KNOCKOUT',          'SKOR_SWISS_CATUR',   2,  8,  1, 'BO3',     1, 1,  'GUGUR_2X_RESET',    'Winners Champ wajib kalah 2x (GF Set 2 Reset)', 1, 'BO3', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'ARMAGEDDON'),
-- Sistem 29: Catur Online Timed Arena
(45, 29, 1, 'Timed Arena 90m (Streak+Berserk)','ARENA_TIMED',     'SKOR_ARENA_STREAK',  2,  16, 1, 'Arena 90m',5, 1, 'TANPA_GUGUR_SWISS', '2-1-0 + Flame Win Streak (4/2) + Berserk (+1)', 1, NULL, 2.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 90, 'ARENA_STREAK_BERSERK'),
-- Sistem 30: Catur FIDE Team Olympiad
(46, 30, 1, 'Team Olympiad 4 Papan (Liga Beregu)', 'TEAM_MATCH_SERIES', 'SKOR_TEAM_BOARD', 2,  8,  1, '4 Papan', 5, 1,  'TANPA_GUGUR_SWISS', 'Match Points (2-1-0) -> Olympiad SB -> Board Pts', 1, NULL, 2.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 90, 'FOUR_BOARDS'),

-- Sistem 31: eFootball Group + KO
(47, 31, 1, 'Fase Grup (3-1-0)',             'GROUP_ROBIN',       'SKOR_GOL',           2,  8,  2, '1 Leg',   1, 4,  'CUTOFF_KLASEMEN',   'Poin 3-1-0 -> Selisih Gol (GD) -> Gol Memasukkan (GF)', 1, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'AUTHENTIC_TEAM'),
(48, 31, 2, 'Knockout Playoff (ET+Pen)',     'KNOCKOUT',          'SKOR_GOL',           2,  4,  1, '1 Leg+ET/Pen',1, 1,'GUGUR_1X',         'Skor Gol -> Extra Time & Adu Penalti', 1, '1 Leg+ET/Pen', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'AUTHENTIC_TEAM'),
-- Sistem 32: eFootball Liga Penuh
(49, 32, 1, 'Liga Penuh (1 Leg)',            'GROUP_ROBIN',       'SKOR_GOL',           2,  8,  1, '1 Leg',   1, 1,  'CUTOFF_KLASEMEN',   'Poin 3-1-0 -> Selisih Gol (GD) -> Gol Memasukkan (GF)', 1, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'AUTHENTIC_TEAM'),
-- Sistem 33: FIFAe World Cup (DRR + 2 Leg Agregat)
(50, 33, 1, 'FIFAe Group DRR (H2H-First)',   'GROUP_ROBIN',       'SKOR_GOL',           2,  12, 2, '2 Leg DRR',2, 8,  'CUTOFF_KLASEMEN',   'Poin -> H2H Pts/GD/GF -> Overall GD -> Overall GF', 2, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'TIEBREAK_FIFAE_H2H_FIRST'),
(51, 33, 2, 'FIFAe Knockout 2-Leg Agregat',  'KNOCKOUT',          'SKOR_GOL',           2,  8,  1, '2 Leg Agregat',1, 1,'GUGUR_1X',       'Agregat 2 Leg (No Away Goal) -> Golden Goal / Penalti', 2, '2 Leg+GG', 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'GOLDEN_GOAL_NO_AWAY'),
-- Sistem 34: eFootball Swiss League + KO
(52, 34, 1, 'Swiss League Stage (5 Ronde)',  'SWISS',             'SKOR_GOL',           2,  16, 1, '5 Ronde', 5, 8,  'CUTOFF_KLASEMEN',   'Poin 3-1-0 -> GD -> GF -> Buchholz', 1, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, NULL),
(53, 34, 2, 'Knockout Top 8 (ET+Pen)',       'KNOCKOUT',          'SKOR_GOL',           2,  8,  1, '1 Leg+ET/Pen',1, 1,'GUGUR_1X',         'Extra Time & Penalti jika imbang', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, NULL),
-- Sistem 35: eFootball 2v2 Co-op Cup
(54, 35, 1, 'Fase Grup 2v2 Co-op',           'GROUP_ROBIN',       'SKOR_GOL',           2,  8,  2, '1 Leg',   1, 4,  'CUTOFF_KLASEMEN',   'Poin 3-1-0 -> H2H -> GD -> GF', 1, NULL, 3.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'TIEBREAK_FIFAE_H2H_FIRST'),
(55, 35, 2, 'Knockout 2v2 Co-op',            'KNOCKOUT',          'SKOR_GOL',           2,  4,  1, '1 Leg+GG',1, 1,  'GUGUR_1X',          'Golden Goal -> Penalti', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 10, 'GOLDEN_GOAL_NO_AWAY'),
-- Sistem 36: eFootball Clan War KOTH
(56, 36, 1, 'Clan War King of the Hill',     'GAUNTLET',          'SKOR_GOL',           2,  6,  1, 'KOTH Estafet',1, 1,'GUGUR_1X',         'Pemenang bertahan lanjut ke penantang berikutnya', 1, NULL, 1.00, 0, 0, 'TIDAK_ADA', 0, 0, 'TETAP', 6, 'CLAN_KOTH');

-- 6. ATURAN POIN PERINGKAT (Seluruh Fase Lobby: FFWS 12T, FF Solo 48P, PUBGM S.U.P.E.R 16T, SEA Games Solo 60P, MCGG 8P)
INSERT INTO aturan_poin_peringkat (fase_sistem_id, peringkat, poin_placement, poin_per_kill) VALUES
-- Free Fire FFWS 12 Tim (Fase 12, 13, 14, 15, 16, 17)
(12, 1, 12, 1),(12, 2, 9, 1),(12, 3, 8, 1),(12, 4, 7, 1),(12, 5, 6, 1),(12, 6, 5, 1),(12, 7, 4, 1),(12, 8, 3, 1),(12, 9, 2, 1),(12, 10, 1, 1),(12, 11, 0, 1),(12, 12, 0, 1),
(13, 1, 12, 1),(13, 2, 9, 1),(13, 3, 8, 1),(13, 4, 7, 1),(13, 5, 6, 1),(13, 6, 5, 1),(13, 7, 4, 1),(13, 8, 3, 1),(13, 9, 2, 1),(13, 10, 1, 1),(13, 11, 0, 1),(13, 12, 0, 1),
(14, 1, 12, 1),(14, 2, 9, 1),(14, 3, 8, 1),(14, 4, 7, 1),(14, 5, 6, 1),(14, 6, 5, 1),(14, 7, 4, 1),(14, 8, 3, 1),(14, 9, 2, 1),(14, 10, 1, 1),(14, 11, 0, 1),(14, 12, 0, 1),
(15, 1, 12, 1),(15, 2, 9, 1),(15, 3, 8, 1),(15, 4, 7, 1),(15, 5, 6, 1),(15, 6, 5, 1),(15, 7, 4, 1),(15, 8, 3, 1),(15, 9, 2, 1),(15, 10, 1, 1),(15, 11, 0, 1),(15, 12, 0, 1),
(16, 1, 12, 1),(16, 2, 9, 1),(16, 3, 8, 1),(16, 4, 7, 1),(16, 5, 6, 1),(16, 6, 5, 1),(16, 7, 4, 1),(16, 8, 3, 1),(16, 9, 2, 1),(16, 10, 1, 1),(16, 11, 0, 1),(16, 12, 0, 1),
(17, 1, 12, 1),(17, 2, 9, 1),(17, 3, 8, 1),(17, 4, 7, 1),(17, 5, 6, 1),(17, 6, 5, 1),(17, 7, 4, 1),(17, 8, 3, 1),(17, 9, 2, 1),(17, 10, 1, 1),(17, 11, 0, 1),(17, 12, 0, 1),
-- Free Fire BR Solo 48P (Fase 21 — lengkap peringkat 1..48)
(21, 1, 20, 1),(21, 2, 16, 1),(21, 3, 14, 1),(21, 4, 12, 1),(21, 5, 10, 1),(21, 6, 6, 1),(21, 7, 6, 1),(21, 8, 6, 1),(21, 9, 6, 1),(21, 10, 6, 1),
(21, 11, 4, 1),(21, 12, 4, 1),(21, 13, 4, 1),(21, 14, 4, 1),(21, 15, 4, 1),(21, 16, 3, 1),(21, 17, 3, 1),(21, 18, 3, 1),(21, 19, 3, 1),(21, 20, 3, 1),
(21, 21, 2, 1),(21, 22, 2, 1),(21, 23, 2, 1),(21, 24, 2, 1),(21, 25, 2, 1),(21, 26, 1, 1),(21, 27, 1, 1),(21, 28, 1, 1),(21, 29, 1, 1),(21, 30, 1, 1),
(21, 31, 1, 1),(21, 32, 1, 1),(21, 33, 1, 1),(21, 34, 1, 1),(21, 35, 1, 1),(21, 36, 0, 1),(21, 37, 0, 1),(21, 38, 0, 1),(21, 39, 0, 1),(21, 40, 0, 1),
(21, 41, 0, 1),(21, 42, 0, 1),(21, 43, 0, 1),(21, 44, 0, 1),(21, 45, 0, 1),(21, 46, 0, 1),(21, 47, 0, 1),(21, 48, 0, 1),
-- PUBG Mobile S.U.P.E.R 16 Tim (Fase 22..29)
(22, 1, 10, 1),(22, 2, 6, 1),(22, 3, 5, 1),(22, 4, 4, 1),(22, 5, 3, 1),(22, 6, 2, 1),(22, 7, 1, 1),(22, 8, 1, 1),
(22, 9, 0, 1),(22, 10, 0, 1),(22, 11, 0, 1),(22, 12, 0, 1),(22, 13, 0, 1),(22, 14, 0, 1),(22, 15, 0, 1),(22, 16, 0, 1),
(23, 1, 10, 1),(23, 2, 6, 1),(23, 3, 5, 1),(23, 4, 4, 1),(23, 5, 3, 1),(23, 6, 2, 1),(23, 7, 1, 1),(23, 8, 1, 1),
(23, 9, 0, 1),(23, 10, 0, 1),(23, 11, 0, 1),(23, 12, 0, 1),(23, 13, 0, 1),(23, 14, 0, 1),(23, 15, 0, 1),(23, 16, 0, 1),
(24, 1, 10, 1),(24, 2, 6, 1),(24, 3, 5, 1),(24, 4, 4, 1),(24, 5, 3, 1),(24, 6, 2, 1),(24, 7, 1, 1),(24, 8, 1, 1),
(24, 9, 0, 1),(24, 10, 0, 1),(24, 11, 0, 1),(24, 12, 0, 1),(24, 13, 0, 1),(24, 14, 0, 1),(24, 15, 0, 1),(24, 16, 0, 1),
(25, 1, 10, 1),(25, 2, 6, 1),(25, 3, 5, 1),(25, 4, 4, 1),(25, 5, 3, 1),(25, 6, 2, 1),(25, 7, 1, 1),(25, 8, 1, 1),
(25, 9, 0, 1),(25, 10, 0, 1),(25, 11, 0, 1),(25, 12, 0, 1),(25, 13, 0, 1),(25, 14, 0, 1),(25, 15, 0, 1),(25, 16, 0, 1),
(26, 1, 10, 1),(26, 2, 6, 1),(26, 3, 5, 1),(26, 4, 4, 1),(26, 5, 3, 1),(26, 6, 2, 1),(26, 7, 1, 1),(26, 8, 1, 1),
(26, 9, 0, 1),(26, 10, 0, 1),(26, 11, 0, 1),(26, 12, 0, 1),(26, 13, 0, 1),(26, 14, 0, 1),(26, 15, 0, 1),(26, 16, 0, 1),
(27, 1, 10, 1),(27, 2, 6, 1),(27, 3, 5, 1),(27, 4, 4, 1),(27, 5, 3, 1),(27, 6, 2, 1),(27, 7, 1, 1),(27, 8, 1, 1),
(27, 9, 0, 1),(27, 10, 0, 1),(27, 11, 0, 1),(27, 12, 0, 1),(27, 13, 0, 1),(27, 14, 0, 1),(27, 15, 0, 1),(27, 16, 0, 1),
(28, 1, 10, 1),(28, 2, 6, 1),(28, 3, 5, 1),(28, 4, 4, 1),(28, 5, 3, 1),(28, 6, 2, 1),(28, 7, 1, 1),(28, 8, 1, 1),
(28, 9, 0, 1),(28, 10, 0, 1),(28, 11, 0, 1),(28, 12, 0, 1),(28, 13, 0, 1),(28, 14, 0, 1),(28, 15, 0, 1),(28, 16, 0, 1),
(29, 1, 10, 1),(29, 2, 6, 1),(29, 3, 5, 1),(29, 4, 4, 1),(29, 5, 3, 1),(29, 6, 2, 1),(29, 7, 1, 1),(29, 8, 1, 1),
(29, 9, 0, 1),(29, 10, 0, 1),(29, 11, 0, 1),(29, 12, 0, 1),(29, 13, 0, 1),(29, 14, 0, 1),(29, 15, 0, 1),(29, 16, 0, 1),
-- PUBG SEA Games Solo 60P (Fase 31 — lengkap peringkat 1..60)
(31, 1, 20, 1),(31, 2, 16, 1),(31, 3, 15, 1),(31, 4, 13, 1),(31, 5, 11, 1),(31, 6, 8, 1),(31, 7, 7, 1),(31, 8, 6, 1),(31, 9, 5, 1),(31, 10, 5, 1),
(31, 11, 4, 1),(31, 12, 4, 1),(31, 13, 4, 1),(31, 14, 4, 1),(31, 15, 4, 1),(31, 16, 3, 1),(31, 17, 3, 1),(31, 18, 3, 1),(31, 19, 3, 1),(31, 20, 3, 1),
(31, 21, 2, 1),(31, 22, 2, 1),(31, 23, 2, 1),(31, 24, 2, 1),(31, 25, 2, 1),(31, 26, 2, 1),(31, 27, 2, 1),(31, 28, 2, 1),(31, 29, 2, 1),(31, 30, 2, 1),
(31, 31, 1, 1),(31, 32, 1, 1),(31, 33, 1, 1),(31, 34, 1, 1),(31, 35, 1, 1),(31, 36, 1, 1),(31, 37, 1, 1),(31, 38, 1, 1),(31, 39, 1, 1),(31, 40, 1, 1),
(31, 41, 0, 1),(31, 42, 0, 1),(31, 43, 0, 1),(31, 44, 0, 1),(31, 45, 0, 1),(31, 46, 0, 1),(31, 47, 0, 1),(31, 48, 0, 1),(31, 49, 0, 1),(31, 50, 0, 1),
(31, 51, 0, 1),(31, 52, 0, 1),(31, 53, 0, 1),(31, 54, 0, 1),(31, 55, 0, 1),(31, 56, 0, 1),(31, 57, 0, 1),(31, 58, 0, 1),(31, 59, 0, 1),(31, 60, 0, 1),
-- MCGG 8P Standar 8..1 (Fase 32..40)
(32, 1, 8, 0),(32, 2, 7, 0),(32, 3, 6, 0),(32, 4, 5, 0),(32, 5, 4, 0),(32, 6, 3, 0),(32, 7, 2, 0),(32, 8, 1, 0),
(33, 1, 8, 0),(33, 2, 7, 0),(33, 3, 6, 0),(33, 4, 5, 0),(33, 5, 4, 0),(33, 6, 3, 0),(33, 7, 2, 0),(33, 8, 1, 0),
(34, 1, 8, 0),(34, 2, 7, 0),(34, 3, 6, 0),(34, 4, 5, 0),(34, 5, 4, 0),(34, 6, 3, 0),(34, 7, 2, 0),(34, 8, 1, 0),
(35, 1, 8, 0),(35, 2, 7, 0),(35, 3, 6, 0),(35, 4, 5, 0),(35, 5, 4, 0),(35, 6, 3, 0),(35, 7, 2, 0),(35, 8, 1, 0),
(36, 1, 8, 0),(36, 2, 7, 0),(36, 3, 6, 0),(36, 4, 5, 0),(36, 5, 4, 0),(36, 6, 3, 0),(36, 7, 2, 0),(36, 8, 1, 0),
(37, 1, 8, 0),(37, 2, 7, 0),(37, 3, 6, 0),(37, 4, 5, 0),(37, 5, 4, 0),(37, 6, 3, 0),(37, 7, 2, 0),(37, 8, 1, 0),
(38, 1, 8, 0),(38, 2, 7, 0),(38, 3, 6, 0),(38, 4, 5, 0),(38, 5, 4, 0),(38, 6, 3, 0),(38, 7, 2, 0),(38, 8, 1, 0),
(39, 1, 8, 0),(39, 2, 7, 0),(39, 3, 6, 0),(39, 4, 5, 0),(39, 5, 4, 0),(39, 6, 3, 0),(39, 7, 2, 0),(39, 8, 1, 0),
(40, 1, 8, 0),(40, 2, 7, 0),(40, 3, 6, 0),(40, 4, 5, 0),(40, 5, 4, 0),(40, 6, 3, 0),(40, 7, 2, 0),(40, 8, 1, 0);

-- 7. TEAMS (MLBB 8 Tim, Free Fire 12 Tim, PUBG Mobile 4 Tim)
INSERT INTO teams (id, game_id, nama_tim, tag_tim, kapten_user_id) VALUES
(1,  1, 'Garuda Esports',   'GRD', 2),
(2,  1, 'Phoenix Rising',   'PHX', 3),
(3,  1, 'Rex Regum Academy','RRA', 4),
(4,  1, 'Nova Vanguard',    'NVA', 5),
(5,  1, 'Iron Wolves',      'IRW', 6),
(6,  1, 'Storm Raiders',    'STR', 7),
(7,  1, 'Blaze Unit',       'BLZ', 8),
(8,  1, 'Crimson Owls',     'CRO', 9),
(9,  2, 'Phoenix Squad',    'PXS', 2),
(10, 2, 'Garuda Strike',    'GRS', 8),
(11, 2, 'Night Owls FF',    'NOW', 9),
(12, 2, 'Lava Rangers',     'LVR', 10),
(13, 2, 'Ghost Unit',       'GHU', 11),
(14, 2, 'Blitz Crew',       'BLC', 12),
(15, 2, 'Red Hawks',        'RDH', 13),
(16, 2, 'Sky Breakers',     'SKB', 14),
(17, 2, 'Shadow Lynx FF',   'SLX', 15),
(18, 2, 'Vortex FF',        'VTX', 16),
(19, 2, 'Titan Core FF',    'TTC', 17),
(20, 2, 'Ember Knights',    'EMK', 18),
(21, 3, 'Nusantara Alpha',  'NSA', 11),
(22, 3, 'Sniper Elite ID',  'SEI', 14),
(23, 3, 'Delta Force PUBGM','DFP', 16),
(24, 3, 'Omega Squad',      'OMG', 18);

-- 8. TEAM MEMBERS
INSERT INTO team_members (team_id, user_id, nickname_ingame, game_role_id, is_cadangan) VALUES
(1, 2,  'Viter',     2, 0), (1, 3,  'RakaX',     5, 0), (1, 4,  'DimasID',   3, 0), (1, 5,  'SasaCarry', 4, 0), (1, 6,  'BimaWall',  1, 0), (1, 7, 'FajarSub', 4, 1),
(2, 13, 'JudaMid',   3, 0), (2, 14, 'DaffaEXP',  1, 0), (2, 15, 'CitraRm',   5, 0), (2, 16, 'DewaJg',    2, 0), (2, 17, 'HanaGld',   4, 0),
(3, NULL, 'RRA_EXP',  1, 0), (3, NULL, 'RRA_JG',  2, 0), (3, NULL, 'RRA_Mid', 3, 0), (3, NULL, 'RRA_Gld', 4, 0), (3, NULL, 'RRA_Rm', 5, 0),
(4, NULL, 'NVA_EXP',  1, 0), (4, NULL, 'NVA_JG',  2, 0), (4, NULL, 'NVA_Mid', 3, 0), (4, NULL, 'NVA_Gld', 4, 0), (4, NULL, 'NVA_Rm', 5, 0),
(5, NULL, 'IRW_EXP',  1, 0), (5, NULL, 'IRW_JG',  2, 0), (5, NULL, 'IRW_Mid', 3, 0), (5, NULL, 'IRW_Gld', 4, 0), (5, NULL, 'IRW_Rm', 5, 0),
(6, NULL, 'STR_EXP',  1, 0), (6, NULL, 'STR_JG',  2, 0), (6, NULL, 'STR_Mid', 3, 0), (6, NULL, 'STR_Gld', 4, 0), (6, NULL, 'STR_Rm', 5, 0),
(7, NULL, 'BLZ_EXP',  1, 0), (7, NULL, 'BLZ_JG',  2, 0), (7, NULL, 'BLZ_Mid', 3, 0), (7, NULL, 'BLZ_Gld', 4, 0), (7, NULL, 'BLZ_Rm', 5, 0),
(8, NULL, 'CRO_EXP',  1, 0), (8, NULL, 'CRO_JG',  2, 0), (8, NULL, 'CRO_Mid', 3, 0), (8, NULL, 'CRO_Gld', 4, 0), (8, NULL, 'CRO_Rm', 5, 0),
(9, 2,  'ViterFF',   6, 0), (9, 8,  'GilangAwm', 8, 0), (9, 9,  'PutriSup',  7, 0), (9, 10, 'YogaIGL',   9, 0), (9, 12, 'RandiSub',  6, 1),
(10, NULL, 'GRS_1', 6, 0), (10, NULL, 'GRS_2', 7, 0), (10, NULL, 'GRS_3', 8, 0), (10, NULL, 'GRS_4', 9, 0),
(11, NULL, 'NOW_1', 6, 0), (11, NULL, 'NOW_2', 7, 0), (11, NULL, 'NOW_3', 8, 0), (11, NULL, 'NOW_4', 9, 0),
(12, NULL, 'LVR_1', 6, 0), (12, NULL, 'LVR_2', 7, 0), (12, NULL, 'LVR_3', 8, 0), (12, NULL, 'LVR_4', 9, 0),
(13, NULL, 'GHU_1', 6, 0), (13, NULL, 'GHU_2', 7, 0), (13, NULL, 'GHU_3', 8, 0), (13, NULL, 'GHU_4', 9, 0),
(14, NULL, 'BLC_1', 6, 0), (14, NULL, 'BLC_2', 7, 0), (14, NULL, 'BLC_3', 8, 0), (14, NULL, 'BLC_4', 9, 0),
(15, NULL, 'RDH_1', 6, 0), (15, NULL, 'RDH_2', 7, 0), (15, NULL, 'RDH_3', 8, 0), (15, NULL, 'RDH_4', 9, 0),
(16, NULL, 'SKB_1', 6, 0), (16, NULL, 'SKB_2', 7, 0), (16, NULL, 'SKB_3', 8, 0), (16, NULL, 'SKB_4', 9, 0),
(17, NULL, 'SLX_1', 6, 0), (17, NULL, 'SLX_2', 7, 0), (17, NULL, 'SLX_3', 8, 0), (17, NULL, 'SLX_4', 9, 0),
(18, NULL, 'VTX_1', 6, 0), (18, NULL, 'VTX_2', 7, 0), (18, NULL, 'VTX_3', 8, 0), (18, NULL, 'VTX_4', 9, 0),
(19, NULL, 'TTC_1', 6, 0), (19, NULL, 'TTC_2', 7, 0), (19, NULL, 'TTC_3', 8, 0), (19, NULL, 'TTC_4', 9, 0),
(20, NULL, 'EMK_1', 6, 0), (20, NULL, 'EMK_2', 7, 0), (20, NULL, 'EMK_3', 8, 0), (20, NULL, 'EMK_4', 9, 0),
(21, 11, 'FahriIGL', 10, 0), (21, NULL, 'NSA_Frg', 11, 0), (21, NULL, 'NSA_Sup', 12, 0), (21, NULL, 'NSA_Sct', 13, 0),
(22, 14, 'DaffaSct', 13, 0), (22, NULL, 'SEI_IGL', 10, 0), (22, NULL, 'SEI_Frg', 11, 0), (22, NULL, 'SEI_Sup', 12, 0),
(23, 16, 'DewaFrg',  11, 0), (23, NULL, 'DFP_IGL', 10, 0), (23, NULL, 'DFP_Sup', 12, 0), (23, NULL, 'DFP_Sct', 13, 0),
(24, 18, 'IndraSup', 12, 0), (24, NULL, 'OMG_IGL', 10, 0), (24, NULL, 'OMG_Frg', 11, 0), (24, NULL, 'OMG_Sct', 13, 0);

-- 9. TURNAMEN AKTIF (4 Showcase + 2 Turnamen Format Baru: GSL & Catur Timed Arena)
INSERT INTO turnamen (id, kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai, kuota_peserta, status, fase_aktif_id, created_by) VALUES
(1, 'MLBB-DE26',  1, 1,  'MLBB Nusantara Double Elim Cup 2026', CURRENT_DATE,                        8,  'BERLANGSUNG', 2,  1),
(2, 'FF-SHOW26',  2, 9,  'FF Showdown Grand Final Lobby 2026',   CURRENT_DATE,                        12, 'BERLANGSUNG', 14, 1),
(3, 'CTR-SWISS',  5, 25, 'ArenaForge Catur Open Swiss 2026',     CURRENT_DATE,                        8,  'BERLANGSUNG', 41, 1),
(4, 'EFB-CUP26',  6, 31, 'eFootball Campus Championship 2026',   DATE_ADD(CURRENT_DATE, INTERVAL 2 DAY), 8, 'PENDAFTARAN', 47, 1),
(5, 'MLBB-GSL26', 1, 5,  'MLBB GSL Snapdragon Qualifier 2026',   DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY), 8, 'PENDAFTARAN', 8,  1),
(6, 'CTR-ARN26',  5, 29, 'ArenaForge Chess Timed Arena 90m',     CURRENT_DATE,                        8,  'BERLANGSUNG', 45, 1);

-- 10. PESERTA TURNAMEN
INSERT INTO peserta_turnamen (id, turnamen_id, team_id, user_id, nama_tampilan, grup_awal, seed_nomor, status_peserta, poin_headstart) VALUES
(1,  1, 1,    NULL, 'Garuda Esports',    'Grup A',       1,  'UPPER', 0),
(2,  1, 2,    NULL, 'Phoenix Rising',    'Grup B',       2,  'UPPER', 0),
(3,  1, 3,    NULL, 'Rex Regum Academy', 'Grup A',       3,  'UPPER', 0),
(4,  1, 4,    NULL, 'Nova Vanguard',     'Grup B',       4,  'LOWER', 0),
(5,  1, 5,    NULL, 'Iron Wolves',       'Grup A',       5,  'GUGUR', 0),
(6,  1, 6,    NULL, 'Storm Raiders',     'Grup A',       6,  'GUGUR', 0),
(7,  1, 7,    NULL, 'Blaze Unit',        'Grup B',       7,  'GUGUR', 0),
(8,  1, 8,    NULL, 'Crimson Owls',      'Grup B',       8,  'GUGUR', 0),
(9,  2, 9,    NULL, 'Phoenix Squad',     'Lobby Utama',  1,  'AKTIF', 0),
(10, 2, 10,   NULL, 'Garuda Strike',     'Lobby Utama',  2,  'AKTIF', 0),
(11, 2, 11,   NULL, 'Night Owls FF',     'Lobby Utama',  3,  'AKTIF', 0),
(12, 2, 12,   NULL, 'Lava Rangers',      'Lobby Utama',  4,  'AKTIF', 0),
(13, 2, 13,   NULL, 'Ghost Unit',        'Lobby Utama',  5,  'AKTIF', 0),
(14, 2, 14,   NULL, 'Blitz Crew',        'Lobby Utama',  6,  'AKTIF', 0),
(15, 2, 15,   NULL, 'Red Hawks',         'Lobby Utama',  7,  'AKTIF', 0),
(16, 2, 16,   NULL, 'Sky Breakers',      'Lobby Utama',  8,  'AKTIF', 0),
(17, 2, 17,   NULL, 'Shadow Lynx FF',    'Lobby Utama',  9,  'AKTIF', 0),
(18, 2, 18,   NULL, 'Vortex FF',         'Lobby Utama',  10, 'AKTIF', 0),
(19, 2, 19,   NULL, 'Titan Core FF',     'Lobby Utama',  11, 'AKTIF', 0),
(20, 2, 20,   NULL, 'Ember Knights',     'Lobby Utama',  12, 'AKTIF', 0),
(21, 3, NULL, 13,   'Juda Sembiring',    'Swiss',        1,  'AKTIF', 0),
(22, 3, NULL, 2,    'Viter Pratama',     'Swiss',        2,  'AKTIF', 0),
(23, 3, NULL, 11,   'Fahri Alamsyah',    'Swiss',        3,  'AKTIF', 0),
(24, 3, NULL, 14,   'Daffa Mahendra',    'Swiss',        4,  'AKTIF', 0),
(25, 3, NULL, 12,   'Randi Kurniawan',   'Swiss',        5,  'AKTIF', 0),
(26, 3, NULL, 16,   'Dewa Kusuma',       'Swiss',        6,  'AKTIF', 0),
(27, 3, NULL, 3,    'Raka Wijaya',       'Swiss',        7,  'AKTIF', 0),
(28, 3, NULL, 5,    'Sasa Putri',        'Swiss',        8,  'AKTIF', 0),
(29, 4, NULL, 13,   'Juda Sembiring',    'Belum Diundi', 1,  'TERDAFTAR', 0),
(30, 4, NULL, 14,   'Daffa Mahendra',    'Belum Diundi', 2,  'TERDAFTAR', 0),
(31, 4, NULL, 11,   'Fahri Alamsyah',    'Belum Diundi', 3,  'TERDAFTAR', 0),
(32, 4, NULL, 12,   'Randi Kurniawan',   'Belum Diundi', 4,  'TERDAFTAR', 0),
(33, 5, 1,    NULL, 'Garuda Esports',    'Belum Diundi', 1,  'TERDAFTAR', 0),
(34, 5, 2,    NULL, 'Phoenix Rising',    'Belum Diundi', 2,  'TERDAFTAR', 0),
(35, 5, 3,    NULL, 'Rex Regum Academy', 'Belum Diundi', 3,  'TERDAFTAR', 0),
(36, 5, 4,    NULL, 'Nova Vanguard',     'Belum Diundi', 4,  'TERDAFTAR', 0),
(37, 6, NULL, 13,   'Juda Sembiring',    'Arena 90m',    1,  'AKTIF', 0),
(38, 6, NULL, 2,    'Viter Pratama',     'Arena 90m',    2,  'AKTIF', 0),
(39, 6, NULL, 11,   'Fahri Alamsyah',    'Arena 90m',    3,  'AKTIF', 0),
(40, 6, NULL, 14,   'Daffa Mahendra',    'Arena 90m',    4,  'AKTIF', 0),
(41, 6, NULL, 12,   'Randi Kurniawan',   'Arena 90m',    5,  'AKTIF', 0),
(42, 6, NULL, 16,   'Dewa Kusuma',       'Arena 90m',    6,  'AKTIF', 0);

-- 11. PERTANDINGAN & HASIL SEED
INSERT INTO pertandingan (id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan, jadwal_waktu, status_match, catatan_hasil) VALUES
(1,  1, 1, 'GA-1', 'Grup A', 1, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), 'SELESAI', 'BO3'),
(2,  1, 1, 'GA-2', 'Grup A', 1, 2, DATE_SUB(NOW(), INTERVAL 5 DAY), 'SELESAI', 'BO3'),
(3,  1, 1, 'GA-3', 'Grup A', 2, 3, DATE_SUB(NOW(), INTERVAL 4 DAY), 'SELESAI', 'BO3'),
(4,  1, 1, 'GA-4', 'Grup A', 2, 4, DATE_SUB(NOW(), INTERVAL 4 DAY), 'SELESAI', 'BO3'),
(5,  1, 1, 'GA-5', 'Grup A', 3, 5, DATE_SUB(NOW(), INTERVAL 3 DAY), 'SELESAI', 'BO3'),
(6,  1, 1, 'GA-6', 'Grup A', 3, 6, DATE_SUB(NOW(), INTERVAL 3 DAY), 'SELESAI', 'BO3'),
(7,  1, 1, 'GB-1', 'Grup B', 1, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), 'SELESAI', 'BO3'),
(8,  1, 1, 'GB-2', 'Grup B', 1, 2, DATE_SUB(NOW(), INTERVAL 5 DAY), 'SELESAI', 'BO3'),
(9,  1, 1, 'GB-3', 'Grup B', 2, 3, DATE_SUB(NOW(), INTERVAL 4 DAY), 'SELESAI', 'BO3'),
(10, 1, 1, 'GB-4', 'Grup B', 2, 4, DATE_SUB(NOW(), INTERVAL 4 DAY), 'SELESAI', 'BO3'),
(11, 1, 1, 'GB-5', 'Grup B', 3, 5, DATE_SUB(NOW(), INTERVAL 3 DAY), 'SELESAI', 'BO3'),
(12, 1, 1, 'GB-6', 'Grup B', 3, 6, DATE_SUB(NOW(), INTERVAL 3 DAY), 'SELESAI', 'BO3');

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, skor_utama, poin_diperoleh, gol_masuk, gol_kebobolan, status_hasil) VALUES
(1,  1, 1, 2, 3, 2, 0, 'MENANG'), (1,  3, 2, 0, 0, 0, 2, 'KALAH'),
(2,  5, 1, 2, 3, 2, 1, 'MENANG'), (2,  6, 2, 1, 0, 1, 2, 'KALAH'),
(3,  1, 1, 2, 3, 2, 1, 'MENANG'), (3,  5, 2, 1, 0, 1, 2, 'KALAH'),
(4,  3, 1, 2, 3, 2, 0, 'MENANG'), (4,  6, 2, 0, 0, 0, 2, 'KALAH'),
(5,  1, 1, 2, 3, 2, 0, 'MENANG'), (5,  6, 2, 0, 0, 0, 2, 'KALAH'),
(6,  3, 1, 2, 3, 2, 1, 'MENANG'), (6,  5, 2, 1, 0, 1, 2, 'KALAH'),
(7,  2, 1, 2, 3, 2, 0, 'MENANG'), (7,  4, 2, 0, 0, 0, 2, 'KALAH'),
(8,  7, 1, 2, 3, 2, 1, 'MENANG'), (8,  8, 2, 1, 0, 1, 2, 'KALAH'),
(9,  2, 1, 2, 3, 2, 0, 'MENANG'), (9,  7, 2, 0, 0, 0, 2, 'KALAH'),
(10, 4, 1, 2, 3, 2, 1, 'MENANG'), (10, 8, 2, 1, 0, 1, 2, 'KALAH'),
(11, 2, 1, 2, 3, 2, 1, 'MENANG'), (11, 8, 2, 1, 0, 1, 2, 'KALAH'),
(12, 4, 1, 2, 3, 2, 0, 'MENANG'), (12, 7, 2, 0, 0, 0, 2, 'KALAH');

-- Turnamen 1 Fase 2: Double Elimination 4 Tim (ID fase 2)
INSERT INTO pertandingan (id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan, jadwal_waktu, status_match, catatan_hasil) VALUES
(13, 1, 2, 'UB-SF1', 'UPPER',       1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY),  'SELESAI',  'BO5'),
(14, 1, 2, 'UB-SF2', 'UPPER',       1, 2, DATE_ADD(NOW(), INTERVAL 4 HOUR), 'SIAP',     NULL),
(15, 1, 2, 'UB-F',   'UPPER',       2, 1, DATE_ADD(NOW(), INTERVAL 1 DAY),  'MENUNGGU', NULL),
(16, 1, 2, 'LB-R1',  'LOWER',       1, 1, DATE_ADD(NOW(), INTERVAL 1 DAY),  'MENUNGGU', NULL),
(17, 1, 2, 'LB-F',   'LOWER',       2, 1, DATE_ADD(NOW(), INTERVAL 2 DAY),  'MENUNGGU', NULL),
(18, 1, 2, 'GF',     'GRAND_FINAL', 3, 1, DATE_ADD(NOW(), INTERVAL 3 DAY),  'MENUNGGU', NULL);

UPDATE pertandingan SET next_win_match_id = 15, next_win_slot = 1, next_lose_match_id = 16, next_lose_slot = 1 WHERE id = 13;
UPDATE pertandingan SET next_win_match_id = 15, next_win_slot = 2, next_lose_match_id = 16, next_lose_slot = 2 WHERE id = 14;
UPDATE pertandingan SET next_win_match_id = 18, next_win_slot = 1, next_lose_match_id = 17, next_lose_slot = 1 WHERE id = 15;
UPDATE pertandingan SET next_win_match_id = 17, next_win_slot = 2 WHERE id = 16;
UPDATE pertandingan SET next_win_match_id = 18, next_win_slot = 2 WHERE id = 17;

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, placeholder_teks, skor_utama, poin_diperoleh, gol_masuk, gol_kebobolan, status_hasil) VALUES
(13, 1,    1, 'Juara Grup A',    3, 1, 3, 1, 'MENANG'),
(13, 4,    2, 'Runner-up Grup B',1, 0, 1, 3, 'KALAH'),
(14, 2,    1, 'Juara Grup B',    0, 0, 0, 0, 'MENUNGGU'),
(14, 3,    2, 'Runner-up Grup A',0, 0, 0, 0, 'MENUNGGU'),
(15, 1,    1, 'Pemenang UB-SF1', 0, 0, 0, 0, 'MENUNGGU'),
(15, NULL, 2, 'Pemenang UB-SF2', 0, 0, 0, 0, 'MENUNGGU'),
(16, 4,    1, 'Kalah UB-SF1',    0, 0, 0, 0, 'MENUNGGU'),
(16, NULL, 2, 'Kalah UB-SF2',    0, 0, 0, 0, 'MENUNGGU'),
(17, NULL, 1, 'Kalah UB-F',      0, 0, 0, 0, 'MENUNGGU'),
(17, NULL, 2, 'Pemenang LB-R1',  0, 0, 0, 0, 'MENUNGGU'),
(18, NULL, 1, 'Juara Upper',     0, 0, 0, 0, 'MENUNGGU'),
(18, NULL, 2, 'Juara Lower',     0, 0, 0, 0, 'MENUNGGU');

-- Turnamen 2: FF Grand Final Lobby 12 Tim (ID fase 14)
INSERT INTO pertandingan (id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan, jadwal_waktu, status_match, catatan_hasil) VALUES
(19, 2, 14, 'GF-M1', 'Lobby Utama', 1, 1, DATE_SUB(NOW(), INTERVAL 3 HOUR), 'SELESAI', 'Booyah: Phoenix Squad'),
(20, 2, 14, 'GF-M2', 'Lobby Utama', 2, 1, DATE_ADD(NOW(), INTERVAL 2 HOUR), 'SIAP',    NULL),
(21, 2, 14, 'GF-M3', 'Lobby Utama', 3, 1, DATE_ADD(NOW(), INTERVAL 4 HOUR), 'SIAP',    NULL),
(22, 2, 14, 'GF-M4', 'Lobby Utama', 4, 1, DATE_ADD(NOW(), INTERVAL 1 DAY),  'SIAP',    NULL),
(23, 2, 14, 'GF-M5', 'Lobby Utama', 5, 1, DATE_ADD(NOW(), INTERVAL 1 DAY),  'SIAP',    NULL),
(24, 2, 14, 'GF-M6', 'Lobby Utama', 6, 1, DATE_ADD(NOW(), INTERVAL 1 DAY),  'SIAP',    NULL);

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, skor_utama, poin_diperoleh, peringkat_lobby, jumlah_kill, status_hasil) VALUES
(19, 9,  1,  20, 20, 1,  8, 'MENANG'),
(19, 10, 2,  14, 14, 2,  5, 'KALAH'),
(19, 11, 3,  12, 12, 3,  4, 'KALAH'),
(19, 12, 4,  10, 10, 4,  3, 'KALAH'),
(19, 13, 5,  11, 11, 5,  5, 'KALAH'),
(19, 14, 6,  7,  7,  6,  2, 'KALAH'),
(19, 15, 7,  6,  6,  7,  2, 'KALAH'),
(19, 16, 8,  4,  4,  8,  1, 'KALAH'),
(19, 17, 9,  3,  3,  9,  1, 'KALAH'),
(19, 18, 10, 2,  2,  10, 1, 'KALAH'),
(19, 19, 11, 0,  0,  11, 0, 'KALAH'),
(19, 20, 12, 0,  0,  12, 0, 'KALAH');

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, status_hasil)
SELECT m.id, p.id, (p.id - 8), 'MENUNGGU'
FROM (SELECT 20 AS id UNION ALL SELECT 21 UNION ALL SELECT 22 UNION ALL SELECT 23 UNION ALL SELECT 24) AS m
CROSS JOIN peserta_turnamen p
WHERE p.turnamen_id = 2;

-- Turnamen 3: Catur Open Swiss (ID fase 41)
INSERT INTO pertandingan (id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan, jadwal_waktu, status_match, catatan_hasil) VALUES
(25, 3, 41, 'R1-M1', 'Ronde 1', 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY),  'SELESAI', '1 - 0'),
(26, 3, 41, 'R1-M2', 'Ronde 1', 1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY),  'SELESAI', '1 - 0'),
(27, 3, 41, 'R1-M3', 'Ronde 1', 1, 3, DATE_SUB(NOW(), INTERVAL 1 DAY),  'SELESAI', '0.5 - 0.5'),
(28, 3, 41, 'R1-M4', 'Ronde 1', 1, 4, DATE_SUB(NOW(), INTERVAL 1 DAY),  'SELESAI', '0 - 1'),
(29, 3, 41, 'R2-M1', 'Ronde 2', 2, 1, DATE_ADD(NOW(), INTERVAL 3 HOUR), 'SIAP',    NULL),
(30, 3, 41, 'R2-M2', 'Ronde 2', 2, 2, DATE_ADD(NOW(), INTERVAL 3 HOUR), 'SIAP',    NULL),
(31, 3, 41, 'R2-M3', 'Ronde 2', 2, 3, DATE_ADD(NOW(), INTERVAL 3 HOUR), 'SIAP',    NULL),
(32, 3, 41, 'R2-M4', 'Ronde 2', 2, 4, DATE_ADD(NOW(), INTERVAL 3 HOUR), 'SIAP',    NULL);

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, skor_utama, poin_diperoleh, status_hasil) VALUES
(25, 21, 1, 1.0, 1.0, 'MENANG'),   (25, 25, 2, 0.0, 0.0, 'KALAH'),
(26, 22, 1, 1.0, 1.0, 'MENANG'),   (26, 26, 2, 0.0, 0.0, 'KALAH'),
(27, 23, 1, 0.5, 0.5, 'SERI'),     (27, 27, 2, 0.5, 0.5, 'SERI'),
(28, 24, 1, 0.0, 0.0, 'KALAH'),    (28, 28, 2, 1.0, 1.0, 'MENANG'),
(29, 22, 1, 0.0, 0.0, 'MENUNGGU'), (29, 21, 2, 0.0, 0.0, 'MENUNGGU'),
(30, 28, 1, 0.0, 0.0, 'MENUNGGU'), (30, 23, 2, 0.0, 0.0, 'MENUNGGU'),
(31, 27, 1, 0.0, 0.0, 'MENUNGGU'), (31, 24, 2, 0.0, 0.0, 'MENUNGGU'),
(32, 25, 1, 0.0, 0.0, 'MENUNGGU'), (32, 26, 2, 0.0, 0.0, 'MENUNGGU');

-- Turnamen 6: Catur Timed Arena 90m Showcase (ID fase 45)
INSERT INTO pertandingan (id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan, jadwal_waktu, status_match, catatan_hasil) VALUES
(33, 6, 45, 'ARN-R1-M1', 'Sesi Arena 1', 1, 1, DATE_SUB(NOW(), INTERVAL 40 MINUTE), 'SELESAI', '2 - 0 (Berserk +1)'),
(34, 6, 45, 'ARN-R1-M2', 'Sesi Arena 1', 1, 2, DATE_SUB(NOW(), INTERVAL 40 MINUTE), 'SELESAI', '1 - 1 (Remis)'),
(35, 6, 45, 'ARN-R1-M3', 'Sesi Arena 1', 1, 3, DATE_SUB(NOW(), INTERVAL 40 MINUTE), 'SELESAI', '2 - 0'),
(36, 6, 45, 'ARN-R2-M1', 'Sesi Arena 2', 2, 1, DATE_SUB(NOW(), INTERVAL 20 MINUTE), 'SELESAI', '2 - 0'),
(37, 6, 45, 'ARN-R2-M2', 'Sesi Arena 2', 2, 2, DATE_ADD(NOW(), INTERVAL 15 MINUTE), 'SIAP',    NULL);

INSERT INTO hasil_peserta_match (pertandingan_id, peserta_id, slot_ke, skor_utama, poin_diperoleh, is_berserk, status_hasil) VALUES
(33, 37, 1, 1.0, 3.0, 1, 'MENANG'), (33, 40, 2, 0.0, 0.0, 0, 'KALAH'),
(34, 38, 1, 0.5, 1.0, 0, 'SERI'),   (34, 41, 2, 0.5, 1.0, 0, 'SERI'),
(35, 39, 1, 1.0, 2.0, 0, 'MENANG'), (35, 42, 2, 0.0, 0.0, 0, 'KALAH'),
(36, 37, 1, 1.0, 2.0, 0, 'MENANG'), (36, 39, 2, 0.0, 0.0, 0, 'KALAH'),
(37, 38, 1, 0.0, 0.0, 0, 'MENUNGGU'), (37, 42, 2, 0.0, 0.0, 0, 'MENUNGGU');

SET FOREIGN_KEY_CHECKS = 1;
