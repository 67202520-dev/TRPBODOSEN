
package dao;

import config.Koneksi;
import model.Pemilik;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PemilikDao {

    // Menampilkan seluruh data pemilik
    public void tampilkanDataPemilik() {

        String sql = "SELECT * FROM pemilik";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Nama: " + rs.getString("nama"));
                System.out.println("No Identitas: " + rs.getString("no_identitas"));
                System.out.println("No HP: " + rs.getString("no_hp"));
                System.out.println("Alamat: " + rs.getString("alamat"));
                System.out.println("--------------------");
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data pemilik: "
                    + e.getMessage());
        }
    }

    // Mencari pemilik berdasarkan ID
    public Pemilik cariById(int id) {

        String sql = "SELECT * FROM pemilik WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Pemilik pemilik = new Pemilik(
                            rs.getString("nama"),
                            rs.getString("no_identitas"),
                            rs.getString("no_hp"),
                            rs.getString("alamat")
                    );

                    pemilik.setId(rs.getInt("id"));

                    return pemilik;
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari pemilik: "
                    + e.getMessage());
        }

        return null;
    }

    // Pengujian PemilikDao
    public static void main(String[] args) {

        PemilikDao dao = new PemilikDao();

        dao.tampilkanDataPemilik();

        // Contoh mencari pemilik dengan ID 1
        Pemilik pemilik = dao.cariById(1);

        if (pemilik != null) {
            System.out.println("\nHasil pencarian:");
            System.out.println("ID: " + pemilik.getId());
            System.out.println("Nama: " + pemilik.getNama());
            System.out.println("No Identitas: " + pemilik.getNoIdentitas());
            System.out.println("No HP: " + pemilik.getNoHp());
            System.out.println("Alamat: " + pemilik.getAlamat());
        } else {
            System.out.println("\nPemilik tidak ditemukan.");
        }
    }
}
