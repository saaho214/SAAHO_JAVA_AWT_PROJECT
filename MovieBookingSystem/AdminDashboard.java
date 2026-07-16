import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.ArrayList;
import java.util.UUID;

public class AdminDashboard extends JFrame {

    private JTabbedPane tabbedPane;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JButton btnTheme;
    private boolean isDarkTheme = true;
    private String userRole;
    private String username;
    private DefaultTableModel transactionModel;

    // Dark Theme Colors
    private final Color DARK_BG = new Color(24, 24, 36);
    private final Color DARK_PANEL = new Color(36, 36, 54);
    private final Color DARK_TEXT = new Color(240, 240, 240);
    private final Color DARK_ACCENT = new Color(0, 206, 125);

    // Cyberpunk Neon Theme Colors
    private final Color CYBER_BG = new Color(20, 0, 35);
    private final Color CYBER_PANEL = new Color(45, 0, 70);
    private final Color CYBER_TEXT = new Color(0, 255, 230);
    private final Color CYBER_ACCENT = new Color(255, 0, 110);

public AdminDashboard(String role , String username) {
        this.userRole = role;
        this.username = username;
        setTitle("Enterprise Admin Control Console - Level: " + role);
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel(" 🎛️ CORE ADMINISTRATIVE CONSOLE", JLabel.LEFT);
        titleLabel.setFont(new Font("Impact", Font.PLAIN, 20));
        
        JPanel topActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnTheme = new JButton("Toggle Theme");
        JButton btnLogout = new JButton("Disconnect Session");
        
        topActionPanel.add(btnTheme);
        topActionPanel.add(btnLogout);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(topActionPanel, BorderLayout.EAST);

        // Dynamic Tab Building
    tabbedPane = new JTabbedPane();

    if ("ADMIN".equalsIgnoreCase(role)) {
        // ADMIN-ONLY METHODS
        tabbedPane.addTab("🎬 Movie Records", createMovieInventoryTab());
        tabbedPane.addTab("📆 Arena Shows", createShowtimeTab());
        tabbedPane.addTab("👥 User Management", createCustomerManagementTab());
        tabbedPane.addTab("💳 Billing & Payments", createBillingManagementTab());
        tabbedPane.addTab("🏷️ Dynamic Pricing", createPricingDiscountsTab());
        tabbedPane.addTab("📊 Telemetry", createLogsAnalyticsTab());
    } else {
          // USER-ONLY METHODS
        tabbedPane.addTab("🎬 Browse Movies", createUserMovieBrowserTab());
        tabbedPane.addTab("💺 Book Tickets", createUserBookingTab());
        tabbedPane.addTab("💳 My Receipts", createUserTransactionTab(username));
        tabbedPane.addTab("🏷️ Available Offers", createUserOffersTab());
    }

    this.isDarkTheme = true; 
    applyThemeStyles();
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Listeners
        btnTheme.addActionListener(e -> { 
        isDarkTheme = !isDarkTheme; 
        applyThemeStyles(); });
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
}


    // ==========================================
    // TAB 1: MOVIE MANAGEMENT (FULL CRUD + FILTER + SORT)
    // ==========================================
 private JPanel createMovieInventoryTab() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    String[] columns = {"ID", "Title", "Genre", "Rating"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    loadDataToTable("data/movies.txt", model);

    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);

       JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Movie Element Schema"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Define text fields with specific preferred sizes
    JTextField txtId = new JTextField(15);
    JTextField txtTitle = new JTextField(15);
    JTextField txtGenre = new JTextField(15);
    JTextField txtRating = new JTextField(15);

    // Helper to add fields
    autoAdd(formPanel, new JLabel("Movie ID:"), 0, 0, gbc);
    autoAdd(formPanel, txtId, 1, 0, gbc);
    autoAdd(formPanel, new JLabel("Title Name:"), 0, 1, gbc);
    autoAdd(formPanel, txtTitle, 1, 1, gbc);
    autoAdd(formPanel, new JLabel("Genre Category:"), 0, 2, gbc);
    autoAdd(formPanel, txtGenre, 1, 2, gbc);
    autoAdd(formPanel, new JLabel("IMDB Rating:"), 0, 3, gbc);
    autoAdd(formPanel, txtRating, 1, 3, gbc);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtId.setText(table.getValueAt(row, 0).toString());
                    txtTitle.setText(table.getValueAt(row, 1).toString());
                    txtGenre.setText(table.getValueAt(row, 2).toString());
                    txtRating.setText(table.getValueAt(row, 3).toString());
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    JButton btnSave = new JButton("Create / Update");
    JButton btnDelete = new JButton("Purge Entry");
    btnPanel.add(btnSave); btnPanel.add(btnDelete);

        JPanel controlPanel = new JPanel();
        JTextField txtFilter = new JTextField(10);
        JButton btnFilter = new JButton("Apply Genre Filter");
        JButton btnSort = new JButton("Sort by Top Rating");
        controlPanel.add(new JLabel("Genre:")); controlPanel.add(txtFilter);
        controlPanel.add(btnFilter); controlPanel.add(btnSort);

        btnSave.addActionListener(e -> {
            if(txtId.getText().isEmpty()) return;
            removeRowByMatch(model, 0, txtId.getText());
            model.addRow(new Object[]{txtId.getText(), txtTitle.getText(), txtGenre.getText(), txtRating.getText()});
            saveModelToFile("data/movies.txt", model);
            model.fireTableDataChanged();
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) { model.removeRow(row); saveModelToFile("data/movies.txt", model); }
        });

        btnFilter.addActionListener(e -> {
        String text = txtFilter.getText();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text, 2));
    });

    btnSort.addActionListener(e -> {
        ArrayList<RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new RowSorter.SortKey(3, SortOrder.DESCENDING));
        sorter.setSortKeys(keys);
    });

        btnSort.addActionListener(e -> {
            ArrayList<RowSorter.SortKey> keys = new ArrayList<>();
            keys.add(new RowSorter.SortKey(3, SortOrder.DESCENDING));
            sorter.setSortKeys(keys);
        });

    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
    rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add some padding

    // 1. Explicitly set preferred sizes so they don't collapse
    formPanel.setMaximumSize(new Dimension(300, 600));
    
    // Set a clear preferred size for the control panel
    controlPanel.setBorder(BorderFactory.createTitledBorder("Data Tools"));
    controlPanel.setPreferredSize(new Dimension(300, 150));
    controlPanel.setMaximumSize(new Dimension(300, 150));
    
    // 2. Add them to the sidebar
    rightPanel.add(formPanel);
    rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    rightPanel.add(controlPanel); 
    rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    rightPanel.add(btnPanel);

    // 3. IMPORTANT: Set the width of the entire sidebar container
    rightPanel.setPreferredSize(new Dimension(320, 700));

    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(rightPanel, BorderLayout.EAST);
    return panel;   
    
    }

    // ==========================================
    // TAB 2: SHOWS & SEATS MANAGEMENT (FULL CRUD + FILTER + SORT)
    // ==========================================
    private JPanel createShowtimeTab() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    String[] columns = {"Show ID", "Movie Target", "Screen", "Time", "Seats Capacity"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    loadDataToTable("data/showtimes.txt", model);

    // Initialize Sorter once
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);

    // --- FORM PANEL ---
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Show Architecture"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    formPanel.setMaximumSize(new Dimension(350, 600));

    JTextField txtSId = new JTextField(15);
    txtSId.setEditable(false);
    JTextField txtMName = new JTextField(15);
    JTextField txtScr = new JTextField(15);
    JTextField txtTime = new JTextField(15);
    JTextField txtSeats = new JTextField(15);

    autoAdd(formPanel, new JLabel("Show ID:"), 0, 0, gbc);
    autoAdd(formPanel, txtSId, 1, 0, gbc);
    autoAdd(formPanel, new JLabel("Movie:"), 0, 1, gbc);
    autoAdd(formPanel, txtMName, 1, 1, gbc);
    autoAdd(formPanel, new JLabel("Screen:"), 0, 2, gbc);
    autoAdd(formPanel, txtScr, 1, 2, gbc);
    autoAdd(formPanel, new JLabel("Time:"), 0, 3, gbc);
    autoAdd(formPanel, txtTime, 1, 3, gbc);
    autoAdd(formPanel, new JLabel("Capacity:"), 0, 4, gbc);
    autoAdd(formPanel, txtSeats, 1, 4, gbc);

    txtSId.setText("S" + (model.getRowCount() + 1));

    // --- SEARCH BAR (Top) ---
    JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JTextField txtSearch = new JTextField(15);
    JButton btnSortCapacity = new JButton("Sort by Capacity");
    searchBar.add(new JLabel("Search Movie:"));
    searchBar.add(txtSearch);
    searchBar.add(btnSortCapacity);

    // Dynamic Search Listener
    txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        public void insertUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        private void apply() {
            String text = txtSearch.getText();
            sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text, 1));
        }
    });

    // --- BUTTON PANEL (Right) ---
    JPanel btnPanel = new JPanel(new FlowLayout());
    JButton btnSave = new JButton("Commit Matrix");
    JButton btnDelete = new JButton("Erase Show");
    btnPanel.add(btnSave); btnPanel.add(btnDelete);

    // Actions
    btnSave.addActionListener(e -> {
        model.addRow(new Object[]{txtSId.getText(), txtMName.getText(), txtScr.getText(), txtTime.getText(), txtSeats.getText()});
        saveModelToFile("data/showtimes.txt", model);
        txtSId.setText("S" + (model.getRowCount() + 1));
    });

    btnDelete.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row != -1) { 
            int modelRow = table.convertRowIndexToModel(row);
            model.removeRow(modelRow); 
            saveModelToFile("data/showtimes.txt", model); 
        }
    });

    btnSortCapacity.addActionListener(e -> {
        ArrayList<RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new RowSorter.SortKey(4, SortOrder.DESCENDING));
        sorter.setSortKeys(keys);
    });

    // --- MOUSE LISTENER ---
    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            if (row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                txtSId.setText(model.getValueAt(modelRow, 0).toString());
                txtMName.setText(model.getValueAt(modelRow, 1).toString());
                txtScr.setText(model.getValueAt(modelRow, 2).toString());
                txtTime.setText(model.getValueAt(modelRow, 3).toString());
                txtSeats.setText(model.getValueAt(modelRow, 4).toString());
            }
        }
    });

    // Final Assembly
    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
    rightPanel.add(formPanel);
    rightPanel.add(btnPanel);

    panel.add(searchBar, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(rightPanel, BorderLayout.EAST);
    return panel;
}

    // ==========================================
    // TAB 3: USER PROFILES MANAGEMENT (FULL CRUD + FILTER + SORT)
    // ==========================================
private JPanel createCustomerManagementTab() {
    // 1. Initialize main container
    JPanel panel = new JPanel(new BorderLayout(2, 2));
    String[] cols = {"UID", "Username", "Email", "Clearance"};
    DefaultTableModel model = new DefaultTableModel(cols, 0);
    JTable table = new JTable(model);
    loadDataToTable("data/customers.txt", model);

    // 2. Initialize Sorter
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);

    // 3. Form Panel (GridBagLayout)
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Identity Profiles Meta Structure"),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    formPanel.setMaximumSize(new Dimension(300, 600));
    
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(1, 2, 1, 2);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JTextField txtUid = new JTextField(12);
    txtUid.setEditable(false);
    JTextField txtUser = new JTextField(12);
    JTextField txtEmail = new JTextField(12);
    JTextField txtStatus = new JTextField(12);

    autoAdd(formPanel, new JLabel("System UID:"), 0, 0, gbc);
    autoAdd(formPanel, txtUid, 1, 0, gbc);
    autoAdd(formPanel, new JLabel("Username:"), 0, 1, gbc);
    autoAdd(formPanel, txtUser, 1, 1, gbc);
    autoAdd(formPanel, new JLabel("Email:"), 0, 2, gbc);
    autoAdd(formPanel, txtEmail, 1, 2, gbc);
    autoAdd(formPanel, new JLabel("Status:"), 0, 3, gbc);
    autoAdd(formPanel, txtStatus, 1, 3, gbc);

    txtUid.setText("U" + (model.getRowCount() + 1));

    // 4. Buttons
    JButton btnSave = new JButton("Inject / Edit Profile");
    JButton btnDelete = new JButton("Purge Profile");
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    btnPanel.add(btnSave); btnPanel.add(btnDelete);

    // 5. Upper Navigation
    JPanel upperNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
    JTextField txtSearch = new JTextField(10);
    JButton btnRunFilter = new JButton("Filter Status");
    JButton btnSortName = new JButton("Sort Name");
    upperNav.add(new JLabel("Clearance:")); 
    upperNav.add(txtSearch);
    upperNav.add(btnRunFilter); 
    upperNav.add(btnSortName);

    // 6. Listeners
    txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        public void insertUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        private void apply() {
            String text = txtSearch.getText();
            sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text, 3));
        }
    });

    btnSave.addActionListener(e -> {
        if(txtUid.getText().isEmpty()) return;
        removeRowByMatch(model, 0, txtUid.getText());
        model.addRow(new Object[]{txtUid.getText(), txtUser.getText(), txtEmail.getText(), txtStatus.getText()});
        saveModelToFile("data/customers.txt", model);
        txtUid.setText("U" + (model.getRowCount() + 1));
    });

    btnDelete.addActionListener(e -> {
        int row = table.getSelectedRow();
        if(row != -1) { 
            model.removeRow(table.convertRowIndexToModel(row)); 
            saveModelToFile("data/customers.txt", model); 
        }
    });

    btnRunFilter.addActionListener(e -> sorter.setRowFilter(RowFilter.regexFilter(txtSearch.getText(), 3)));

    btnSortName.addActionListener(e -> {
        ArrayList<RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));
        sorter.setSortKeys(keys);
    });

    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            if(row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                txtUid.setText(model.getValueAt(modelRow, 0).toString());
                txtUser.setText(model.getValueAt(modelRow, 1).toString());
                txtEmail.setText(model.getValueAt(modelRow, 2).toString());
                txtStatus.setText(model.getValueAt(modelRow, 3).toString());
            }
        }
    });

    // 7. Final Assembly
    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
    rightPanel.add(formPanel);
    rightPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    rightPanel.add(btnPanel);

    panel.add(upperNav, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(rightPanel, BorderLayout.EAST);
    
    return panel;
}
    // ==========================================
    // TAB 4: BOOKINGS LEDGER (FULL CRUD)
    // ==========================================
private JPanel createBillingManagementTab() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    String[] columns = {"PayID", "UserUID", "Amount", "Status"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    loadDataToTable("data/billing.txt", model);

    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Payment Processing"));
    formPanel.setMaximumSize(new Dimension(300, 600));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(2, 2, 2, 2);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JTextField txtPayId = new JTextField(12);
    JTextField txtUserUid = new JTextField(12);
    JTextField txtAmt = new JTextField(12);
    JTextField txtStat = new JTextField(12);

    autoAdd(formPanel, new JLabel("Payment ID:"), 0, 0, gbc);
    autoAdd(formPanel, txtPayId, 1, 0, gbc);
    autoAdd(formPanel, new JLabel("User UID:"), 0, 1, gbc);
    autoAdd(formPanel, txtUserUid, 1, 1, gbc);
    autoAdd(formPanel, new JLabel("Amount ($):"), 0, 2, gbc);
    autoAdd(formPanel, txtAmt, 1, 2, gbc);
    autoAdd(formPanel, new JLabel("Status:"), 0, 3, gbc);
    autoAdd(formPanel, txtStat, 1, 3, gbc);

    JButton btnSave = new JButton("Process Payment");
    JButton btnDelete = new JButton("Void Record");
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    btnPanel.add(btnSave); btnPanel.add(btnDelete);

    // --- EVENT LISTENERS ---
    btnSave.addActionListener(e -> {
        if(txtPayId.getText().isEmpty()) return;
        removeRowByMatch(model, 0, txtPayId.getText());
        model.addRow(new Object[]{txtPayId.getText(), txtUserUid.getText(), txtAmt.getText(), txtStat.getText()});
        saveModelToFile("data/billing.txt", model);
    });

    btnDelete.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row != -1) { model.removeRow(table.convertRowIndexToModel(row)); saveModelToFile("data/billing.txt", model); }
    });

    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            if(row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                txtPayId.setText(model.getValueAt(modelRow, 0).toString());
                txtUserUid.setText(model.getValueAt(modelRow, 1).toString());
                txtAmt.setText(model.getValueAt(modelRow, 2).toString());
                txtStat.setText(model.getValueAt(modelRow, 3).toString());
            }
        }
    });

    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
    rightPanel.add(formPanel);
    rightPanel.add(btnPanel);
    rightPanel.add(Box.createVerticalGlue()); 

    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(rightPanel, BorderLayout.EAST);
    return panel;
}

    // ==========================================
    // TAB 5: DYNAMIC PRICING SCHEME (FULL CRUD)
    // ==========================================
private JPanel createPricingDiscountsTab() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    String[] columns = {"Tier Code ID", "Seat Class", "Baseline Tariff ($)"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    loadDataToTable("data/pricing.txt", model);

    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Tariff Rules Setup"));
    formPanel.setMaximumSize(new Dimension(300, 600));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(2, 2, 2, 2);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JTextField txtTierId = new JTextField(12);
    JTextField txtDesc = new JTextField(12);
    JTextField txtPrice = new JTextField(12);

    autoAdd(formPanel, new JLabel("Tier Code Key:"), 0, 0, gbc);
    autoAdd(formPanel, txtTierId, 1, 0, gbc);
    autoAdd(formPanel, new JLabel("Tier Description:"), 0, 1, gbc);
    autoAdd(formPanel, txtDesc, 1, 1, gbc);
    autoAdd(formPanel, new JLabel("System Rate:"), 0, 2, gbc);
    autoAdd(formPanel, txtPrice, 1, 2, gbc);

    JButton btnSave = new JButton("Save Tier");
    JButton btnDelete = new JButton("Purge Tier");
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    btnPanel.add(btnSave); btnPanel.add(btnDelete);

    // --- EVENT LISTENERS ---
    btnSave.addActionListener(e -> {
        if(txtTierId.getText().isEmpty()) return;
        removeRowByMatch(model, 0, txtTierId.getText());
        model.addRow(new Object[]{txtTierId.getText(), txtDesc.getText(), txtPrice.getText()});
        saveModelToFile("data/pricing.txt", model);
    });

    btnDelete.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row != -1) { model.removeRow(table.convertRowIndexToModel(row)); saveModelToFile("data/pricing.txt", model); }
    });

    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            if(row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                txtTierId.setText(model.getValueAt(modelRow, 0).toString());
                txtDesc.setText(model.getValueAt(modelRow, 1).toString());
                txtPrice.setText(model.getValueAt(modelRow, 2).toString());
            }
        }
    });

    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
    rightPanel.add(formPanel);
    rightPanel.add(btnPanel);
    rightPanel.add(Box.createVerticalGlue()); 
    
    panel.add(new JScrollPane(table), BorderLayout.CENTER); 
    panel.add(rightPanel, BorderLayout.EAST);
    return panel;
}

    // ==========================================
    // TAB 6: OPERATIONAL DATA TRACKER (STRICT READ ONLY FEED - NO CRUD CONTROLS)
    // ==========================================
    private JPanel createLogsAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTextArea telemetryText = new JTextArea();
        telemetryText.setEditable(false);
        telemetryText.setFont(new Font("Monospaced", Font.PLAIN, 12));
        telemetryText.setBorder(BorderFactory.createTitledBorder("Secure Infrastructure Log Stream [LOCKED FROM MODIFICATION]"));

        try (BufferedReader br = new BufferedReader(new FileReader("data/logs.txt"))) {
            String line;
            while ((line = br.readLine()) != null) { telemetryText.append(line + "\n"); }
        } catch (IOException e) {
            telemetryText.setText("No log events found.");
        }

        panel.add(new JScrollPane(telemetryText), BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // USER SIDE TABS
    // ==========================================

// 1. Browse Movies (Read-Only)
private JPanel createUserMovieBrowserTab() {
    JPanel panel = new JPanel(new BorderLayout());
    String[] cols = {"ID", "Title", "Genre", "Rating"};
    DefaultTableModel model = new DefaultTableModel(cols, 0);
    
    // Load data
    try (BufferedReader br = new BufferedReader(new FileReader("data/movies.txt"))) {
        String line;
        while ((line = br.readLine()) != null) model.addRow(line.split(","));
    } catch (IOException e) { e.printStackTrace(); }
    
    JTable table = new JTable(model);
    table.setDefaultEditor(Object.class, null);
    
    // Add Sorting & Filtering
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);
    
    // Search UI
    JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JTextField txtFilter = new JTextField(15);
    filterPanel.add(new JLabel("Search:"));
    filterPanel.add(txtFilter);
    
    // Filter logic
    txtFilter.addKeyListener(new java.awt.event.KeyAdapter() {
        public void keyReleased(java.awt.event.KeyEvent e) {
            String text = txtFilter.getText();
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    });
    
    panel.add(filterPanel, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    
    JButton btnDetails = new JButton("View Details");
    btnDetails.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row != -1) {
            // Get the actual model index in case the table was sorted
            int modelRow = table.convertRowIndexToModel(row);
            showMovieDetails(model, modelRow);
        }
    });
    panel.add(btnDetails, BorderLayout.SOUTH);
    return panel;
}

private void showMovieDetails(DefaultTableModel model, int row) {
    JDialog dialog = new JDialog(this, "Movie Details", true);
    dialog.setUndecorated(true); // Gives it that modern, frameless look
    
    JPanel content = new JPanel();
    content.setBackground(new Color(30, 30, 30));
    content.setBorder(BorderFactory.createLineBorder(new Color(0, 229, 255), 2));
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

    // Header
    JLabel title = new JLabel("MOVIE DETAILS");
    title.setForeground(new Color(0, 229, 255));
    title.setFont(new Font("Impact", Font.BOLD, 22));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    
    // Data Fields
    content.add(Box.createRigidArea(new Dimension(0, 20))); // Padding
    content.add(title);
    content.add(Box.createRigidArea(new Dimension(0, 15)));
    
    content.add(createStyledLabel("ID: " + model.getValueAt(row, 0)));
    content.add(createStyledLabel("Title: " + model.getValueAt(row, 1)));
    content.add(createStyledLabel("Genre: " + model.getValueAt(row, 2)));
    content.add(createStyledLabel("Rating: " + model.getValueAt(row, 3)));
    
    content.add(Box.createRigidArea(new Dimension(0, 20)));

    // Custom Styled Close Button
    JButton btnClose = new JButton("CLOSE");
    btnClose.setAlignmentX(Component.CENTER_ALIGNMENT);
    btnClose.setBackground(new Color(0, 229, 255));
    btnClose.setForeground(Color.BLACK);
    btnClose.setFocusPainted(false);
    btnClose.setFont(new Font("SansSerif", Font.BOLD, 12));
    btnClose.addActionListener(e -> dialog.dispose());
    
    content.add(btnClose);
    content.add(Box.createRigidArea(new Dimension(0, 15)));

    dialog.add(content);
    dialog.setSize(300, 300);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
}

private JLabel createStyledLabel(String text) {
    JLabel l = new JLabel(text);
    l.setForeground(Color.WHITE);
    l.setAlignmentX(Component.CENTER_ALIGNMENT);
    return l;
}

// Initial screen to select a show and seats
private JPanel createUserBookingTab() {
    JPanel container = new JPanel(new BorderLayout());
    String[] columns = {"Show ID", "Movie", "Screen", "Time", "Seats"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    
    try (BufferedReader br = new BufferedReader(new FileReader("data/showtimes.txt"))) {
        String line;
        while ((line = br.readLine()) != null) model.addRow(line.split(","));
    } catch (IOException e) { e.printStackTrace(); }
    
    JTable table = new JTable(model);
    JButton btnSelect = new JButton("Select This Show to Book");
    
    btnSelect.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row != -1) {
            String showID = (String) model.getValueAt(row, 0);
            int capacity = Integer.parseInt((String) model.getValueAt(row, 4));
            
            container.removeAll();
            container.add(createDynamicBookingTab(showID, capacity));
            container.revalidate();
            container.repaint();
        }
    });
    
    container.add(new JScrollPane(table), BorderLayout.CENTER);
    container.add(btnSelect, BorderLayout.SOUTH);
    return container;
}
private JPanel createDynamicBookingTab(String showID, int totalSeats) {
    JPanel panel = new JPanel(new BorderLayout());
    JPanel seatPanel = new JPanel(new GridLayout(0, 10, 5, 5));
    java.util.List<String> bookedSeats = getBookedSeats(showID);

    for (int i = 1; i <= totalSeats; i++) {
        String seatLabel = "Seat " + i;
        JToggleButton btnSeat = new JToggleButton(seatLabel);
        if (bookedSeats.contains(seatLabel)) {
            btnSeat.setEnabled(false);
            btnSeat.setBackground(Color.DARK_GRAY);
        } else {
            btnSeat.setBackground(new Color(50, 205, 50));
            btnSeat.addActionListener(e -> btnSeat.setBackground(btnSeat.isSelected() ? Color.RED : new Color(50, 205, 50)));
        }
        seatPanel.add(btnSeat);
    }
    
    JButton btnConfirm = new JButton("Confirm & Pay");
    btnConfirm.addActionListener(e -> {
        java.util.List<String> selected = new java.util.ArrayList<>();
        for (java.awt.Component c : seatPanel.getComponents()) {
            if (c instanceof JToggleButton && ((JToggleButton)c).isSelected()) selected.add(((JToggleButton)c).getText());
        }

        if (!selected.isEmpty() && showPaymentDialog(selected.size())) {
            saveBooking(showID, selected);
            panel.removeAll();
            panel.add(new JLabel("<html><h1 style='color:green;'>Booking Confirmed!</h1></html>", JLabel.CENTER));
            panel.revalidate();
            if (transactionModel != null) refreshTransactionData(username);
        }
    });

    panel.add(new JScrollPane(seatPanel), BorderLayout.CENTER);
    panel.add(btnConfirm, BorderLayout.SOUTH);
    return panel;
}

private java.util.List<String> getBookedSeats(String showID) {
    java.util.List<String> booked = new java.util.ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader("data/bookings.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            if (data.length >= 4 && data[2].equals(showID)) {
                booked.add(data[3]);
            }
        }
    } catch (IOException e) { System.err.println("Error reading bookings: " + e.getMessage()); }
    return booked;
}

private double getDiscountFactor() {
    // Assuming format: DISCOUNT_NAME,0.85 (15% off)
    try (BufferedReader br = new BufferedReader(new FileReader("data/pricing.txt"))) {
        String line = br.readLine();
        if (line != null) return Double.parseDouble(line.split(",")[1]);
    } catch (Exception e) { return 1.0; }
    return 1.0;
}

private boolean showPaymentDialog(int seatCount) {
    double finalPrice = (seatCount * 10.00) * getDiscountFactor();
    JDialog dialog = new JDialog(this, "Secure Checkout", true);
    dialog.setLayout(new java.awt.GridBagLayout());
    java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
    gbc.gridx = 0; gbc.insets = new java.awt.Insets(10, 10, 10, 10);

    dialog.add(new JLabel("<html><h2 style='color:#2c3e50;'>Order Summary</h2></html>"), gbc);
    dialog.add(new JLabel("Seats: " + seatCount), gbc);
    dialog.add(new JLabel("Total: $" + String.format("%.2f", finalPrice)), gbc);

    JButton btnPay = new JButton("Pay Securely");
    final boolean[] confirmed = {false};
    btnPay.addActionListener(e -> { confirmed[0] = true; dialog.dispose(); });
    dialog.add(btnPay, gbc);
    dialog.setSize(300, 250);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
    return confirmed[0];
}

private void saveBooking(String showID, java.util.List<String> seats) {
    String txnID = "TXN-" + System.currentTimeMillis();
    double totalAmount = (seats.size() * 10.00) * getDiscountFactor();

    try (BufferedWriter bwBooking = new BufferedWriter(new FileWriter("data/bookings.txt", true));
         BufferedWriter bwBilling = new BufferedWriter(new FileWriter("data/billing.txt", true))) {
        for (String seat : seats) {
            bwBooking.write(txnID + "," + (username != null ? username : "Guest") + "," + showID + "," + seat + "\n");
        }
        bwBilling.write(txnID + "," + (username != null ? username : "Guest") + "," + totalAmount + ",SUCCESS\n");
    } catch (IOException e) { e.printStackTrace(); }
}

// 3. My Receipts (Filtered by username)

private JPanel createUserTransactionTab(String username) {
    JPanel panel = new JPanel(new BorderLayout());
    // All fields included
    String[] cols = {"TXN ID", "User", "Show ID", "Movie", "Screen", "Time", "Seat", "Amount", "Status"};
    transactionModel = new DefaultTableModel(cols, 0);
    
    refreshTransactionData(username);
    
    JTable table = new JTable(transactionModel);
    table.setDefaultEditor(Object.class, null); 
    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    return panel;
}

private void refreshTransactionData(String username) {
    if (transactionModel == null) return;
    transactionModel.setRowCount(0);

    // 1. Map Shows: <ShowID, FullShowInfoArray>
    java.util.Map<String, String[]> showMap = new java.util.HashMap<>();
    try (BufferedReader br = new BufferedReader(new FileReader("data/showtimes.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            if (data.length >= 5) showMap.put(data[0].trim(), data);
        }
    } catch (IOException e) { e.printStackTrace(); }

    // 2. Map Billing: <TXNID, BillingArray>
    java.util.Map<String, String[]> billingMap = new java.util.HashMap<>();
    try (BufferedReader br = new BufferedReader(new FileReader("data/billing.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            if (data.length >= 4) billingMap.put(data[0].trim(), data);
        }
    } catch (IOException e) { e.printStackTrace(); }

    // 3. Merge Bookings + Shows + Billing
    try (BufferedReader br = new BufferedReader(new FileReader("data/bookings.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] bData = line.split(","); // TXN, User, ShowID, Seat
            
            if (bData.length >= 4 && bData[1].trim().equalsIgnoreCase(username.trim())) {
                String txnID = bData[0].trim();
                String showID = bData[2].trim();
                
                if (billingMap.containsKey(txnID) && showMap.containsKey(showID)) {
                    String[] bill = billingMap.get(txnID);
                    String[] show = showMap.get(showID);
                    
                    // Row order: TXN, User, ShowID, Movie, Screen, Time, Seat, Amount, Status
                    transactionModel.addRow(new Object[]{
                        txnID, bData[1], showID, show[1], show[2], show[3], bData[3], bill[2], bill[3]
                    });
                }
            }
        }
    } catch (IOException e) { e.printStackTrace(); }
    
    transactionModel.fireTableDataChanged();
}

// 4. View Offers (Coupon List)
private JPanel createUserOffersTab() {
    JPanel panel = new JPanel(new BorderLayout(10, 10)); // Add gaps
    panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

    // Use JEditorPane or styled JTextPane for HTML support
    javax.swing.JTextPane offerArea = new javax.swing.JTextPane();
    offerArea.setContentType("text/html");
    offerArea.setEditable(false);
    offerArea.setBackground(new Color(245, 245, 245)); // Light gray background

    StringBuilder htmlContent = new StringBuilder(
        "<html><body style='font-family: Arial; padding: 10px;'>" +
        "<h2 style='color: #2c3e50; border-bottom: 2px solid #3498db;'>Current Special Offers</h2>"
    );

    try (BufferedReader br = new BufferedReader(new FileReader("data/pricing.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            // Assuming format: NAME,PERCENTAGE
            String[] parts = line.split(",");
            String deal = parts[0];
            String discount = (parts.length > 1) ? parts[1] : "Special";
            
            htmlContent.append("<div style='background: white; margin-bottom: 10px; padding: 10px; border-left: 5px solid #27ae60;'>" +
                               "<b>" + deal + "</b><br>" +
                               "<span style='color: #e67e22;'>Discount: " + discount + "</span>" +
                               "</div>");
        }
    } catch (IOException e) {
        htmlContent.append("<p>No active offers at the moment.</p>");
    }
    htmlContent.append("</body></html>");
    offerArea.setText(htmlContent.toString());

    panel.add(new JScrollPane(offerArea), BorderLayout.CENTER);
    return panel;
}


    // ==========================================
    // VISUAL GRAPHICAL UI THEME CUSTOMIZATION CORE ENGINE
    // ==========================================
    private void applyThemeStyles() {
        Color bg = isDarkTheme ? DARK_BG : CYBER_BG;
        Color panelColor = isDarkTheme ? DARK_PANEL : CYBER_PANEL;
        Color text = isDarkTheme ? DARK_TEXT : CYBER_TEXT;
        Color accent = isDarkTheme ? DARK_ACCENT : CYBER_ACCENT;

        headerPanel.setBackground(bg);
        titleLabel.setForeground(accent);
        btnTheme.setBackground(accent); btnTheme.setForeground(bg);

        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component tabComponent = tabbedPane.getComponentAt(i);
            if (tabComponent instanceof JPanel) cascadeColors((JPanel) tabComponent, bg, panelColor, text, accent);
        }
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void cascadeColors(JPanel container, Color bg, Color innerPanel, Color text, Color accent) {
        container.setBackground(bg);
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                comp.setBackground(innerPanel);
                cascadeColors((JPanel) comp, bg, innerPanel, text, accent);
            } else if (comp instanceof JLabel) comp.setForeground(text);
            else if (comp instanceof JButton) { comp.setBackground(accent); comp.setForeground(bg); }
        }
    }

    // ==========================================
    // DATA LAYER & PERSISTENT FILE STREAM STORAGE HANDLING
    // ==========================================
    private void loadDataToTable(String filename, DefaultTableModel model) {
        model.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) { model.addRow(line.split(",")); }
        } catch (IOException ignored) {}
    }

    private void saveModelToFile(String filename, DefaultTableModel model) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename, false))) {
            for (int r = 0; r < model.getRowCount(); r++) {
                StringBuilder line = new StringBuilder();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    line.append(model.getValueAt(r, c).toString());
                    if (c < model.getColumnCount() - 1) line.append(",");
                }
                bw.write(line.toString()); bw.newLine();
            }
        } catch (IOException ignored) {}
    }

    private void removeRowByMatch(DefaultTableModel model, int columnIndex, String valueToMatch) {
        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            if (model.getValueAt(i, columnIndex).toString().equalsIgnoreCase(valueToMatch)) {
                model.removeRow(i);
            }
        }
    }

    private void initializeMockFiles() {
        try {
            createIfMissing("data/movies.txt", "M1,Inception,Sci-Fi,8.8\nM2,Gladiator,Action,8.5\nM3,Memento,Mystery,8.4");
            createIfMissing("data/showtimes.txt", "S1,Inception,Screen 1,14:00,100\nS2,Gladiator,Screen 3,19:30,80");
            createIfMissing("data/customers.txt", "U1,Agent_Smith,smith@matrix.io,Active\nU2,Neo_One,neo@zion.net,Privileged");
            createIfMissing("data/bookings.txt", "TXN9901,Agent_Smith,Inception,16.50\nTXN9902,Neo_One,Gladiator,22.00");
            createIfMissing("data/pricing.txt", "T1,Standard Row A-F,12.50\nT2,Luxury VIP Recliner,25.00");
            createIfMissing("data/logs.txt", "[CORE] System security parameters updated successfully.\n[CORE] Secure connection tunnel active.");
            createIfMissing("data/billing.txt", "P001,U1,50.00,SUCCESS\nP002,U2,120.00,PENDING");
        } catch (Exception ignored) {}
    }

    private void createIfMissing(String path, String dataDump) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            try (FileWriter fw = new FileWriter(file)) { fw.write(dataDump); }
        }
    }

        // Helper method to keep code DRY
    private void autoAdd(JPanel p, Component c, int x, int y,    GridBagConstraints gbc) {
        gbc.gridx = x; gbc.gridy = y;
        p.add(c, gbc);
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard("ADMIN", "admin").setVisible(true));
    }
}