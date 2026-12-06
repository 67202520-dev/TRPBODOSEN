package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pemilik;
import model.PenitipanException;

public class PemilikDao {
    private static final String KOLOM = "id, nama, no_identitas, no_hp, alamat";
    private final Connection conn;

    public PemilikDao(Connection conn) {
        this.conn = conn;
    }

    public void simpan(Pemilik p) throws SQLException, PenitipanException {
        p.validasi();
        if (cariByNoIdentitas(p.getNoIdentitas()) != null) {
            throw new PenitipanException("Nomor identitas " + p.getNoIdentitas() + " sudah terdaftar.");
        }
        String sql = "INSERT INTO pemilik (nama, no_identitas, no_hp, alamat) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        }
    }

    public void ubah(Pemilik p) throws SQLException, PenitipanException {
        p.validasi();
        Pemilik sama = cariByNoIdentitas(p.getNoIdentitas());
        if (sama != null && sama.getId() != p.getId()) {
            throw new PenitipanException("Nomor identitas " + p.getNoIdentitas() + " dipakai pemilik lain.");
        }
        String sql = "UPDATE pemilik SET nama = ?, no_identitas = ?, no_hp = ?, alamat = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException, PenitipanException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM hewan WHERE id_pemilik = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new PenitipanException("Pemilik tidak bisa dihapus: masih punya hewan terdaftar.");
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pemilik WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Pemilik cariById(int id) throws SQLException {
        return satu("SELECT " + KOLOM + " FROM pemilik WHERE id = ?", String.valueOf(id), true);
    }

    public Pemilik cariByNoIdentitas(String noIdentitas) throws SQLException {
        return satu("SELECT " + KOLOM + " FROM pemilik WHERE no_identitas = ?", noIdentitas, false);
    }

    public List<Pemilik> cariByNama(String kata) throws SQLException {
        return banyak("SELECT " + KOLOM + " FROM pemilik WHERE nama LIKE ? ORDER BY nama", "%" + kata + "%");
    }

    public List<Pemilik> semua() throws SQLException {
        return banyak("SELECT " + KOLOM + " FROM pemilik ORDER BY nama", null);
    }

    private static void isi(PreparedStatement ps, Pemilik p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoIdentitas());
        ps.setString(3, p.getNoHp());
        ps.setString(4, p.getAlamat());
    }

    private static Pemilik dariBaris(ResultSet rs) throws SQLException {
        Pemilik p = new Pemilik(rs.getString("nama"), rs.getString("no_identitas"),
                rs.getString("no_hp"), rs.getString("alamat"));
        p.setId(rs.getInt("id"));
        return p;
    }

    private Pemilik satu(String sql, String param, boolean angka) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (angka) {
                ps.setInt(1, Integer.parseInt(param));
            } else {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    private List<Pemilik> banyak(String sql, String param) throws SQLException {
        List<Pemilik> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        }
        return hasil;
    }
}
