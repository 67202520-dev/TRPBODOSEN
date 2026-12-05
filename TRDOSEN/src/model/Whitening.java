package model;

/** Whitening khusus bulu putih (F14). Tambahan: Samoyed +50.000, minipom/poodle +20.000, puppies >1kg +10.000. */
public class Whitening extends LayananTambahan {
    private final int biaya;

    public Whitening(Hewan hewan) throws PenitipanException {
        super("Whitening");
        if (!hewan.getWarnaBulu().toLowerCase().contains("putih")) {
            throw new PenitipanException("Whitening hanya untuk hewan berbulu putih. Warna bulu hewan ini: "
                    + (hewan.getWarnaBulu().isEmpty() ? "(kosong)" : hewan.getWarnaBulu()) + ".");
        }
        String ras = hewan.getRas().toLowerCase();
        if (ras.contains("samoyed")) {
            biaya = 50000;
        } else if (ras.contains("poodle") || ras.contains("minipom")) {
            biaya = 20000;
        } else if (hewan.isPuppy()) {
            biaya = 10000;
        } else {
            biaya = 0;
        }
    }

    @Override
    public int hitungBiaya() {
        return biaya;
    }

    @Override
    public String getJenis() {
        return "WHITENING";
    }

    @Override
    public String getDetail() {
        return "";
    }
}
