package model;

public class Kucing extends Hewan {
    public Kucing(String nama, String ras, String jk, int usiaBulan, double beratKg,
              String alergi, String warna, boolean sehat, boolean vaksin, boolean cacing) {
        super(nama, ras, jk, usiaBulan, beratKg, alergi, warna, sehat, vaksin, cacing);
    }

    @Override
    public int hitungTarifDasar() {
        return 70000;
    }

    @Override
    public String getUkuranKandang() {
        return "Kucing";
    }

    @Override
    public int getTarifPerMalam() {
        return 65000;
    }

    @Override
    public String getTipe() {
        return "KUCING";
    }
}
