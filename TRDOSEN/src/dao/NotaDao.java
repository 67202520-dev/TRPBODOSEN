
package dao;

import config.Koneksi;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class NotaDao {

    // =====================================================
    // MENAMPILKAN DATA NOTA
    // =====================================================
    public void tampilkanDataNota() {

        String sql = "SELECT n.*, h.nama AS nama_hewan, "
                + "p.nama AS nama_pemilik "
                + "FROM nota n "
                + "JOIN hewan h ON n.id_hewan = h.id "
                + "JOIN pemilik p ON n.id_pemilik = p.id "
                + "ORDER BY n.id";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                System.out.println("ID Nota: " + rs.getInt("id"));
                System.out.println("Nomor: " + rs.getString("nomor"));
                System.out.println("Nama Hewan: " + rs.getString("nama_hewan"));
                System.out.println("Nama Pemilik: " + rs.getString("nama_pemilik"));
                System.out.println("Tanggal Masuk: " + rs.getTimestamp("tanggal_masuk"));
                System.out.println("Jumlah Hari: " + rs.getInt("jumlah_hari"));
                System.out.println("Lunas: " + rs.getBoolean("lunas"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("-----------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan nota: " + e.getMessage());
        }
    }

    // =====================================================
    // MENYIMPAN LAYANAN TAMBAHAN
    // =====================================================
    private void simpanLayanan(
            Connection conn,
            int idNota,
            List<LayananTambahan> daftarLayanan)
            throws SQLException {

        String sql = "INSERT INTO layanan_nota "
                + "(id_nota, jenis, detail) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (LayananTambahan layanan : daftarLayanan) {

                ps.setInt(1, idNota);
                ps.setString(2, layanan.getJenis());
                ps.setString(3, layanan.getDetail());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // =====================================================
    // MENYIMPAN NOTA BARU
    // =====================================================
    public boolean simpan(Nota nota) {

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

            try (PreparedStatement ps = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, nota.getNomor());
                ps.setInt(2, nota.getHewan().getId());
                ps.setInt(3, nota.getPemilik().getId());
                ps.setTimestamp(4,
                        Timestamp.valueOf(nota.getTanggalMasuk()));
                ps.setInt(5, nota.getJumlahHari());
                ps.setBoolean(6, nota.isGroomingStandar());
                ps.setString(7, nota.getGunting());
                ps.setInt(8, nota.getBiayaKusut());
                ps.setInt(9, nota.getBiayaDokter());
                ps.setInt(10, nota.getHariTambahan());
                ps.setBoolean(11, nota.isFormulirHilang());
                ps.setBoolean(12, nota.isSudahCekHewan());
                ps.setBoolean(13, nota.isLunas());
                ps.setString(14, nota.getStatus());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        nota.setId(keys.getInt(1));
                    }
                }
            }

            simpanLayanan(conn, nota.getId(), nota.getLayanan());

            conn.commit();

            System.out.println("Nota berhasil disimpan.");
            return true;

        } catch (SQLException e) {

            rollback(conn);
            System.out.println(
                    "Gagal menyimpan nota: " + e.getMessage());
            return false;

        } finally {
            tutupKoneksi(conn);
        }
    }

    // =====================================================
    // MEMPERBARUI NOTA
    // =====================================================
    public boolean perbarui(Nota nota) {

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
                ps.setTimestamp(3,
                        Timestamp.valueOf(nota.getTanggalMasuk()));
                ps.setInt(4, nota.getJumlahHari());
                ps.setBoolean(5, nota.isGroomingStandar());
                ps.setString(6, nota.getGunting());
                ps.setInt(7, nota.getBiayaKusut());
                ps.setInt(8, nota.getBiayaDokter());
                ps.setInt(9, nota.getHariTambahan());
                ps.setBoolean(10, nota.isFormulirHilang());
                ps.setBoolean(11, nota.isSudahCekHewan());
                ps.setBoolean(12, nota.isLunas());
                ps.setString(13, nota.getStatus());
                ps.setInt(14, nota.getId());

                int hasil = ps.executeUpdate();

                if (hasil == 0) {
                    conn.rollback();
                    System.out.println("Nota tidak ditemukan.");
                    return false;
                }
            }

            // Hapus layanan lama
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM layanan_nota WHERE id_nota=?")) {

                ps.setInt(1, nota.getId());
                ps.executeUpdate();
            }

            // Simpan layanan terbaru
            simpanLayanan(conn, nota.getId(), nota.getLayanan());

            conn.commit();

            System.out.println("Nota berhasil diperbarui.");
            return true;

        } catch (SQLException e) {

            rollback(conn);
            System.out.println(
                    "Gagal memperbarui nota: " + e.getMessage());
            return false;

        } finally {
            tutupKoneksi(conn);
        }
    }

    // =====================================================
    // MENGHAPUS NOTA BERDASARKAN ID
    // =====================================================
    public boolean hapusById(int id) {

        String sqlLayanan =
                "DELETE FROM layanan_nota WHERE id_nota=?";

        String sqlNota =
                "DELETE FROM nota WHERE id=?";

        Connection conn = null;

        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps =
                    conn.prepareStatement(sqlLayanan)) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }

            int hasil;

            try (PreparedStatement ps =
                    conn.prepareStatement(sqlNota)) {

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
            System.out.println(
                    "Gagal menghapus nota: " + e.getMessage());
            return false;

        } finally {
            tutupKoneksi(conn);
        }
    }

    // =====================================================
    // MENGAMBIL LAYANAN TAMBAHAN
    // =====================================================
    private void ambilLayanan(Connection conn, Nota nota)
            throws SQLException, PenitipanException {

        String sql = "SELECT jenis, detail FROM layanan_nota "
                + "WHERE id_nota = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nota.getId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String jenis = rs.getString("jenis");
                    String detail = rs.getString("detail");

                    LayananTambahan layanan;

                    if ("MEDICATED".equals(jenis)) {

                        layanan = new Medicated(
                                detail, nota.getHewan());

                    } else if ("WHITENING".equals(jenis)) {

                        layanan = new Whitening(nota.getHewan());

                    } else {
                        throw new PenitipanException(
                                "Jenis layanan tidak dikenal: " + jenis);
                    }

                    nota.tambahLayanan(layanan);
                }
            }
        }
    }

    // =====================================================
    // MENGAMBIL SEMUA NOTA BESERTA DETAIL
    // =====================================================
    public List<Nota> ambilSemua() {

        List<Nota> daftarNota = new ArrayList<>();

        String sql = "SELECT * FROM nota ORDER BY id";

        HewanDao hewanDao = new HewanDao();
        PemilikDao pemilikDao = new PemilikDao();

        int nomorTerbesar = 0;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Hewan hewan =
                        hewanDao.cariById(rs.getInt("id_hewan"));

                Pemilik pemilik =
                        pemilikDao.cariById(rs.getInt("id_pemilik"));

                if (hewan == null || pemilik == null) {
                    continue;
                }

                Timestamp waktu = rs.getTimestamp("tanggal_masuk");

                if (waktu == null) {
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
                nota.setGroomingStandar(
                        rs.getBoolean("grooming_standar"));
                nota.setGunting(rs.getString("gunting"));
                nota.setBiayaKusut(rs.getInt("biaya_kusut"));
                nota.setBiayaDokter(rs.getInt("biaya_dokter"));
                nota.setHariTambahan(rs.getInt("hari_tambahan"));
                nota.setFormulirHilang(
                        rs.getBoolean("formulir_hilang"));
                nota.setSudahCekHewan(
                        rs.getBoolean("sudah_cek_hewan"));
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

            System.out.println(
                    "Gagal mengambil daftar nota: " + e.getMessage());
        }

        return daftarNota;
    }

    // =====================================================
    // ROLLBACK TRANSAKSI
    // =====================================================
    private void rollback(Connection conn) {

        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                System.out.println(
                        "Gagal rollback: " + e.getMessage());
            }
        }
    }

    // =====================================================
    // MENUTUP KONEKSI
    // =====================================================
    private void tutupKoneksi(Connection conn) {

        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.out.println(
                        "Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    // =====================================================
    // PENGUJIAN SIMPAN NOTA
    // =====================================================
   
public static void main(String[] args) {

    NotaDao dao = new NotaDao();
    HewanDao hewanDao = new HewanDao();
    PemilikDao pemilikDao = new PemilikDao();

    try {

        System.out.println("===== UJI SIMPAN NOTA =====");

        // Ambil semua nota untuk memperbarui penghitung nomor
        dao.ambilSemua();

        // Ambil data hewan dan pemilik
        Hewan hewan = hewanDao.cariById(1);
        Pemilik pemilik = pemilikDao.cariById(1);

        if (hewan == null || pemilik == null) {
            System.out.println(
                    "Data hewan atau pemilik tidak ditemukan.");
            return;
        }

        // Buat nota baru dengan nomor berikutnya
        Nota notaBaru = new Nota(
                hewan,
                pemilik,
                LocalDateTime.of(2026, 12, 7, 10, 0),
                2
        );

        notaBaru.setGroomingStandar(true);
        notaBaru.setGunting("PENDEK");

        boolean berhasil = dao.simpan(notaBaru);

        if (berhasil) {
            System.out.println("PENYIMPANAN BERHASIL!");
            System.out.println("ID Nota: " + notaBaru.getId());
            System.out.println("Nomor Nota: " + notaBaru.getNomor());
            System.out.println("Nama Hewan: " + hewan.getNama());
            System.out.println("Nama Pemilik: " + pemilik.getNama());
            System.out.println("Total Biaya: " + notaBaru.hitungBiaya());
        } else {
            System.out.println("PENYIMPANAN GAGAL!");
        }

    } catch (PenitipanException e) {
        System.out.println("Kesalahan: " + e.getMessage());
    }
}
}

