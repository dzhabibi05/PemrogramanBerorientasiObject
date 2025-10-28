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
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        areaKamar = new JTextArea();
        areaKamar.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaKamar);
        add(scroll);

        loadKamar();
        instance = this;
    }

    // ✅ Menampilkan daftar kamar dan statusnya
    public void loadKamar() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT nomor, tipe, harga, tersedia FROM kamar ORDER BY id_kamar";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            areaKamar.setText("=== DAFTAR KAMAR ===\n\n");
            while (rs.next()) {
                String nomor = rs.getString("nomor");
                String tipe = rs.getString("tipe");
                double harga = rs.getDouble("harga");
                boolean tersedia = rs.getBoolean("tersedia");

                areaKamar.append(
                        String.format("Kamar %s (%s) - Rp%.0f [%s]\n",
                                nomor, tipe, harga, (tersedia ? "Tersedia" : "Sudah Dipesan"))
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Gagal memuat kamar: " + e.getMessage());
        }
    }

    // ✅ Dipanggil ketika data kamar berubah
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
