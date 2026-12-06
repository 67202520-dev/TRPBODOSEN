
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    public static Connection getConnection() {

        Connection connection = null;

        try {
            connection = DriverManager.getConnection(
                Konfigurasi.URL,
                Konfigurasi.USER,
                Konfigurasi.PASSWORD
            );

            System.out.println("Koneksi database berhasil!");

        } catch (SQLException e) {

            System.out.println("Koneksi database gagal: "
                    + e.getMessage());
        }

        return connection;
    }

public static void main(String[] args) {
    Connection conn = getConnection();

    if (conn != null) {
        System.out.println("DATABASE GRAZIA BERHASIL TERHUBUNG!");
    } else {
        System.out.println("DATABASE BELUM TERHUBUNG!");
    }
}


}
