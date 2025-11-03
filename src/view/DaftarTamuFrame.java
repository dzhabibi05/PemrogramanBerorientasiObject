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
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        //Set fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("Daftar Tamu & Reservasi", SwingConstants.CENTER);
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
        
        // Panel konten dengan ukuran tetap
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setPreferredSize(new Dimension(750, 380));
        contentPanel.setMaximumSize(new Dimension(750, 380));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        model = new DefaultTableModel(new String[]{"ID Reservasi", "Nama Tamu", "Nomor HP", "Nomor Kamar", "Lama Menginap", "Total Bayar"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(65, 90, 119)); // Biru Tua
        table.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(720, 300));
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        JButton btnHapus = new JButton("🗑️ Hapus Reservasi Terpilih");
        btnHapus.setBackground(new Color(27, 38, 59)); // Navy Gelap untuk aksi penting
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnHapus.setPreferredSize(new Dimension(720, 40));

        btnHapus.addActionListener(this::hapusReservasi);

        contentPanel.add(btnHapus, BorderLayout.SOUTH);
        
        wrapper.add(contentPanel);
        add(wrapper, BorderLayout.CENTER);

        // Tombol Kembali ke Menu di bagian bawah
        JButton btnKembali = new JButton("⬅Kembali ke Menu");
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

                // 1. Ambil id_kamar berdasarkan nomor kamar
                PreparedStatement psKamar = conn.prepareStatement("SELECT id_kamar FROM kamar WHERE nomor = ?");
                psKamar.setString(1, nomorKamar);
                ResultSet rsKamar = psKamar.executeQuery();

                int idKamar = 0;
                if (rsKamar.next()) {
                    idKamar = rsKamar.getInt("id_kamar");
                }

                // 2. Hapus reservasi
                PreparedStatement psDelete = conn.prepareStatement("DELETE FROM reservasi WHERE id_reservasi = ?");
                psDelete.setInt(1, idReservasi);
                psDelete.executeUpdate();

                // 3. Tambah jumlah kamar tersedia (bukan set TRUE)
                PreparedStatement psUpdate = conn.prepareStatement(
                        "UPDATE kamar SET jumlah_tersedia = jumlah_tersedia + 1 WHERE id_kamar = ?"
                );
                psUpdate.setInt(1, idKamar);
                psUpdate.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "✅ Reservasi berhasil dihapus!");
                loadData();
                DaftarKamarFrame.refreshKamar();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "❌ Gagal menghapus: " + ex.getMessage());
            }
        }
    }
}
