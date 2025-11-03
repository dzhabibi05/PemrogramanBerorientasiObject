package view;

import model.Database;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DaftarKamarFrame extends JFrame {
    private JTextArea areaKamar;
    private static DaftarKamarFrame instance;

    public DaftarKamarFrame() {
        setTitle("Daftar Kamar Hotel");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        //Set fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("Daftar Kamar Hotel", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        
        JPanel header = new JPanel();
        header.setBackground(new Color(13, 27, 42)); // Biru Navy
        header.setPreferredSize(new Dimension(getWidth(), 70));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // Panel wrapper untuk center content
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);
        
        // Text area dengan ukuran tetap
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setPreferredSize(new Dimension(500, 300));
        contentPanel.setMaximumSize(new Dimension(500, 300));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        areaKamar = new JTextArea();
        areaKamar.setEditable(false);
        areaKamar.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaKamar.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scroll = new JScrollPane(areaKamar);
        scroll.setPreferredSize(new Dimension(480, 280));
        contentPanel.add(scroll, BorderLayout.CENTER);
        
        wrapper.add(contentPanel);
        add(wrapper, BorderLayout.CENTER);

        //Tombol Kembali ke Menu di bagian bawah
        JButton btnKembali = new JButton("Kembali ke Menu");
        btnKembali.setBackground(new Color(45, 55, 72)); // Abu-abu Gelap
        btnKembali.setForeground(Color.WHITE);
        btnKembali.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnKembali.setFocusPainted(false);
        btnKembali.setPreferredSize(new Dimension(300, 50));
        btnKembali.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(236, 240, 241));
        bottomPanel.setPreferredSize(new Dimension(getWidth(), 80));
        bottomPanel.add(btnKembali);
        add(bottomPanel, BorderLayout.SOUTH);

        loadKamar();
        instance = this;
    }

    //Menampilkan daftar kamar dan statusnya
    public void loadKamar() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT id_kamar, nomor, tipe, harga, jumlah_tersedia, jumlah_total FROM kamar";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            areaKamar.setText("=== DAFTAR KAMAR ===\n\n");
            while (rs.next()) {
                String nomor = rs.getString("nomor");
                String tipe = rs.getString("tipe");
                double harga = rs.getDouble("harga");
                int jumlahTersedia = rs.getInt("jumlah_tersedia");
                int jumlahTotal = rs.getInt("jumlah_total");

                String status = jumlahTersedia > 0 ?
                    "Tersedia: " + jumlahTersedia + "/" + jumlahTotal :
                    "Penuh (0/" + jumlahTotal + ")";

                areaKamar.append(
                        String.format("Kamar %s (%s) - Rp%.0f [%s]\n",
                                nomor, tipe, harga, status)
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Gagal memuat kamar: " + e.getMessage());
        }
    }

    //Dipanggil ketika data kamar berubah
    public static void refreshKamar() {
        if (instance != null) {
            instance.loadKamar();
        }
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            instance = this;
            loadKamar();
        }
    }
}
