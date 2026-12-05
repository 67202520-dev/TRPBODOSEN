package model;

public class AnjingKecil extends Hewan {
    public AnjingKecil(String nama, String ras, String jk, int usiaBulan, double beratKg,
              String alergi, String warna, boolean sehat, boolean vaksin, boolean cacing) {
        super(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
    }

    @Override
    public int hitungTarifDasar() {
        return 70000;
    }

    @Override
    public String getUkuranKandang() {
        return "Kecil";
    }

    @Override
    public int getTarifPerMalam() {
        return 60000;
    }

    @Override
    public String getTipe() {
        return "ANJING_KECIL";
    }
}
