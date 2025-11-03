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
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //set fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Panel atas (judul) - diperbesar
        JLabel lblTitle = new JLabel("Sistem Reservasi Hotel", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(new Color(13, 27, 42)); // Biru Navy
        header.setPreferredSize(new Dimension(getWidth(), 90));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // Panel wrapper untuk center content
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);
        
        // Panel isi dengan ukuran lebih besar
        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        panel.setPreferredSize(new Dimension(600, 250));
        panel.setMaximumSize(new Dimension(600, 250));

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        panel.add(lblUser);
        txtUser = new JTextField();
        txtUser.setPreferredSize(new Dimension(300, 40));
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        panel.add(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        panel.add(lblPass);
        txtPass = new JPasswordField();
        txtPass.setPreferredSize(new Dimension(300, 40));
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        panel.add(txtPass);

        panel.add(new JLabel());
        btnLogin = new JButton("Masuk");
        btnLogin.setBackground(new Color(65, 90, 119)); // Biru Tua
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(150, 45));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(btnLogin);

        wrapper.add(panel);
        add(wrapper, BorderLayout.CENTER);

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
