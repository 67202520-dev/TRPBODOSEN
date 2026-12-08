package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Hewan;
import model.LayananTambahan;
import model.Medicated;
import model.Nota;
import model.Pemilik;
import model.PenitipanException;
import model.Whitening;

public class NotaDao {

    public void tampilkanDataNota() {
        String sql = "SELECT n.*, h.nama AS nama_hewan, p.nama AS nama_pemilik "
                + "FROM nota n "
                + "JOIN hewan h ON n.id_hewan = h.id "
                + "JOIN pemilik p ON n.id_pemilik = p.id "
                + "ORDER BY n.id";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println("ID Nota      : " + rs.getInt("id"));
                System.out.println("Nomor        : " + rs.getString("nomor"));
                System.out.println("Nama Hewan   : " + rs.getString("nama_hewan"));
                System.out.println("Nama Pemilik : " + rs.getString("nama_pemilik"));
                System.out.println("Tanggal Masuk: " + rs.getTimestamp("tanggal_masuk"));
                System.out.println("Jumlah Hari  : " + rs.getInt("jumlah_hari"));
                System.out.println("Lunas        : " + rs.getBoolean("lunas"));
                System.out.println("Status       : " + rs.getString("status"));
                System.out.println("----------------------------------------");
            }
        } catch (SQLException e) {
            System.err.println("Gagal menampilkan nota: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void simpanLayanan(Connection conn, int idNota, List<LayananTambahan> daftarLayanan)
            throws SQLException {
        if (daftarLayanan == null || daftarLayanan.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO layanan_nota (id_nota, jenis, detail) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (LayananTambahan layanan : daftarLayanan) {
                if (layanan == null) {
                    continue;
                }

                String jenis = layanan.getJenis() == null
                        ? ""
                        : layanan.getJenis().trim().toUpperCase(Locale.ROOT);
                String detail = layanan.getDetail() == null
                        ? ""
                        : layanan.getDetail().trim();

                ps.setInt(1, idNota);
                ps.setString(2, jenis);
                ps.setString(3, "WHITENING".equals(jenis) ? "" : detail);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public boolean simpan(Nota nota) {
        if (nota == null || nota.getHewan() == null || nota.getPemilik() == null
                || nota.getTanggalMasuk() == null) {
            System.err.println("Gagal menyimpan nota: data nota, hewan, pemilik, atau tanggal masuk belum lengkap.");
            return false;
        }

        if (nota.getHewan().getId() <= 0 || nota.getPemilik().getId() <= 0) {
            System.err.println("Gagal menyimpan nota: ID hewan atau ID pemilik tidak valid.");
            return false;
        }

        String sql = "INSERT INTO nota "
                + "(nomor, id_hewan, id_pemilik, tanggal_masuk, "
                + "jumlah_hari, grooming_standar, gunting, "
                + "biaya_kusut, biaya_dokter, hari_tambahan, "
                + "formulir_hilang, sudah_cek_hewan, lunas, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;

        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nota.getNomor());
                ps.setInt(2, nota.getHewan().getId());
                ps.setInt(3, nota.getPemilik().getId());
                ps.setTimestamp(4, Timestamp.valueOf(nota.getTanggalMasuk()));
                ps.setInt(5, nota.getJumlahHari());
                ps.setBoolean(6, nota.isGroomingStandar());
                ps.setString(7, nota.getGunting() == null ? "TIDAK" : nota.getGunting());
                ps.setInt(8, nota.getBiayaKusut());
                ps.setInt(9, nota.getBiayaDokter());
                ps.setInt(10, nota.getHariTambahan());
                ps.setBoolean(11, nota.isFormulirHilang());
                ps.setBoolean(12, nota.isSudahCekHewan());
                ps.setBoolean(13, nota.isLunas());
                ps.setString(14, nota.getStatus() == null ? "AKTIF" : nota.getStatus());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        nota.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("Gagal mendapatkan ID nota baru.");
                    }
                }
            }

            simpanLayanan(conn, nota.getId(), nota.getLayanan());
            conn.commit();
            System.out.println("Nota berhasil disimpan.");
            return true;

        } catch (SQLException e) {
            rollback(conn);
            System.err.println("Gagal menyimpan nota: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            tutupKoneksi(conn);
        }
    }

    public boolean perbarui(Nota nota) {
        if (nota == null || nota.getHewan() == null || nota.getPemilik() == null
                || nota.getTanggalMasuk() == null || nota.getId() <= 0) {
            System.err.println("Gagal memperbarui nota: data nota belum lengkap atau ID tidak valid.");
            return false;
        }

        String sql = "UPDATE nota SET "
                + "id_hewan=?, id_pemilik=?, tanggal_masuk=?, "
                + "jumlah_hari=?, grooming_standar=?, gunting=?, "
                + "biaya_kusut=?, biaya_dokter=?, hari_tambahan=?, "
                + "formulir_hilang=?, sudah_cek_hewan=?, "
                + "lunas=?, status=? "
                + "WHERE id=?";

        Connection conn = null;

        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, nota.getHewan().getId());
                ps.setInt(2, nota.getPemilik().getId());
                ps.setTimestamp(3, Timestamp.valueOf(nota.getTanggalMasuk()));
                ps.setInt(4, nota.getJumlahHari());
                ps.setBoolean(5, nota.isGroomingStandar());
                ps.setString(6, nota.getGunting() == null ? "TIDAK" : nota.getGunting());
                ps.setInt(7, nota.getBiayaKusut());
                ps.setInt(8, nota.getBiayaDokter());
                ps.setInt(9, nota.getHariTambahan());
                ps.setBoolean(10, nota.isFormulirHilang());
                ps.setBoolean(11, nota.isSudahCekHewan());
                ps.setBoolean(12, nota.isLunas());
                ps.setString(13, nota.getStatus() == null ? "AKTIF" : nota.getStatus());
                ps.setInt(14, nota.getId());

                int hasil = ps.executeUpdate();
                if (hasil == 0) {
                    conn.rollback();
                    System.out.println("Nota tidak ditemukan.");
                    return false;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM layanan_nota WHERE id_nota=?")) {
                ps.setInt(1, nota.getId());
                ps.executeUpdate();
            }

            simpanLayanan(conn, nota.getId(), nota.getLayanan());
            conn.commit();
            System.out.println("Nota berhasil diperbarui.");
            return true;

        } catch (SQLException e) {
            rollback(conn);
            System.err.println("Gagal memperbarui nota: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            tutupKoneksi(conn);
        }
    }

    public boolean hapusById(int id) {
        String sqlLayanan = "DELETE FROM layanan_nota WHERE id_nota=?";
        String sqlNota = "DELETE FROM nota WHERE id=?";

        Connection conn = null;

        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlLayanan)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            int hasil;
            try (PreparedStatement ps = conn.prepareStatement(sqlNota)) {
                ps.setInt(1, id);
                hasil = ps.executeUpdate();
            }

            if (hasil == 0) {
                conn.rollback();
                System.out.println("Nota tidak ditemukan.");
                return false;
            }

            conn.commit();
            System.out.println("Nota berhasil dihapus.");
            return true;

        } catch (SQLException e) {
            rollback(conn);
            System.err.println("Gagal menghapus nota: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            tutupKoneksi(conn);
        }
    }

    private void ambilLayanan(Connection conn, Nota nota) throws SQLException, PenitipanException {
        String sql = "SELECT jenis, detail FROM layanan_nota WHERE id_nota = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nota.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String jenis = rs.getString("jenis");
                    String detail = rs.getString("detail");
                    String jenisNormal = jenis == null ? "" : jenis.trim().toUpperCase(Locale.ROOT);

                    LayananTambahan layanan;
                    if ("MEDICATED".equals(jenisNormal)) {
                        layanan = new Medicated(detail, nota.getHewan());
                    } else if ("WHITENING".equals(jenisNormal)) {
                        layanan = new Whitening(nota.getHewan());
                    } else {
                        throw new PenitipanException("Jenis layanan tidak dikenal: " + jenis);
                    }

                    nota.tambahLayanan(layanan);
                }
            }
        }
    }

    public List<Nota> ambilSemua() {
        List<Nota> daftarNota = new ArrayList<>();
        String sql = "SELECT * FROM nota ORDER BY id";
        int nomorTerbesar = 0;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            HewanDao hewanDao = new HewanDao(conn);
            PemilikDao pemilikDao = new PemilikDao(conn);

            while (rs.next()) {
                Hewan hewan = hewanDao.cariById(rs.getInt("id_hewan"));
                Pemilik pemilik = pemilikDao.cariById(rs.getInt("id_pemilik"));
                Timestamp waktu = rs.getTimestamp("tanggal_masuk");

                if (hewan == null || pemilik == null || waktu == null) {
                    continue;
                }

                Nota nota = new Nota(
                        rs.getString("nomor"),
                        hewan,
                        pemilik,
                        waktu.toLocalDateTime(),
                        rs.getInt("jumlah_hari")
                );

                nota.setId(rs.getInt("id"));
                nota.setGroomingStandar(rs.getBoolean("grooming_standar"));
                nota.setGunting(rs.getString("gunting"));
                nota.setBiayaKusut(rs.getInt("biaya_kusut"));
                nota.setBiayaDokter(rs.getInt("biaya_dokter"));
                nota.setHariTambahan(rs.getInt("hari_tambahan"));
                nota.setFormulirHilang(rs.getBoolean("formulir_hilang"));
                nota.setSudahCekHewan(rs.getBoolean("sudah_cek_hewan"));
                nota.setLunas(rs.getBoolean("lunas"));
                nota.setStatus(rs.getString("status"));

                ambilLayanan(conn, nota);
                daftarNota.add(nota);

                nomorTerbesar = Math.max(
                        nomorTerbesar,
                        Nota.nomorDariString(nota.getNomor())
                );
            }

            Nota.setPenghitung(nomorTerbesar);

        } catch (SQLException | PenitipanException e) {
            System.err.println("Gagal mengambil daftar nota: " + e.getMessage());
            e.printStackTrace();
        }

        return daftarNota;
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                System.err.println("Gagal rollback: " + e.getMessage());
            }
        }
    }

    private void tutupKoneksi(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        NotaDao dao = new NotaDao();

        try (Connection conn = Koneksi.getConnection()) {
            HewanDao hewanDao = new HewanDao(conn);
            PemilikDao pemilikDao = new PemilikDao(conn);

            System.out.println("===== UJI AMBIL & SIMPAN NOTA =====");
            dao.ambilSemua();

            Hewan hewan = hewanDao.cariById(1);
            Pemilik pemilik = pemilikDao.cariById(1);

            if (hewan == null || pemilik == null) {
                System.out.println("Data hewan atau pemilik tidak ditemukan.");
                return;
            }

            Nota notaBaru = new Nota(
                    hewan,
                    pemilik,
                    LocalDateTime.of(2026, 12, 8, 10, 0),
                    2
            );

            notaBaru.setGroomingStandar(true);
            notaBaru.setGunting("PENDEK");

            boolean berhasil = dao.simpan(notaBaru);

            if (berhasil) {
                System.out.println("PENYIMPANAN BERHASIL!");
                System.out.println("ID Nota     : " + notaBaru.getId());
                System.out.println("Nomor Nota  : " + notaBaru.getNomor());
                System.out.println("Nama Hewan  : " + hewan.getNama());
                System.out.println("Nama Pemilik: " + pemilik.getNama());
                System.out.println("Total Biaya : " + notaBaru.hitungBiaya());
            } else {
                System.out.println("PENYIMPANAN GAGAL!");
            }

        } catch (SQLException | PenitipanException e) {
            System.err.println("Kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
