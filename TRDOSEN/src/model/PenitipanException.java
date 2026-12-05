package model;

/** Exception buatan sendiri: dilempar saat aturan penitipan dilanggar (kapasitas penuh, vaksin kosong, dll). */
public class PenitipanException extends Exception {
    public PenitipanException(String pesan) {
        super(pesan);
    }
}
