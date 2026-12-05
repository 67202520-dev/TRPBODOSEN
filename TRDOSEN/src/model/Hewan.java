package model;

/** Class induk (abstract). Turunannya: AnjingKecil, AnjingSedang, AnjingBesar, Kucing (F1, F3, F5). */
public abstract class Hewan {
    private int id;
    private int idPemilik;
    private String nama;
    private String ras;
    private String jenisKelamin;
    private String alergi;
    private String warnaBulu;
    private int usiaBulan;
    private double beratKg;
    private boolean sehat;
    private boolean buktiVaksin;
    private boolean buktiObatCacing;

    public Hewan(String nama, String ras, String jenisKelamin, int usiaBulan, double beratKg,
                 String alergi, String warnaBulu, boolean sehat, boolean buktiVaksin, boolean buktiObatCacing) {
        this.nama = bersih(nama);
        this.ras = bersih(ras);
        this.jenisKelamin = bersih(jenisKelamin).toUpperCase();
        this.usiaBulan = usiaBulan;
        this.beratKg = beratKg;
        this.alergi = bersih(alergi).isEmpty() ? "-" : bersih(alergi);
        this.warnaBulu = bersih(warnaBulu);
        this.sehat = sehat;
        this.buktiVaksin = buktiVaksin;
        this.buktiObatCacing = buktiObatCacing;
    }

    /** Overloading konstruktor: data minimal, sisanya diisi nilai awal. */
    public Hewan(String nama, String ras, String jenisKelamin, int usiaBulan, double beratKg) {
        this(nama, ras, jenisKelamin, usiaBulan, beratKg, "-", "", false, false, false);
    }

    private static String bersih(String s) {
        return s == null ? "" : s.trim();
    }

    /** Tarif grooming standar (sudah termasuk mandi), F3. Wajib diisi tiap turunan. */
    public abstract int hitungTarifDasar();

    /** Ukuran kandang: Kecil, Sedang, Besar, atau Kucing (F5). Wajib diisi tiap turunan. */
    public abstract String getUkuranKandang();

    /** Tarif menginap per malam (F5). */
    public abstract int getTarifPerMalam();

    /** Kode tipe yang disimpan di database. */
    public abstract String getTipe();

    public boolean isAnjing() {
        return getTipe().startsWith("ANJING");
    }

    public boolean isPuppy() {
        return usiaBulan < 6 && beratKg > 1;
    }

    /** Aturan 1 dan 2: data lengkap, hewan sehat, bukti vaksin terisi. */
    public void validasi() throws PenitipanException {
        if (nama.isEmpty()) {
            throw new PenitipanException("Nama hewan belum diisi.");
        }
        if (!jenisKelamin.equals("JANTAN") && !jenisKelamin.equals("BETINA")) {
            throw new PenitipanException("Jenis kelamin hewan harus JANTAN atau BETINA.");
        }
        if (usiaBulan < 0) {
            throw new PenitipanException("Usia hewan tidak boleh minus.");
        }
        if (beratKg <= 0) {
            throw new PenitipanException("Berat hewan harus lebih dari 0 kg.");
        }
        if (!sehat) {
            throw new PenitipanException("Pendaftaran ditolak: hewan harus sehat dan bebas penyakit kulit.");
        }
        if (!buktiVaksin) {
            throw new PenitipanException("Pendaftaran ditolak: bukti vaksin belum diisi.");
        }
        if (isAnjing() && usiaBulan > 2.5 && !buktiObatCacing) {
            throw new PenitipanException("Pendaftaran ditolak: anjing di atas 2,5 bulan wajib sudah diberi obat cacing.");
        }
    }

    /** Pabrik objek: hanya anjing dan kucing yang diterima (F1). Polimorfisme dipakai lewat tipe Hewan. */
    public static Hewan buat(String tipe, String nama, String ras, String jk, int usiaBulan, double beratKg,
                             String alergi, String warna, boolean sehat, boolean vaksin, boolean cacing)
            throws PenitipanException {
        switch (tipe) {
            case "ANJING_KECIL":
                return new AnjingKecil(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
            case "ANJING_SEDANG":
                return new AnjingSedang(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
            case "ANJING_BESAR":
                return new AnjingBesar(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
            case "KUCING":
                return new Kucing(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
            default:
                throw new PenitipanException("Hanya anjing dan kucing yang diterima untuk penitipan.");
        }
    }

    @Override
    public String toString() {
        return nama + " (" + getTipe().replace('_', ' ') + ", " + ras + ")";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPemilik() { return idPemilik; }
    public void setIdPemilik(int idPemilik) { this.idPemilik = idPemilik; }
    public String getNama() { return nama; }
    public String getRas() { return ras; }
    public String getJenisKelamin() { return jenisKelamin; }
    public String getAlergi() { return alergi; }
    public String getWarnaBulu() { return warnaBulu; }
    public int getUsiaBulan() { return usiaBulan; }
    public double getBeratKg() { return beratKg; }
    public boolean isSehat() { return sehat; }
    public boolean isBuktiVaksin() { return buktiVaksin; }
    public boolean isBuktiObatCacing() { return buktiObatCacing; }
}
