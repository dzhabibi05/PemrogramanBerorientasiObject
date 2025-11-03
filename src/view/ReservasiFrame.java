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
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        //Set fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("🧾 Form Reservasi Hotel", SwingConstants.CENTER);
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
        
        // Panel form dengan ukuran tetap
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        form.setPreferredSize(new Dimension(450, 280));
        form.setMaximumSize(new Dimension(450, 280));

        txtNama = new JTextField();
        txtNama.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtNoHp = new JTextField();
        txtNoHp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtLama = new JTextField();
        txtLama.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbKamar = new JComboBox<>();
        cmbKamar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel lbl1 = new JLabel("Nama Tamu:");
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(lbl1);
        form.add(txtNama);
        
        JLabel lbl2 = new JLabel("Nomor HP:");
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(lbl2);
        form.add(txtNoHp);
        
        JLabel lbl3 = new JLabel("Pilih Kamar:");
        lbl3.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(lbl3);
        form.add(cmbKamar);
        
        JLabel lbl4 = new JLabel("Lama Menginap (hari):");
        lbl4.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(lbl4);
        form.add(txtLama);
        
        JLabel lbl5 = new JLabel("Total Bayar:");
        lbl5.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(lbl5);
        form.add(lblTotal);

        JButton btnHitung = new JButton("Hitung Total");
        JButton btnSimpan = new JButton("Simpan Reservasi");

        btnHitung.setBackground(new Color(65, 90, 119)); // Biru Tua
        btnHitung.setForeground(Color.WHITE);
        btnHitung.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnHitung.setFocusPainted(false);
        
        btnSimpan.setBackground(new Color(27, 38, 59)); // Navy Gelap untuk aksi penting
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setFocusPainted(false);

        form.add(btnHitung);
        form.add(btnSimpan);
        
        wrapper.add(form);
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
            String sql = "SELECT nomor, tipe, harga FROM kamar WHERE jumlah_tersedia > 0";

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
                cmbKamar.addItem("Tidak ada kamar tersedia");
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

            //Simpan data tamu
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

            //Ambil data kamar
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

            //Hitung total bayar dan simpan ke tabel reservasi
            double total = harga * lama;
            String sqlReservasi = "INSERT INTO reservasi (id_tamu, id_kamar, lama_menginap, total_bayar) VALUES (?, ?, ?, ?)";
            PreparedStatement psRes = conn.prepareStatement(sqlReservasi);
            psRes.setInt(1, idTamu);
            psRes.setInt(2, idKamar);
            psRes.setInt(3, lama);
            psRes.setDouble(4, total);
            psRes.executeUpdate();

            // Kurangi jumlah kamar tersedia
            String sqlUpdate = "UPDATE kamar SET jumlah_tersedia = jumlah_tersedia - 1 WHERE id_kamar = ?";
            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, idKamar);
            psUpdate.executeUpdate();

            conn.commit();

            JOptionPane.showMessageDialog(this, "Reservasi berhasil disimpan!\nTotal: Rp " + String.format("%,.0f", total));
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan reservasi: " + e.getMessage());
        }
    }
}
