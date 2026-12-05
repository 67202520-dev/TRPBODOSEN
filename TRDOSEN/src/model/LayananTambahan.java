package model;

/** Layanan tambahan (abstract), ditagih per sekali perawatan (F7). */
public abstract class LayananTambahan implements DapatDitagih {
    private final String nama;

    protected LayananTambahan(String nama) {
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }

    /** Kode jenis untuk database: MEDICATED atau WHITENING. */
    public abstract String getJenis();

    /** Keterangan tambahan untuk database (jenis obat), boleh kosong. */
    public abstract String getDetail();

    @Override
    public String getKeterangan() {
        return nama;
    }
}
