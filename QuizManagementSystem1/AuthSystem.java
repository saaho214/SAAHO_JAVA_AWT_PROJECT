import javax.swing.*;
import java.awt.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class AuthSystem extends JFrame {
    private CardLayout cl = new CardLayout();
    private JPanel mainContainer = new JPanel(cl);
    // Prevents multiple dashboard windows
    private static Dashboard dashboardInstance = null;

    public AuthSystem() {
        setTitle("Enterprise Portal");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        mainContainer.add(createAuthForm("LOGIN"), "LOGIN");
        mainContainer.add(createAuthForm("REGISTER"), "REGISTER");
        add(mainContainer);
    }

  
        public static void clearDashboardInstance() {
            dashboardInstance = null;
        }

    private JPanel createAuthForm(String type) {
        JPanel panel = new JPanel(new GridBagLayout()) {
            private Image bg;
            { try { bg = ImageIO.read(new File("background.jpg")); } catch (Exception e) {} }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bg != null) g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel(type);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, gbc);

        JTextField userField = createPlaceholderField("Username");
        JPasswordField passField = new JPasswordField();
        styleComponent(userField);
        styleComponent(passField);
        panel.add(userField, gbc);
        panel.add(passField, gbc);

        JTextField nameField = createPlaceholderField("Full Name");
        JTextField emailField = createPlaceholderField("Email");
        if (type.equals("REGISTER")) {
            styleComponent(nameField);
            styleComponent(emailField);
            panel.add(nameField, gbc);
            panel.add(emailField, gbc);
        }

        JButton btn = new JButton(type);
        btn.setBackground(new Color(0, 206, 125));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(250, 40));
        panel.add(btn, gbc);

        JButton toggleBtn = new JButton(type.equals("LOGIN") ? "Need an account? Sign Up" : "Back to Login");
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setForeground(Color.LIGHT_GRAY);
        toggleBtn.addActionListener(e -> cl.show(mainContainer, type.equals("LOGIN") ? "REGISTER" : "LOGIN"));
        panel.add(toggleBtn, gbc);

        btn.addActionListener(e -> handleAuthAction(type, userField, passField, nameField, emailField, btn));
        return panel;
    }

    // private void handleAuthAction(String type, JTextField uField, JPasswordField pField, JTextField nField, JTextField eField, JButton btn) {
    //     if (type.equals("LOGIN")) {
    //         String user = uField.getText();
    //         String pass = new String(pField.getPassword());
    //         String role = authenticate(user, pass);
            
    //         if (role != null) {
    //             btn.setText("Authenticating...");
    //             btn.setEnabled(false);

    //             // Create the timer and set it to fire only ONCE
    //             Timer timer = new Timer(1500, ae -> {
    //                 // Ensure the Dashboard is created only if it doesn't exist
    //                 if (dashboardInstance == null || !dashboardInstance.isVisible()) {
    //                     dashboardInstance = new Dashboard(role, user);
    //                     dashboardInstance.setVisible(true);
    //                     this.dispose(); 
    //                 }
    //             });
    //             timer.setRepeats(false); // CRITICAL: Stop the timer from firing again
    //             timer.start();
    //         } else {
    //             JOptionPane.showMessageDialog(this, "Login Failed. Check credentials.");
    //         }
    //     } else {
    //         saveUser(uField.getText(), new String(pField.getPassword()), "USER", nField.getText(), eField.getText());
    //         JOptionPane.showMessageDialog(this, "Account Created!");
    //         cl.show(mainContainer, "LOGIN");
    //     }
    // }

private void handleAuthAction(String type, JTextField uField, JPasswordField pField, JTextField nField, JTextField eField, JButton btn) {
    if (type.equals("LOGIN")) {
        // 1. Create and add a loading bar
        JProgressBar loadingBar = new JProgressBar();
        loadingBar.setIndeterminate(true); // Smooth animation
        loadingBar.setPreferredSize(new Dimension(250, 20));
        
        // Add to panel (replace the button or add below it)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 5; // Adjust gridy to where your button is
        JPanel panel = (JPanel) btn.getParent();
        panel.add(loadingBar, gbc);
        panel.revalidate();
        panel.repaint();

        btn.setEnabled(false);

        // 2. Use SwingWorker to handle "Authenticating..." without freezing the UI
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                Thread.sleep(2000); // Simulate network/file delay
                return authenticate(uField.getText(), new String(pField.getPassword()));
            }

            @Override
            protected void done() {
                try {
                    String role = get();
                    if (role != null) {
                        if (dashboardInstance == null || !dashboardInstance.isVisible()) {
                            dashboardInstance = new Dashboard(role, uField.getText());
                            dashboardInstance.setVisible(true);
                            dispose(); // Close AuthSystem
                        }
                    } else {
                        JOptionPane.showMessageDialog(AuthSystem.this, "Login Failed.");
                        panel.remove(loadingBar); // Remove bar on failure
                        btn.setEnabled(true);
                        panel.revalidate();
                        panel.repaint();
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    } else {
        // ... Registration logic remains the same ...
        saveUser(uField.getText(), new String(pField.getPassword()), "USER", nField.getText(), eField.getText());
        JOptionPane.showMessageDialog(this, "Account Created!");
        cl.show(mainContainer, "LOGIN");
    }
}
    private JTextField createPlaceholderField(String text) {
        JTextField field = new JTextField(text);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if (field.getText().equals(text)) field.setText(""); }
            public void focusLost(FocusEvent e) { if (field.getText().isEmpty()) field.setText(text); }
        });
        return field;
    }

    private void styleComponent(JComponent comp) {
        comp.setOpaque(false);
        comp.setForeground(Color.WHITE);
        if (comp instanceof javax.swing.text.JTextComponent) ((javax.swing.text.JTextComponent) comp).setCaretColor(Color.WHITE);
        comp.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        comp.setPreferredSize(new Dimension(250, 40));
        comp.setFont(new Font("SansSerif", Font.PLAIN, 16));
    }

    private String authenticate(String u, String p) {
        try (BufferedReader br = new BufferedReader(new FileReader("data/users.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length >= 3 && d[0].equals(u) && d[1].equals(p)) return d[2];
            }
        } catch (Exception e) {}
        return null;
    }

    private void saveUser(String u, String p, String r, String n, String e) {
        try (PrintWriter out = new PrintWriter(new FileWriter("data/users.txt", true))) {
            out.println(u + "|" + p + "|" + r + "|" + n + "|" + e);
        } catch (Exception ex) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AuthSystem().setVisible(true));
    }
}