
package dao;

import config.Koneksi;
import model.Hewan;
import model.PenitipanException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HewanDao {

    // Menampilkan seluruh data hewan
    public void tampilkanDataHewan() {

        String sql = "SELECT * FROM hewan";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("ID Pemilik: " + rs.getInt("id_pemilik"));
                System.out.println("Tipe: " + rs.getString("tipe"));
                System.out.println("Nama: " + rs.getString("nama"));
                System.out.println("Ras: " + rs.getString("ras"));
                System.out.println("Jenis Kelamin: " + rs.getString("jenis_kelamin"));
                System.out.println("Usia: " + rs.getInt("usia_bulan") + " bulan");
                System.out.println("Berat: " + rs.getDouble("berat_kg") + " kg");
                System.out.println("Alergi: " + rs.getString("alergi"));
                System.out.println("Warna Bulu: " + rs.getString("warna_bulu"));
                System.out.println("Sehat: " + rs.getBoolean("sehat"));
                System.out.println("Bukti Vaksin: " + rs.getBoolean("bukti_vaksin"));
                System.out.println("Bukti Obat Cacing: " + rs.getBoolean("bukti_obat_cacing"));
                System.out.println("--------------------");
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data hewan: " + e.getMessage());
        }
    }

    // Mencari satu hewan berdasarkan ID
    public Hewan cariById(int id) {

        String sql = "SELECT * FROM hewan WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Hewan hewan = Hewan.buat(
                        rs.getString("tipe"),
                        rs.getString("nama"),
                        rs.getString("ras"),
                        rs.getString("jenis_kelamin"),
                        rs.getInt("usia_bulan"),
                        rs.getDouble("berat_kg"),
                        rs.getString("alergi"),
                        rs.getString("warna_bulu"),
                        rs.getBoolean("sehat"),
                        rs.getBoolean("bukti_vaksin"),
                        rs.getBoolean("bukti_obat_cacing")
                    );

                    hewan.setId(rs.getInt("id"));
                    hewan.setIdPemilik(rs.getInt("id_pemilik"));

                    return hewan;
                }
            }

        } catch (SQLException | PenitipanException e) {
            System.out.println("Gagal mencari hewan: " + e.getMessage());
        }

        return null;
    }

    // Pengujian HewanDao
    public static void main(String[] args) {

        HewanDao dao = new HewanDao();

        dao.tampilkanDataHewan();

        // Contoh mencari hewan dengan ID 1
        Hewan hewan = dao.cariById(1);

        if (hewan != null) {
            System.out.println("\nHasil pencarian:");
            System.out.println("ID: " + hewan.getId());
            System.out.println("Nama: " + hewan.getNama());
            System.out.println("Tipe: " + hewan.getTipe());
            System.out.println("Ras: " + hewan.getRas());
        } else {
            System.out.println("\nHewan tidak ditemukan.");
        }
    }
}
