package model;

import java.util.ArrayList;
import java.util.List;

/** Mengelola daftar nota penitipan dan kapasitas 20 (F9). */
public class Penitipan {
    public static final int KAPASITAS = 20;

    private final List<Nota> daftar = new ArrayList<>();

    public void muat(List<Nota> hasil) {
        daftar.clear();
        daftar.addAll(hasil);
    }

    public int jumlahAktif() {
        int n = 0;
        for (Nota nota : daftar) {
            if (nota.getStatus().equals(Nota.AKTIF)) {
                n++;
            }
        }
        return n;
    }

    public boolean isPenuh() {
        return jumlahAktif() >= KAPASITAS;
    }

    /** Aturan 13: jika penuh, pendaftaran ditolak. */
    public void periksaKapasitas() throws PenitipanException {
        if (isPenuh()) {
            throw new PenitipanException("Penitipan penuh (" + KAPASITAS + " hewan). Hewan tidak dapat diterima.");
        }
    }

    public Nota cari(String nomor) {
        for (Nota nota : daftar) {
            if (nota.getNomor().equals(nomor)) {
                return nota;
            }
        }
        return null;
    }

    public List<Nota> getDaftar() {
        return daftar;
    }
}
