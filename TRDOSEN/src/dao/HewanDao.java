package dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Hewan;
import model.PenitipanException;
 

public class HewanDao {
    private static final String KOLOM = "id, id_pemilik, tipe, nama, ras, jenis_kelamin, usia_bulan, berat_kg, "
            + "alergi, warna_bulu, sehat, bukti_vaksin, bukti_obat_cacing";
    private final Connection conn;
 
    public HewanDao(Connection conn) {
        this.conn = conn;
    }
 
   
    public void simpan(Hewan h, int idPemilik) throws SQLException, PenitipanException {
        h.validasi();
        h.setIdPemilik(idPemilik);
        String sql = "INSERT INTO hewan (id_pemilik, tipe, nama, ras, jenis_kelamin, usia_bulan, berat_kg, "
                + "alergi, warna_bulu, sehat, bukti_vaksin, bukti_obat_cacing) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, h);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    h.setId(kunci.getInt(1));
                }
            }
        }
    }
 
   
    public void ubah(Hewan h) throws SQLException, PenitipanException {
        h.validasi();
        String sql = "UPDATE hewan SET id_pemilik = ?, tipe = ?, nama = ?, ras = ?, jenis_kelamin = ?, "
                + "usia_bulan = ?, berat_kg = ?, alergi = ?, warna_bulu = ?, sehat = ?, bukti_vaksin = ?, "
                + "bukti_obat_cacing = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            isi(ps, h);
            ps.setInt(13, h.getId());
            ps.executeUpdate();
        }
    }
 
    /** Hapus hewan. Ditolak bila masih tercatat di nota. */
    public void hapus(int id) throws SQLException, PenitipanException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM nota WHERE id_hewan = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new PenitipanException("Hewan tidak bisa dihapus: sudah tercatat di nota penitipan.");
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM hewan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
 
    public Hewan cariById(int id) throws SQLException {
        List<Hewan> hasil = banyak("SELECT " + KOLOM + " FROM hewan WHERE id = ?", id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }
 
    public List<Hewan> cariByPemilik(int idPemilik) throws SQLException {
        return banyak("SELECT " + KOLOM + " FROM hewan WHERE id_pemilik = ? ORDER BY nama", idPemilik);
    }
 
    public List<Hewan> semua() throws SQLException {
        return banyak("SELECT " + KOLOM + " FROM hewan ORDER BY nama", null);
    }
 
   
    private static void isi(PreparedStatement ps, Hewan h) throws SQLException {
        ps.setInt(1, h.getIdPemilik());
        ps.setString(2, h.getTipe());
        ps.setString(3, h.getNama());
        ps.setString(4, h.getRas());
        ps.setString(5, h.getJenisKelamin());
        ps.setInt(6, h.getUsiaBulan());
        ps.setDouble(7, h.getBeratKg());
        ps.setString(8, h.getAlergi());
        ps.setString(9, h.getWarnaBulu());
        ps.setBoolean(10, h.isSehat());
        ps.setBoolean(11, h.isBuktiVaksin());
        ps.setBoolean(12, h.isBuktiObatCacing());
    }
 
    private static Hewan dariBaris(ResultSet rs) throws SQLException {
        try {
            Hewan h = Hewan.buat(rs.getString("tipe"), rs.getString("nama"), rs.getString("ras"),
                    rs.getString("jenis_kelamin"), rs.getInt("usia_bulan"), rs.getDouble("berat_kg"),
                    rs.getString("alergi"), rs.getString("warna_bulu"), rs.getBoolean("sehat"),
                    rs.getBoolean("bukti_vaksin"), rs.getBoolean("bukti_obat_cacing"));
            h.setId(rs.getInt("id"));
            h.setIdPemilik(rs.getInt("id_pemilik"));
            return h;
        } catch (PenitipanException e) {
            throw new SQLException("Data hewan di database tidak valid: " + e.getMessage(), e);
        }
    }
 
    private List<Hewan> banyak(String sql, Integer param) throws SQLException {
        List<Hewan> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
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
 
