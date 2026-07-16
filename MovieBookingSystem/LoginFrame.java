import javax.swing.*;
import java.awt.*;
import java.io.*;

public class LoginFrame extends JFrame {
    private JTextField txtUser = new JTextField(15);
    private JPasswordField txtPass = new JPasswordField(15);
    private JButton btnLogin = new JButton("Login");
    private JButton btnRegister = new JButton("Register");

    // Cyber Theme Colors
    private final Color BG_COLOR = new Color(30, 30, 30);
    private final Color ACCENT = new Color(0, 229, 255);

    public LoginFrame() {
        setTitle("System Access");
        setSize(400, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel lblTitle = new JLabel("SECURE ACCESS");
        lblTitle.setForeground(ACCENT);
        lblTitle.setFont(new Font("Monospaced", Font.BOLD, 20));
        add(lblTitle, gbc);

        gbc.gridy++; add(createField("User:", txtUser), gbc);
        gbc.gridy++; add(createField("Pass:", txtPass), gbc);

        gbc.gridy++;
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setOpaque(false);
        btnLogin.setBackground(ACCENT); btnLogin.setForeground(Color.BLACK);
        btnRegister.setBackground(Color.DARK_GRAY); btnRegister.setForeground(Color.WHITE);
        btnPanel.add(btnLogin); btnPanel.add(btnRegister);
        add(btnPanel, gbc);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> showRegistration());
    }

    private JPanel createField(String label, JComponent field) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setOpaque(false);
        JLabel l = new JLabel(label); l.setForeground(Color.WHITE);
        p.add(l); p.add(field);
        return p;
    }

    private void handleLogin() {
        String role = verifyCredentials(txtUser.getText(), new String(txtPass.getPassword()));
        if (role != null) {
        new AdminDashboard(role, txtUser.getText()).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials");
        }
    }

    private void showRegistration() {
        JTextField regUser = new JTextField();
        JTextField regPass = new JTextField();
        JTextField regEmail = new JTextField();
        Object[] message = {"Username:", regUser, "pass:", regPass, "Email:", regEmail};
        
        if (JOptionPane.showConfirmDialog(this, message, "Register New User", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter("customers.txt", true)))) {
                String id = "U" + (int)(Math.random() * 1000);
                out.println(id + "," + regUser.getText() + "," + regPass.getText() + ",ACTIVE");
                JOptionPane.showMessageDialog(this, "Registration Successful!");
            } catch (IOException ex) { ex.printStackTrace(); }
        }
    }

    private String verifyCredentials(String user, String pass) {
        try (BufferedReader br = new BufferedReader(new FileReader("customers.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4 && data[1].equals(user) && data[2].equals(pass)) return data[3];
            }
        } catch (IOException e) { e.printStackTrace(); }
        return null;
    }
}