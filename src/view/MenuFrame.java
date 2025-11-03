package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MenuFrame extends JFrame {
    public MenuFrame() {
        setTitle("Menu Utama - Reservasi Hotel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ✅ Set fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(false); // Ubah ke true jika ingin tanpa border/title bar

        setLayout(new BorderLayout());

        // Panel atas (judul)
        JLabel lblTitle = new JLabel("Sistem Reservasi Hotel", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(new Color(13, 27, 42)); // Biru Navy
        header.setPreferredSize(new Dimension(getWidth(), 80));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // Panel wrapper untuk center content
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(new Color(236, 240, 241));
        
        // Panel untuk tombol dengan ukuran tetap
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        panel.setBackground(new Color(236, 240, 241));
        panel.setPreferredSize(new Dimension(400, 350));
        panel.setMaximumSize(new Dimension(400, 350));

        JButton btnReservasi = new JButton("Buat Reservasi");
        JButton btnKamar = new JButton("Lihat Daftar Kamar");
        JButton btnTamu = new JButton("Daftar Tamu yang Sudah Memesan");
        JButton btnKeluar = new JButton("Keluar");

        Font f = new Font("Segoe UI", Font.BOLD, 16);
        Dimension btnSize = new Dimension(380, 55);
        
        for (JButton b : new JButton[]{btnReservasi, btnKamar, btnTamu, btnKeluar}) {
            b.setFont(f);
            b.setBackground(new Color(65, 90, 119)); // Biru Tua
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(btnSize);
            b.setPreferredSize(btnSize);
        }

        btnKeluar.setBackground(new Color(27, 38, 59)); // Navy Gelap untuk Keluar

        btnReservasi.addActionListener((ActionEvent e) -> new ReservasiFrame().setVisible(true));
        btnKamar.addActionListener((ActionEvent e) -> new DaftarKamarFrame().setVisible(true));
        btnTamu.addActionListener((ActionEvent e) -> new DaftarTamuFrame().setVisible(true));
        btnKeluar.addActionListener((ActionEvent e) -> dispose());

        panel.add(btnReservasi);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(btnKamar);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(btnTamu);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(btnKeluar);

        wrapper.add(panel);
        add(wrapper, BorderLayout.CENTER);
    }
}
