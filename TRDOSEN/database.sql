-- ============================================================
-- database.sql : Grazia Grooming & Pet Shop, Salatiga
-- Tugas Rancang PBO (TC613A), Kelompok 8
-- Dibuat oleh: Dianita Kurnia Esti (672025191)
-- Cara pakai : mysql -u root -p < database.sql
-- ============================================================

DROP DATABASE IF EXISTS grazia_penitipan;
CREATE DATABASE grazia_penitipan CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grazia_penitipan;

-- ---------- pemilik (class Pemilik, F17) ----------
CREATE TABLE pemilik (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    no_identitas  VARCHAR(20)  NOT NULL UNIQUE,
    no_hp         VARCHAR(20)  NOT NULL,
    alamat        VARCHAR(255) NOT NULL
);

-- ---------- hewan (class Hewan dan 4 turunannya, F1) ----------
-- kolom tipe = Hewan.getTipe(), dipakai Hewan.buat() untuk membuat objek yang benar
CREATE TABLE hewan (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_pemilik       INT NOT NULL,
    tipe             ENUM('ANJING_KECIL','ANJING_SEDANG','ANJING_BESAR','KUCING') NOT NULL,
    nama             VARCHAR(100) NOT NULL,
    ras              VARCHAR(100) NOT NULL,
    jenis_kelamin    ENUM('JANTAN','BETINA') NOT NULL,
    usia_bulan       INT NOT NULL,
    berat_kg         DECIMAL(5,2) NOT NULL,
    alergi           VARCHAR(255) NOT NULL DEFAULT '-',
    warna_bulu       VARCHAR(50)  NOT NULL DEFAULT '',
    sehat            BOOLEAN NOT NULL DEFAULT FALSE,
    bukti_vaksin     BOOLEAN NOT NULL DEFAULT FALSE,
    bukti_obat_cacing BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_hewan_pemilik FOREIGN KEY (id_pemilik) REFERENCES pemilik(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_hewan_usia  CHECK (usia_bulan >= 0),
    CONSTRAINT ck_hewan_berat CHECK (berat_kg > 0)
);

-- ---------- nota (class Nota, dipakai NotaDao) ----------
CREATE TABLE nota (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    nomor             VARCHAR(20) NOT NULL UNIQUE,          -- PNT-0001, dst
    id_hewan          INT NOT NULL,
    id_pemilik        INT NOT NULL,
    tanggal_masuk     DATETIME NOT NULL,
    jumlah_hari       INT NOT NULL,
    grooming_standar  BOOLEAN NOT NULL DEFAULT FALSE,
    gunting           ENUM('TIDAK','PENDEK','GUNDUL') NOT NULL DEFAULT 'TIDAK',
    biaya_kusut       INT NOT NULL DEFAULT 0,
    biaya_dokter      INT NOT NULL DEFAULT 0,
    hari_tambahan     INT NOT NULL DEFAULT 0,
    formulir_hilang   BOOLEAN NOT NULL DEFAULT FALSE,
    sudah_cek_hewan   BOOLEAN NOT NULL DEFAULT FALSE,
    lunas             BOOLEAN NOT NULL DEFAULT FALSE,
    status            ENUM('AKTIF','SELESAI','DIBATALKAN') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_nota_hewan   FOREIGN KEY (id_hewan)   REFERENCES hewan(id),
    CONSTRAINT fk_nota_pemilik FOREIGN KEY (id_pemilik) REFERENCES pemilik(id),
    CONSTRAINT ck_nota_hari CHECK (jumlah_hari >= 1)
);

-- ---------- layanan_nota (class LayananTambahan: Medicated / Whitening) ----------
CREATE TABLE layanan_nota (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    id_nota  INT NOT NULL,
    jenis    ENUM('MEDICATED','WHITENING') NOT NULL,        -- LayananTambahan.getJenis()
    detail   VARCHAR(20) NOT NULL DEFAULT '',               -- KUTU / JAMUR / KUTU_JAMUR untuk medicated
    CONSTRAINT fk_layanan_nota FOREIGN KEY (id_nota) REFERENCES nota(id) ON DELETE CASCADE
);

-- ============================================================
-- DATA CONTOH
-- ============================================================
INSERT INTO pemilik (nama, no_identitas, no_hp, alamat) VALUES
('Budi Santoso',   '3373010101900001', '081234567890', 'Jl. Diponegoro 12, Salatiga'),
('Siti Rahmawati', '3373015505920002', '085712345678', 'Jl. Osamaliki 5, Salatiga'),
('Yohanes Putra',  '3373012002950003', '081398765432', 'Jl. Kartini 21, Salatiga'),
('Maria Anggraeni','3373014403980004', '082111223344', 'Jl. Sukowati 8, Salatiga'),
('Rudi Hartono',   '3373011207850005', '087755667788', 'Jl. Jenderal Sudirman 30, Salatiga');

INSERT INTO hewan (id_pemilik, tipe, nama, ras, jenis_kelamin, usia_bulan, berat_kg, alergi, warna_bulu, sehat, bukti_vaksin, bukti_obat_cacing) VALUES
(1, 'ANJING_KECIL',  'Momo',  'Pomeranian',       'JANTAN', 18, 3.20,  '-',         'Putih',  TRUE, TRUE, TRUE),
(1, 'KUCING',        'Luna',  'Persia',           'BETINA', 24, 4.10,  'Seafood',   'Abu-abu',TRUE, TRUE, FALSE),
(2, 'ANJING_BESAR',  'Bruno', 'Golden Retriever', 'JANTAN', 30, 28.50, '-',         'Emas',   TRUE, TRUE, TRUE),
(2, 'ANJING_SEDANG', 'Coco',  'Beagle',           'BETINA', 14, 10.00, 'Ayam',      'Cokelat',TRUE, TRUE, TRUE),
(3, 'ANJING_BESAR',  'Snow',  'Samoyed',          'JANTAN', 20, 24.00, '-',         'Putih',  TRUE, TRUE, TRUE),
(3, 'ANJING_KECIL',  'Mimi',  'Poodle',           'BETINA',  4, 2.50,  '-',         'Putih',  TRUE, TRUE, TRUE),
(4, 'KUCING',        'Tom',   'Kampung',          'JANTAN', 10, 3.80,  '-',         'Oranye', TRUE, TRUE, FALSE),
(5, 'ANJING_SEDANG', 'Rocky', 'Corgi',            'JANTAN', 36, 12.00, 'Susu',      'Cokelat',TRUE, TRUE, TRUE);

-- Nota contoh (jam masuk 09:00 sampai 17:00). Nota 1 dan 2 masih AKTIF, nota 3 SELESAI.
INSERT INTO nota (nomor, id_hewan, id_pemilik, tanggal_masuk, jumlah_hari, grooming_standar, gunting,
                  biaya_kusut, biaya_dokter, hari_tambahan, formulir_hilang, sudah_cek_hewan, lunas, status) VALUES
('PNT-0001', 1, 1, '2026-12-01 10:00:00', 3, TRUE,  'PENDEK', 0, 0, 0, FALSE, TRUE,  FALSE, 'AKTIF'),
('PNT-0002', 3, 2, '2026-12-04 09:30:00', 7, TRUE,  'TIDAK',  0, 0, 0, FALSE, FALSE, FALSE, 'AKTIF'),
('PNT-0003', 7, 4, '2026-11-20 14:00:00', 2, FALSE, 'TIDAK',  0, 0, 0, FALSE, TRUE,  TRUE,  'SELESAI');

INSERT INTO layanan_nota (id_nota, jenis, detail) VALUES
(1, 'WHITENING', ''),
(2, 'MEDICATED', 'KUTU_JAMUR');
