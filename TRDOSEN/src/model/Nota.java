package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Nota / perjanjian penitipan (F8, F12, F15, F16, F20 sampai F24). */
public class Nota implements DapatDitagih {
    public static final int BIAYA_GUNTING = 150000;
    public static final int DENDA_FORMULIR_HILANG = 50000;
    public static final int HARI_GRATIS_GROOMING = 7;
    public static final LocalTime JAM_BUKA = LocalTime.of(9, 0);
    public static final LocalTime JAM_TUTUP = LocalTime.of(17, 0);
    public static final String AKTIF = "AKTIF";
    public static final String SELESAI = "SELESAI";
    public static final String DIBATALKAN = "DIBATALKAN";

    private static int penghitung = 0;

    private int id;
    private final String nomor;
    private final Hewan hewan;
    private final Pemilik pemilik;
    private final LocalDateTime tanggalMasuk;
    private final int jumlahHari;
    private final List<LayananTambahan> layanan = new ArrayList<>();
    private boolean groomingStandar;
    private String gunting = "TIDAK"; // TIDAK, PENDEK, GUNDUL
    private int biayaKusut;
    private int biayaDokter;
    private int hariTambahan;
    private boolean formulirHilang;
    private boolean sudahCekHewan;
    private boolean lunas;
    private String status = AKTIF;

    /** Nota baru: nomor dibuat otomatis dari penghitung static. */
    public Nota(Hewan hewan, Pemilik pemilik, LocalDateTime masuk, int jumlahHari) throws PenitipanException {
        this(buatNomor(), hewan, pemilik, masuk, jumlahHari);
    }

    /** Nota dengan nomor yang sudah ada (dari database). */
    public Nota(String nomor, Hewan hewan, Pemilik pemilik, LocalDateTime masuk, int jumlahHari)
            throws PenitipanException {
        if (jumlahHari < 1) {
            throw new PenitipanException("Lama penitipan minimal 1 hari.");
        }
        LocalTime jam = masuk.toLocalTime();
        if (jam.isBefore(JAM_BUKA) || jam.isAfter(JAM_TUTUP)) {
            throw new PenitipanException("Jam masuk harus antara 09:00 sampai 17:00 WIB.");
        }
        this.nomor = nomor;
        this.hewan = hewan;
        this.pemilik = pemilik;
        this.tanggalMasuk = masuk;
        this.jumlahHari = jumlahHari;
    }

    private static String buatNomor() {
        penghitung++;
        return String.format("PNT-%04d", penghitung);
    }

    public static void setPenghitung(int nilai) {
        penghitung = nilai;
    }

    public static int nomorDariString(String nomor) {
        try {
            return Integer.parseInt(nomor.substring(nomor.indexOf('-') + 1));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return 0;
        }
    }

    public static String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }

    // ---------- Pengisian ----------
    /** Overloading: tambah satu layanan. */
    public void tambahLayanan(LayananTambahan l) {
        layanan.add(l);
    }

    /** Overloading: tambah banyak layanan sekaligus. */
    public void tambahLayanan(List<LayananTambahan> daftar) {
        layanan.addAll(daftar);
    }

    public void setGunting(String gunting) throws PenitipanException {
        if (!gunting.equals("TIDAK") && !gunting.equals("PENDEK") && !gunting.equals("GUNDUL")) {
            throw new PenitipanException("Pilihan gunting bulu tidak dikenal.");
        }
        this.gunting = gunting;
    }

    public void setBiayaKusut(int biaya) throws PenitipanException {
        if (biaya < 0) {
            throw new PenitipanException("Biaya bulu kusut tidak boleh minus.");
        }
        this.biayaKusut = biaya;
    }

    public void setBiayaDokter(int biaya) throws PenitipanException {
        if (biaya < 0) {
            throw new PenitipanException("Biaya dokter hewan tidak boleh minus.");
        }
        this.biayaDokter = biaya;
    }

    public void setHariTambahan(int hari) throws PenitipanException {
        if (hari < 0) {
            throw new PenitipanException("Tambahan hari tidak boleh minus.");
        }
        this.hariTambahan = hari;
    }

    // ---------- Perhitungan ----------
    public int hitungMenginap() {
        return hewan.getTarifPerMalam() * jumlahHari;
    }

    public int hitungTambahanHari() {
        return hewan.getTarifPerMalam() * hariTambahan;
    }

    /** Penitipan 7 hari mendapat gratis grooming sekali (F8). */
    public boolean isGratisGrooming() {
        return groomingStandar && jumlahHari >= HARI_GRATIS_GROOMING;
    }

    public int hitungGrooming() {
        if (!groomingStandar || isGratisGrooming()) {
            return 0;
        }
        return hewan.hitungTarifDasar();
    }

    public int hitungGunting() {
        return gunting.equals("TIDAK") ? 0 : BIAYA_GUNTING;
    }

    /** Diskon gabungan grooming standar + gunting (F12). Hanya jika grooming standar ditagih. */
    public int hitungDiskon() {
        if (!groomingStandar || isGratisGrooming()) {
            return 0;
        }
        if (gunting.equals("PENDEK")) {
            return 20000;
        }
        return gunting.equals("GUNDUL") ? 50000 : 0;
    }

    public int hitungLayanan() {
        int total = 0;
        for (LayananTambahan l : layanan) {
            total += l.hitungBiaya();
        }
        return total;
    }

    public int hitungDenda() {
        return formulirHilang ? DENDA_FORMULIR_HILANG : 0;
    }

    /** Total tagihan. Makanan tidak ditagih dan tidak ada potongan bila bawa sendiri (F6). */
    @Override
    public int hitungBiaya() {
        return hitungMenginap() + hitungTambahanHari() + hitungGrooming() + hitungGunting() - hitungDiskon()
                + hitungLayanan() + biayaKusut + biayaDokter + hitungDenda();
    }

    @Override
    public String getKeterangan() {
        return "Nota " + nomor;
    }

    public LocalDateTime getTanggalAmbil() {
        return tanggalMasuk.plusDays((long) jumlahHari + hariTambahan);
    }

    /** Aturan 18: tidak diambil dan tidak dibayar 3 hari setelah jatuh tempo. */
    public boolean isTerlantar(LocalDate hariIni) {
        return status.equals(AKTIF) && !lunas && hariIni.isAfter(getTanggalAmbil().toLocalDate().plusDays(3));
    }

    /** Aturan 21: dibatalkan karena penyakit atau kutu, pembayaran tidak dikembalikan. */
    public void batalkan() {
        status = DIBATALKAN;
    }

    public void tandaiDiambil() throws PenitipanException {
        if (!lunas) {
            throw new PenitipanException("Hewan belum bisa diambil: pembayaran belum lunas.");
        }
        status = SELESAI;
    }

    /** Aturan 14: nota hanya bisa dicetak setelah petugas mencentang pengecekan hasil grooming. */
    public String cetakNota() throws PenitipanException {
        if (!sudahCekHewan) {
            throw new PenitipanException("Nota belum bisa dicetak: centang dulu bahwa pemilik sudah mengecek hewannya.");
        }
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("GRAZIA GROOMING & PET SHOP\n");
        sb.append("Perjanjian Penitipan No. ").append(nomor).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("Pemilik   : %s (HP %s)%n", pemilik.getNama(), pemilik.getNoHp()));
        sb.append(String.format("Hewan     : %s%n", hewan));
        sb.append(String.format("Kandang   : %s%n", hewan.getUkuranKandang()));
        sb.append(String.format("Masuk     : %s%n", tanggalMasuk.format(f)));
        sb.append(String.format("Ambil     : %s%n", getTanggalAmbil().format(f)));
        sb.append("------------------------------------------\n");
        baris(sb, "Menginap " + jumlahHari + " hari x " + rupiah(hewan.getTarifPerMalam()), hitungMenginap());
        if (hariTambahan > 0) {
            baris(sb, "Tambahan " + hariTambahan + " hari", hitungTambahanHari());
        }
        if (groomingStandar) {
            baris(sb, isGratisGrooming() ? "Grooming standar (GRATIS, 7 hari)" : "Grooming standar", hitungGrooming());
        }
        if (!gunting.equals("TIDAK")) {
            baris(sb, "Gunting bulu (" + gunting.toLowerCase() + ")", hitungGunting());
        }
        if (hitungDiskon() > 0) {
            baris(sb, "Diskon grooming + gunting", -hitungDiskon());
        }
        for (LayananTambahan l : layanan) {
            baris(sb, l.getKeterangan(), l.hitungBiaya());
        }
        if (biayaKusut > 0) {
            baris(sb, "Bulu kusut / gimbal", biayaKusut);
        }
        if (biayaDokter > 0) {
            baris(sb, "Dokter hewan", biayaDokter);
        }
        if (formulirHilang) {
            baris(sb, "Denda formulir hilang", hitungDenda());
        }
        sb.append("------------------------------------------\n");
        baris(sb, "TOTAL", hitungBiaya());
        sb.append("Pembayaran: ").append(lunas ? "LUNAS" : "BELUM LUNAS").append("\n");
        sb.append("Status    : ").append(status).append("\n");
        sb.append("Hasil grooming sudah dicek pemilik: Ya\n");
        if (formulirHilang) {
            sb.append("Formulir hilang: bukti kepemilikan hewan diperiksa petugas.\n");
        }
        return sb.toString();
    }

    private static void baris(StringBuilder sb, String teks, int nilai) {
        sb.append(String.format("%-30s %12s%n", teks, rupiah(nilai)));
    }

    // ---------- Getter dan setter sederhana ----------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomor() { return nomor; }
    public Hewan getHewan() { return hewan; }
    public Pemilik getPemilik() { return pemilik; }
    public LocalDateTime getTanggalMasuk() { return tanggalMasuk; }
    public int getJumlahHari() { return jumlahHari; }
    public List<LayananTambahan> getLayanan() { return layanan; }
    public boolean isGroomingStandar() { return groomingStandar; }
    public void setGroomingStandar(boolean v) { this.groomingStandar = v; }
    public String getGunting() { return gunting; }
    public int getBiayaKusut() { return biayaKusut; }
    public int getBiayaDokter() { return biayaDokter; }
    public int getHariTambahan() { return hariTambahan; }
    public boolean isFormulirHilang() { return formulirHilang; }
    public void setFormulirHilang(boolean v) { this.formulirHilang = v; }
    public boolean isSudahCekHewan() { return sudahCekHewan; }
    public void setSudahCekHewan(boolean v) { this.sudahCekHewan = v; }
    public boolean isLunas() { return lunas; }
    public void setLunas(boolean v) { this.lunas = v; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
