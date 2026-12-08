
package ui;

import dao.NotaDao;
import model.Nota;
import model.LayananTambahan;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

public class HalamanNota extends JFrame {

    private final NotaDao notaDao = new NotaDao();

    private JTextField txtNomor;
    private JTextArea areaNota;
    private JButton btnCari;
    private JButton btnCetak;
    private JButton btnReset;

    private Nota notaAktif;

    private final DateTimeFormatter formatTanggal =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public HalamanNota() {
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void initComponents() {

        setTitle("Nota - Grazia Grooming & Pet Shop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(new Color(245, 247, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 73, 158));
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel(
                "GRAZIA GROOMING & PET SHOP"
        );

        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Arial", Font.BOLD, 28));

        header.add(judul, BorderLayout.WEST);

       
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        pencarian.setBackground(new Color(245, 247, 250));

        JLabel labelCari = new JLabel("Nomor Nota:");

        txtNomor = new JTextField(18);

        btnCari = new JButton("Cari Nota");
        btnCetak = new JButton("Cetak Nota");
        btnReset = new JButton("Reset");

        btnCari.setBackground(new Color(28, 73, 158));
        btnCari.setForeground(Color.WHITE);

        btnCetak.setBackground(new Color(28, 73, 158));
        btnCetak.setForeground(Color.WHITE);

        pencarian.add(labelCari);
        pencarian.add(txtNomor);
        pencarian.add(btnCari);
        pencarian.add(btnCetak);
        pencarian.add(btnReset);

        // PANEL STRUK
        areaNota = new JTextArea();
        areaNota.setEditable(false);
        areaNota.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaNota.setMargin(new Insets(20, 25, 20, 25));
        areaNota.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(areaNota);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.setBackground(new Color(245, 247, 250));
        tengah.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        tengah.add(pencarian, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);

       
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setBackground(new Color(0, 100, 190));
        footer.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel keterangan = new JLabel(
                "Nota Pembayaran - Grazia Grooming & Pet Shop"
        );

        keterangan.setForeground(Color.WHITE);
        footer.add(keterangan);

        utama.add(header, BorderLayout.NORTH);
        utama.add(tengah, BorderLayout.CENTER);
        utama.add(footer, BorderLayout.SOUTH);

        setContentPane(utama);

        btnCari.addActionListener(e -> cariNota());
        btnCetak.addActionListener(e -> cetakNota());
        btnReset.addActionListener(e -> resetNota());

        txtNomor.addActionListener(e -> cariNota());
    }

   
    private void cariNota() {

        String nomor = txtNomor.getText().trim();

        if (nomor.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nomor nota terlebih dahulu!"
            );
            return;
        }

        try {
            List<Nota> daftar = notaDao.ambilSemua();

            notaAktif = null;

            for (Nota n : daftar) {
                if (n.getNomor() != null &&
                    n.getNomor().equalsIgnoreCase(nomor)) {

                    notaAktif = n;
                    break;
                }
            }

            if (notaAktif == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nota tidak ditemukan!"
                );
                areaNota.setText("");
                return;
            }

            tampilkanNota(notaAktif);

        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil nota: " + e.getMessage()
            );
        }
    }

    
    private void tampilkanNota(Nota n) {

        StringBuilder sb = new StringBuilder();

        String garis = "==========================================";

        sb.append("\n");
        sb.append("       GRAZIA GROOMING & PET SHOP\n");
        sb.append("             NOTA PENITIPAN\n");
        sb.append(garis).append("\n");

        sb.append("Nomor Nota    : ")
                .append(n.getNomor()).append("\n");

        sb.append("Tanggal Masuk : ")
                .append(n.getTanggalMasuk().format(formatTanggal))
                .append("\n");

        LocalDateTime tanggalAmbil =
                n.getTanggalMasuk().plusDays(n.getJumlahHari());

        sb.append("Tanggal Ambil : ")
                .append(tanggalAmbil.format(formatTanggal))
                .append("\n");

        sb.append("Lama Penitipan: ")
                .append(n.getJumlahHari())
                .append(" hari\n");

        sb.append(garis).append("\n");

        sb.append("INFORMASI PEMILIK\n");
        sb.append("Nama          : ")
                .append(n.getPemilik().getNama()).append("\n");

        sb.append("No. HP        : ")
                .append(n.getPemilik().getNoHp()).append("\n");

        sb.append("Alamat        : ")
                .append(n.getPemilik().getAlamat()).append("\n");

        sb.append(garis).append("\n");

        sb.append("INFORMASI HEWAN\n");
        sb.append("Nama Hewan    : ")
                .append(n.getHewan().getNama()).append("\n");

        sb.append("Jenis Hewan   : ")
                .append(n.getHewan().getTipe()).append("\n");

        sb.append("Ras           : ")
                .append(n.getHewan().getRas()).append("\n");

        sb.append("Jenis Kelamin : ")
                .append(n.getHewan().getJenisKelamin()).append("\n");

        sb.append(garis).append("\n");

        sb.append("RINCIAN LAYANAN\n");

        sb.append("Grooming Standar : ")
                .append(n.isGroomingStandar() ? "Ya" : "Tidak")
                .append("\n");

        sb.append("Gunting Bulu     : ")
                .append(n.getGunting()).append("\n");

        sb.append("Biaya Bulu Kusut : ")
                .append(rupiah.format(n.getBiayaKusut())).append("\n");

        sb.append("Biaya Dokter     : ")
                .append(rupiah.format(n.getBiayaDokter())).append("\n");

        sb.append("Hari Tambahan    : ")
                .append(n.getHariTambahan()).append(" hari\n");

        for (LayananTambahan layanan : n.getLayanan()) {
            sb.append(layanan.getJenis())
                    .append(" : ")
                    .append(layanan.getDetail())
                    .append("\n");
        }

        sb.append(garis).append("\n");

        sb.append("TOTAL PEMBAYARAN : ")
                .append(rupiah.format(n.hitungBiaya()))
                .append("\n");

        sb.append("STATUS PEMBAYARAN: ")
                .append(n.isLunas() ? "LUNAS" : "BELUM LUNAS")
                .append("\n");

        sb.append("STATUS PENITIPAN : ")
                .append(n.getStatus()).append("\n");

        sb.append(garis).append("\n");

        sb.append("     Terima kasih telah mempercayakan\n");
        sb.append("       hewan kesayangan Anda kepada\n");
        sb.append("       GRAZIA GROOMING & PET SHOP\n");
        sb.append("\n");
        sb.append("==========================================\n");

        areaNota.setText(sb.toString());
        areaNota.setCaretPosition(0);
    }

    // CETAK NOTA
    private void cetakNota() {

        if (notaAktif == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cari nota terlebih dahulu!"
            );
            return;
        }

        try {
            boolean selesai = areaNota.print();

            if (selesai) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nota berhasil dicetak!"
                );
            }

        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencetak nota: " + e.getMessage()
            );
        }
    }

   
    private void resetNota() {
        txtNomor.setText("");
        areaNota.setText("");
        notaAktif = null;
        txtNomor.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HalamanNota().setVisible(true);
        });
    }
}
