package view;

import model.Database;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class DaftarTamuFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;

    public DaftarTamuFrame() {
        setTitle("Daftar Tamu yang Sudah Memesan");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"ID Reservasi", "Nama Tamu", "Nomor HP", "Nomor Kamar", "Lama Menginap", "Total Bayar"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton btnHapus = new JButton("🗑️ Hapus Reservasi Terpilih");
        btnHapus.setBackground(new Color(231, 76, 60));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);

        btnHapus.addActionListener(this::hapusReservasi);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnHapus, BorderLayout.SOUTH);

        add(panel);
        loadData();
    }

    // ✅ Memuat data tamu dan reservasi dari database
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = Database.getConnection()) {
            String sql = """
                SELECT r.id_reservasi, t.nama, t.no_hp, k.nomor, r.lama_menginap, r.total_bayar
                FROM reservasi r
                JOIN tamu t ON r.id_tamu = t.id_tamu
                JOIN kamar k ON r.id_kamar = k.id_kamar
                ORDER BY r.id_reservasi DESC
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id_reservasi"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("nomor"),
                        rs.getInt("lama_menginap"),
                        rs.getDouble("total_bayar")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Gagal memuat data: " + e.getMessage());
        }
    }

    // ✅ Fungsi hapus reservasi + ubah kamar jadi tersedia
    private void hapusReservasi(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi yang ingin dihapus dulu!");
            return;
        }

        int idReservasi = (int) model.getValueAt(selectedRow, 0);
        String nomorKamar = (String) model.getValueAt(selectedRow, 3);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus reservasi ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Database.getConnection()) {
                conn.setAutoCommit(false);

                // 🔹 1. Ambil id_kamar berdasarkan nomor kamar
                PreparedStatement psKamar = conn.prepareStatement("SELECT id_kamar FROM kamar WHERE nomor = ?");
                psKamar.setString(1, nomorKamar);
                ResultSet rsKamar = psKamar.executeQuery();

                int idKamar = 0;
                if (rsKamar.next()) {
                    idKamar = rsKamar.getInt("id_kamar");
                }

                // 🔹 2. Hapus reservasi
                PreparedStatement psDelete = conn.prepareStatement("DELETE FROM reservasi WHERE id_reservasi = ?");
                psDelete.setInt(1, idReservasi);
                psDelete.executeUpdate();

                // 🔹 3. Update status kamar jadi tersedia
                PreparedStatement psUpdate = conn.prepareStatement("UPDATE kamar SET tersedia = TRUE WHERE id_kamar = ?");
                psUpdate.setInt(1, idKamar);
                psUpdate.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "✅ Reservasi berhasil dihapus!");
                loadData();
                DaftarKamarFrame.refreshKamar(); // refresh daftar kamar
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "❌ Gagal menghapus: " + ex.getMessage());
            }
        }
    }
}
