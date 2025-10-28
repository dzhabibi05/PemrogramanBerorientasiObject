package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MenuFrame extends JFrame {
    public MenuFrame() {
        setTitle("Menu Utama - Reservasi Hotel");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        panel.setBackground(new Color(236, 240, 241));

        JButton btnReservasi = new JButton("🧾 Buat Reservasi");
        JButton btnKamar = new JButton("🏨 Lihat Daftar Kamar");
        JButton btnTamu = new JButton("👥 Daftar Tamu yang Sudah Memesan");
        JButton btnKeluar = new JButton("🚪 Keluar");

        Font f = new Font("Segoe UI", Font.BOLD, 16);
        for (JButton b : new JButton[]{btnReservasi, btnKamar, btnTamu, btnKeluar}) {
            b.setFont(f);
            b.setBackground(new Color(52, 152, 219));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
        }

        btnReservasi.addActionListener((ActionEvent e) -> new ReservasiFrame().setVisible(true));
        btnKamar.addActionListener((ActionEvent e) -> new DaftarKamarFrame().setVisible(true));
        btnTamu.addActionListener((ActionEvent e) -> new DaftarTamuFrame().setVisible(true));
        btnKeluar.addActionListener((ActionEvent e) -> dispose());

        panel.add(btnReservasi);
        panel.add(btnKamar);
        panel.add(btnTamu);
        panel.add(btnKeluar);

        add(panel);
    }
}
