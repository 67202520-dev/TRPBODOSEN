package model;

/** Perawatan medicated (F13): biaya tetap menurut jenis obat. Puppies >1kg obat kutu+jamur Rp25.000. */
public class Medicated extends LayananTambahan {
    private final String obat; // KUTU, JAMUR, KUTU_JAMUR
    private final boolean puppy;

    public Medicated(String obat, Hewan hewan) throws PenitipanException {
        super("Medicated " + obat.toLowerCase().replace('_', ' '));
        if (!obat.equals("KUTU") && !obat.equals("JAMUR") && !obat.equals("KUTU_JAMUR")) {
            throw new PenitipanException("Jenis obat medicated tidak dikenal: " + obat);
        }
        this.obat = obat;
        this.puppy = hewan.isPuppy();
    }

    @Override
    public int hitungBiaya() {
        switch (obat) {
            case "KUTU":
                return 20000;
            case "JAMUR":
                return 30000;
            default:
                return puppy ? 25000 : 40000;
        }
    }

    @Override
    public String getJenis() {
        return "MEDICATED";
    }

    @Override
    public String getDetail() {
        return obat;
    }
}
