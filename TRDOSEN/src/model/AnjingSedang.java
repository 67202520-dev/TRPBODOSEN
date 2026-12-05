package model;

public class AnjingSedang extends Hewan {
    public AnjingSedang(String nama, String ras, String jk, int usiaBulan, double beratKg,
              String alergi, String warna, boolean sehat, boolean vaksin, boolean cacing) {
        super(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
    }

    @Override
    public int hitungTarifDasar() {
        return 90000;
    }

    @Override
    public String getUkuranKandang() {
        return "Sedang";
    }

    @Override
    public int getTarifPerMalam() {
        return 80000;
    }

    @Override
    public String getTipe() {
        return "ANJING_SEDANG";
    }
}
