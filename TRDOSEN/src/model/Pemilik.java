package model;

/** Data pemilik (F17). */
public class Pemilik {
    private int id;
    private String nama;
    private String noIdentitas;
    private String noHp;
    private String alamat;

    public Pemilik(String nama, String noIdentitas, String noHp, String alamat) {
        this.nama = nama == null ? "" : nama.trim();
        this.noIdentitas = noIdentitas == null ? "" : noIdentitas.trim();
        this.noHp = noHp == null ? "" : noHp.trim();
        this.alamat = alamat == null ? "" : alamat.trim();
    }

    /** Aturan 16: semua isian wajib lengkap, nomor hanya berisi angka. */
    public void validasi() throws PenitipanException {
        if (nama.isEmpty()) {
            throw new PenitipanException("Nama pemilik belum diisi.");
        }
        if (noIdentitas.isEmpty()) {
            throw new PenitipanException("Nomor identitas pemilik belum diisi.");
        }
        if (!noIdentitas.matches("\\d{8,20}")) {
            throw new PenitipanException("Nomor identitas hanya boleh berisi angka (8 sampai 20 digit).");
        }
        String hp = noHp.replaceAll("[\\s\\-+]", "");
        if (hp.isEmpty()) {
            throw new PenitipanException("Nomor HP pemilik belum diisi.");
        }
        if (!hp.matches("\\d{9,15}")) {
            throw new PenitipanException("Nomor HP hanya boleh berisi angka (9 sampai 15 digit).");
        }
        if (alamat.isEmpty()) {
            throw new PenitipanException("Alamat pemilik di Salatiga belum diisi.");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public String getNoIdentitas() { return noIdentitas; }
    public String getNoHp() { return noHp; }
    public String getAlamat() { return alamat; }
}
