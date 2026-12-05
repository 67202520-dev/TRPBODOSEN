package model;

public class AnjingBesar extends Hewan {
    public AnjingBesar(String nama, String ras, String jk, int usiaBulan, double beratKg,
              String alergi, String warna, boolean sehat, boolean vaksin, boolean cacing) {
        super(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
    }

    @Override
    public int hitungTarifDasar() {
        return 175000;
    }

    @Override
    public String getUkuranKandang() {
        return "Besar";
    }

    @Override
    public int getTarifPerMalam() {
        return 110000;
    }

    @Override
    public String getTipe() {
        return "ANJING_BESAR";
    }
}
