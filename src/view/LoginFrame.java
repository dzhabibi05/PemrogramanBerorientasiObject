package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("Login - Hotel Reservation");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel atas (judul)
        JLabel lblTitle = new JLabel("Sistem Reservasi Hotel", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(new Color(33, 97, 140));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // Panel isi
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        panel.add(new JLabel("Username:"));
        txtUser = new JTextField();
        panel.add(txtUser);

        panel.add(new JLabel("Password:"));
        txtPass = new JPasswordField();
        panel.add(txtPass);

        panel.add(new JLabel());
        btnLogin = new JButton("Masuk");
        btnLogin.setBackground(new Color(33, 97, 140));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        panel.add(btnLogin);

        add(panel, BorderLayout.CENTER);

        btnLogin.addActionListener((ActionEvent e) -> {
            if (txtUser.getText().equals("admin") &&
                    new String(txtPass.getPassword()).equals("123")) {
                dispose();
                new MenuFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
