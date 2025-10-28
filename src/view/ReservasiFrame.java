package view;

import model.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class ReservasiFrame extends JFrame {
    private JTextField txtNama, txtNoHp, txtLama;
    private JComboBox<String> cmbKamar;
    private JLabel lblTotal;
    private double hargaPerMalam = 0;

    public ReservasiFrame() {
        setTitle("Buat Reservasi Baru");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("🧾 Form Reservasi Hotel", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(new Color(41, 128, 185));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        txtNama = new JTextField();
        txtNoHp = new JTextField();
        txtLama = new JTextField();
        cmbKamar = new JComboBox<>();
        lblTotal = new JLabel("Rp 0");

        form.add(new JLabel("Nama Tamu:"));
        form.add(txtNama);
        form.add(new JLabel("Nomor HP:"));
        form.add(txtNoHp);
        form.add(new JLabel("Pilih Kamar:"));
        form.add(cmbKamar);
        form.add(new JLabel("Lama Menginap (hari):"));
        form.add(txtLama);
        form.add(new JLabel("Total Bayar:"));
        form.add(lblTotal);

        JButton btnHitung = new JButton("💰 Hitung Total");
        JButton btnSimpan = new JButton("💾 Simpan Reservasi");

        btnHitung.setBackground(new Color(52, 152, 219));
        btnHitung.setForeground(Color.WHITE);
        btnSimpan.setBackground(new Color(39, 174, 96));
        btnSimpan.setForeground(Color.WHITE);

        form.add(btnHitung);
        form.add(btnSimpan);
        add(form, BorderLayout.CENTER);

        // 🔹 Load kamar dari database
        loadKamar();

        // tombol hitung
        btnHitung.addActionListener((ActionEvent e) -> hitungTotal());

        // tombol simpan
        btnSimpan.addActionListener((ActionEvent e) -> simpanReservasi());
    }

    // ✅ FIXED: Load daftar kamar dari MySQL berdasarkan status
    private void loadKamar() {
        cmbKamar.removeAllItems();
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT nomor, tipe, harga FROM kamar WHERE tersedia = TRUE";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            boolean adaData = false;
            while (rs.next()) {
                adaData = true;
                String kamarInfo = rs.getString("nomor") + " - " +
                        rs.getString("tipe") + " (Rp " +
                        String.format("%,.0f", rs.getDouble("harga")) + ")";
                cmbKamar.addItem(kamarInfo);
            }

            if (!adaData) {
                cmbKamar.addItem("⚠️ Tidak ada kamar tersedia");
                cmbKamar.setEnabled(false);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kamar: " + e.getMessage());
        }
    }

    private void hitungTotal() {
        try (Connection conn = Database.getConnection()) {
            if (cmbKamar.getSelectedItem() == null || !cmbKamar.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Pilih kamar terlebih dahulu!");
                return;
            }

            String nomor = cmbKamar.getSelectedItem().toString().split(" - ")[0];
            String sql = "SELECT harga FROM kamar WHERE nomor = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nomor);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                hargaPerMalam = rs.getDouble("harga");
                int lama = Integer.parseInt(txtLama.getText());
                double total = hargaPerMalam * lama;
                lblTotal.setText("Rp " + String.format("%,.0f", total));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error menghitung total: " + e.getMessage());
        }
    }

    private void simpanReservasi() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String kamar = (String) cmbKamar.getSelectedItem();
        if (kamar == null || kamar.contains("⚠️")) {
            JOptionPane.showMessageDialog(this, "Tidak ada kamar yang bisa dipilih!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nomorKamar = kamar.split(" - ")[0];
        int lama = Integer.parseInt(txtLama.getText());

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            // 1️⃣ Simpan data tamu
            String sqlTamu = "INSERT INTO tamu (nama, no_hp) VALUES (?, ?)";
            PreparedStatement psTamu = conn.prepareStatement(sqlTamu, Statement.RETURN_GENERATED_KEYS);
            psTamu.setString(1, nama);
            psTamu.setString(2, noHp);
            psTamu.executeUpdate();

            ResultSet rs = psTamu.getGeneratedKeys();
            int idTamu = 0;
            if (rs.next()) {
                idTamu = rs.getInt(1);
            }

            // 2️⃣ Ambil data kamar
            String sqlKamar = "SELECT id_kamar, harga FROM kamar WHERE nomor = ?";
            PreparedStatement psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setString(1, nomorKamar);
            ResultSet rsKamar = psKamar.executeQuery();

            int idKamar = 0;
            double harga = 0;
            if (rsKamar.next()) {
                idKamar = rsKamar.getInt("id_kamar");
                harga = rsKamar.getDouble("harga");
            }

            // 3️⃣ Hitung total bayar dan simpan ke tabel reservasi
            double total = harga * lama;
            String sqlReservasi = "INSERT INTO reservasi (id_tamu, id_kamar, lama_menginap, total_bayar) VALUES (?, ?, ?, ?)";
            PreparedStatement psRes = conn.prepareStatement(sqlReservasi);
            psRes.setInt(1, idTamu);
            psRes.setInt(2, idKamar);
            psRes.setInt(3, lama);
            psRes.setDouble(4, total);
            psRes.executeUpdate();

            // 4️⃣ Ubah status kamar (kolom: tersedia → FALSE)
            String sqlUpdate = "UPDATE kamar SET tersedia = FALSE WHERE id_kamar = ?";
            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, idKamar);
            psUpdate.executeUpdate();

            conn.commit();

            JOptionPane.showMessageDialog(this, "✅ Reservasi berhasil disimpan!\nTotal: Rp " + String.format("%,.0f", total));
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Gagal menyimpan reservasi: " + e.getMessage());
        }
    }
}
