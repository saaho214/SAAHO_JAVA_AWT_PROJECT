import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.*;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * A data model class for a User (Admin or Customer).
 * This class is serializable for file I/O.
 */
class User implements Serializable {
    private String username;
    private String password;
    private String type; // "Admin" or "Customer"
    private static final long serialVersionUID = 1L;

    public User(String username, String password, String type) {
        this.username = username;
        this.password = password;
        this.type = type;
    }

    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getType() { return type; }
}

/**
 * A data model class for a Vehicle record.
 * This class is serializable for file I/O.
 */
class Vehicle implements Serializable {
    private String name;
    private String id;
    private String type;
    private String rent;
    private String status; // "Available" or "Booked"
    private static final long serialVersionUID = 1L;

    public Vehicle(String name, String type, String rent) {
        this.name = name;
        this.id = generateId(name);
        this.type = type;
        this.rent = rent;
        this.status = "Available";
    }

    // Constructor for loading from file
    public Vehicle(String name, String id, String type, String rent, String status) {
        this.name = name;
        this.id = id;
        this.type = type;
        this.rent = rent;
        this.status = status;
    }

    // Getters
    public String getName() { return name; }
    public String getId() { return id; }
    public String getType() { return type; }
    public String getRent() { return rent; }
    public String getStatus() { return status; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setRent(String rent) { this.rent = rent; }

    // Generates a unique vehicle ID (e.g., AUDI2025).
    private String generateId(String name) {
        String prefix = name.length() >= 4 ? name.substring(0, 4).toUpperCase() : name.toUpperCase();
        return prefix + Year.now().getValue();
    }
}

/**
 * A data model class for a Booking record.
 * This class is serializable for file I/O.
 */
class Booking implements Serializable {
    private String bookingId;
    private String customerUsername;
    private String vehicleId;
    private String vehicleName;
    private String foodItems;
    private String totalCost;
    private String status; // "Pending" or "Paid"
    private static final long serialVersionUID = 1L;

    public Booking(String bookingId, String customerUsername, String vehicleId, String vehicleName, String foodItems, String totalCost) {
        this.bookingId = bookingId;
        this.customerUsername = customerUsername;
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.foodItems = foodItems;
        this.totalCost = totalCost;
        this.status = "Pending";
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getVehicleId() { return vehicleId; }
    public String getVehicleName() { return vehicleName; }
    public String getFoodItems() { return foodItems; }
    public String getTotalCost() { return totalCost; }
    public String getStatus() { return status; }

    // Setter
    public void setStatus(String status) { this.status = status; }
}

/**
 * Main application class for the Vehicle Management System.
 * Manages all GUI components, user authentication, and file operations.
 */
public class VehicleManagementSystem1 {

    private JFrame mainFrame;
    private JPanel cardPanel;
    private CardLayout cardLayout;

    // In-memory data storage and table models for easy access
    private List<User> users = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();

    private DefaultTableModel userTableModel;
    private DefaultTableModel vehicleTableModel;
    private DefaultTableModel availableVehiclesTableModel;
    private DefaultTableModel myBookingsTableModel;
    private DefaultTableModel allBookingsTableModel;

    private User loggedInUser;

    // Constants for file names
private static final String USERS_FILE = "users.txt";
private static final String VEHICLES_FILE = "vehicles.txt";
private static final String BOOKINGS_FILE = "bookings.txt";

    // Main method to run the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VehicleManagementSystem1().showLoadingScreen());
    }

    public VehicleManagementSystem1() {
        // Load data from files upon application start
        loadData();

        // If no users exist, create a default admin
        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "Admin"));
            saveUsers();
        }

        mainFrame = new JFrame("Vehicle Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Add main panels
        cardPanel.add(createLoginPanel(), "Login");
        cardPanel.add(createRegistrationPanel(), "Registration");

        mainFrame.add(cardPanel);
    }

    /**
     * Shows a loading screen with a progress bar.
     */
    private void showLoadingScreen() {
        JDialog loadingDialog = new JDialog(mainFrame, "Loading...", true);
        loadingDialog.setSize(400, 200);
        loadingDialog.setLocationRelativeTo(null);
        loadingDialog.setLayout(new BorderLayout());
        loadingDialog.getContentPane().setBackground(Color.DARK_GRAY);

        JLabel loadingLabel = new JLabel("Loading System Data...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.BOLD, 18));
        loadingLabel.setForeground(new Color(153, 51, 255)); // Purple

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBackground(Color.WHITE);
        progressBar.setForeground(new Color(153, 51, 255));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.DARK_GRAY);
        panel.add(loadingLabel, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);

        loadingDialog.add(panel);

        // Use a SwingWorker to simulate a background task
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Simulate a 2-second loading process
                Thread.sleep(2000);
                return null;
            }

            @Override
            protected void done() {
                loadingDialog.dispose();
                mainFrame.setVisible(true);
            }
        };

        worker.execute();
        loadingDialog.setVisible(true);
    }

    /**
     * Creates the main login panel.
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Vehicle Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(153, 51, 255)); // Purple
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        JPasswordField passwordField = new JPasswordField(20);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(153, 51, 255));
        loginButton.setForeground(Color.WHITE);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        JButton registerButton = new JButton("New Registration");
        registerButton.setBackground(Color.WHITE);
        registerButton.setForeground(Color.BLACK);
        gbc.gridy = 4;
        panel.add(registerButton, gbc);

        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passwordField.getPassword());
            boolean authenticated = false;
            for (User u : users) {
                if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                    loggedInUser = u;
                    authenticated = true;
                    break;
                }
            }
            if (authenticated) {
                showToast("Login successful!", "Success");
                if (loggedInUser.getType().equals("Admin")) {
                    cardPanel.add(createAdminPanel(), "AdminPanel");
                    cardLayout.show(cardPanel, "AdminPanel");
                } else {
                    cardPanel.add(createUserPanel(), "UserPanel");
                    cardLayout.show(cardPanel, "UserPanel");
                }
            } else {
                showToast("Invalid username or password.", "Error");
            }
        });

        registerButton.addActionListener(e -> cardLayout.show(cardPanel, "Registration"));
        return panel;
    }

    /**
     * Creates the registration panel for new users/admins.
     */
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("New Registration", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(153, 51, 255));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        JPasswordField passwordField = new JPasswordField(20);
        JLabel typeLabel = new JLabel("Account Type:");
        typeLabel.setForeground(Color.WHITE);
        String[] types = {"Customer", "Admin"};
        JComboBox<String> typeComboBox = new JComboBox<>(types);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(typeLabel, gbc);
        gbc.gridx = 1;
        panel.add(typeComboBox, gbc);

        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(153, 51, 255));
        registerButton.setForeground(Color.WHITE);
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);

        JButton backButton = new JButton("Back to Login");
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(Color.BLACK);
        gbc.gridy = 5;
        panel.add(backButton, gbc);

        registerButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passwordField.getPassword());
            String type = (String) typeComboBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                showToast("Username and password cannot be empty.", "Error");
                return;
            }

            boolean userExists = users.stream().anyMatch(u -> u.getUsername().equals(username));
            if (userExists) {
                showToast("Username already exists.", "Error");
            } else {
                users.add(new User(username, password, type));
                saveUsers();
                showToast("Registration successful!", "Success");
                cardLayout.show(cardPanel, "Login");
            }
        });

        backButton.addActionListener(e -> cardLayout.show(cardPanel, "Login"));
        return panel;
    }

    /**
     * Creates the user-mode panel with different functional tabs.
     */
    private JPanel createUserPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(Color.BLACK);

        tabbedPane.addTab("Dashboard", createCustomerDashboardTab());
        tabbedPane.addTab("Book a Vehicle", createBookVehicleTab());
        tabbedPane.addTab("My Bookings", createMyBookingsTab());

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(createMenuBar(), BorderLayout.NORTH);
        userPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(153, 51, 255));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> logout());
        userPanel.add(logoutButton, BorderLayout.SOUTH);

        return userPanel;
    }

    /**
     * Creates the admin-mode panel with tabs for vehicles and users.
     */
    private JPanel createAdminPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(Color.BLACK);

        tabbedPane.addTab("Manage Vehicles", createVehicleManagementTab());
        tabbedPane.addTab("Manage Users", createViewUsersTab());
        tabbedPane.addTab("View All Bookings", createAllBookingsTab());

        JPanel adminPanel = new JPanel(new BorderLayout());
        adminPanel.add(createMenuBar(), BorderLayout.NORTH);
        adminPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(153, 51, 255));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> logout());
        adminPanel.add(logoutButton, BorderLayout.SOUTH);

        return adminPanel;
    }

    /**
     * Creates the menu bar for the main frame.
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(153, 51, 255));

        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(Color.WHITE);
        JMenuItem logoutMenuItem = new JMenuItem("Logout");
        logoutMenuItem.addActionListener(e -> logout());
        fileMenu.add(logoutMenuItem);

        JMenu themeMenu = new JMenu("Theme");
        themeMenu.setForeground(Color.WHITE);
        JMenuItem nimbusItem = new JMenuItem("Nimbus");
        JMenuItem metalItem = new JMenuItem("Metal");
        JMenuItem motifItem = new JMenuItem("Motif");

        nimbusItem.addActionListener(e -> setTheme("javax.swing.plaf.nimbus.NimbusLookAndFeel"));
        metalItem.addActionListener(e -> setTheme("javax.swing.plaf.metal.MetalLookAndFeel"));
        motifItem.addActionListener(e -> setTheme("com.sun.java.swing.plaf.motif.MotifLookAndFeel"));

        themeMenu.add(nimbusItem);
        themeMenu.add(metalItem);
        themeMenu.add(motifItem);

        menuBar.add(fileMenu);
        menuBar.add(themeMenu);
        return menuBar;
    }

    /**
     * Sets the Look and Feel (theme) of the application.
     */
    private void setTheme(String themeClassName) {
        try {
            UIManager.setLookAndFeel(themeClassName);
            SwingUtilities.updateComponentTreeUI(mainFrame);
        } catch (Exception e) {
            showToast("Could not load theme.", "Error");
        }
    }

    /**
     * Creates the customer dashboard tab.
     */
    private JPanel createCustomerDashboardTab() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Welcome, " + loggedInUser.getUsername() + "!", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(153, 51, 255));
        panel.add(title);

        panel.add(createStyledLabel("Account Type: " + loggedInUser.getType()));

        return panel;
    }

    /**
     * Creates a styled JLabel for the UI.
     */
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    /**
     * Creates the tab for booking a vehicle.
     */
    private JPanel createBookVehicleTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Available Vehicles Table
        String[] columnNames = {"ID", "Name", "Type", "Rent", "Status"};
        availableVehiclesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable vehicleTable = new JTable(availableVehiclesTableModel);
        JScrollPane scrollPane = new JScrollPane(vehicleTable);

        // Populate table with available vehicles
        updateAvailableVehiclesTable();

        JPanel bookingPanel = new JPanel(new GridBagLayout());
        bookingPanel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel vehicleIdLabel = createStyledLabel("Vehicle ID:");
        JTextField vehicleIdField = new JTextField(15);
        vehicleIdField.setEditable(false);

        JLabel foodLabel = createStyledLabel("Food Items (Optional):");
        JCheckBox pizzaCheck = new JCheckBox("Pizza (INR 10)");
        pizzaCheck.setBackground(Color.BLACK);
        pizzaCheck.setForeground(Color.WHITE);
        JCheckBox drinksCheck = new JCheckBox("Drinks (INR 5)");
        drinksCheck.setBackground(Color.BLACK);
        drinksCheck.setForeground(Color.WHITE);

        JButton bookButton = new JButton("Book Vehicle");
        bookButton.setBackground(new Color(153, 51, 255));
        bookButton.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; bookingPanel.add(vehicleIdLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; bookingPanel.add(vehicleIdField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; bookingPanel.add(foodLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; bookingPanel.add(pizzaCheck, gbc);
        gbc.gridx = 1; gbc.gridy = 2; bookingPanel.add(drinksCheck, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; bookingPanel.add(bookButton, gbc);

        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = vehicleTable.getSelectedRow();
            if (selectedRow != -1) {
                String id = (String) vehicleTable.getValueAt(selectedRow, 0);
                vehicleIdField.setText(id);
            }
        });

        bookButton.addActionListener(e -> {
            String vehicleId = vehicleIdField.getText();
            if (vehicleId.isEmpty()) {
                showToast("Please select a vehicle to book.", "Error");
                return;
            }

            Vehicle bookedVehicle = vehicles.stream().filter(v -> v.getId().equals(vehicleId)).findFirst().orElse(null);
            if (bookedVehicle == null || bookedVehicle.getStatus().equals("Booked")) {
                showToast("Vehicle is not available.", "Error");
                return;
            }

            double totalCost = Double.parseDouble(bookedVehicle.getRent());
            String foodItems = "";
            if (pizzaCheck.isSelected()) {
                totalCost += 10.0;
                foodItems += "Pizza, ";
            }
            if (drinksCheck.isSelected()) {
                totalCost += 5.0;
                foodItems += "Drinks, ";
            }
            if (foodItems.endsWith(", ")) {
                foodItems = foodItems.substring(0, foodItems.length() - 2);
            }

            // Create a unique booking ID (timestamp-based)
            String bookingId = "BOOK" + System.currentTimeMillis();

            // Create and save the new booking
            Booking newBooking = new Booking(bookingId, loggedInUser.getUsername(), vehicleId, bookedVehicle.getName(), foodItems, String.valueOf(totalCost));
            bookings.add(newBooking);
            saveBookings();

            // Update vehicle status
            bookedVehicle.setStatus("Booked");
            saveVehicles();

            showToast("Booking successful! Total cost: INR " + totalCost, "Success");

            // Refresh all tables to ensure data is updated everywhere
            refreshAllTables();
        });

        panel.add(new JLabel("Available Vehicles", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bookingPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the tab for managing user's bookings.
     */
    private JPanel createMyBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // My Bookings Table
        String[] columnNames = {"Booking ID", "Vehicle Name", "Cost", "Food Items", "Status"};
        myBookingsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable myBookingsTable = new JTable(myBookingsTableModel);
        JScrollPane scrollPane = new JScrollPane(myBookingsTable);

        // Populate table with user's bookings
        updateMyBookingsTable();

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(Color.BLACK);
        JButton payButton = new JButton("Simulate Payment");
        payButton.setBackground(new Color(153, 51, 255));
        payButton.setForeground(Color.WHITE);

        JButton deleteButton = new JButton("Cancel Booking");
        deleteButton.setBackground(Color.WHITE);
        deleteButton.setForeground(Color.BLACK);

        JButton receiptButton = new JButton("Print Receipt");
        receiptButton.setBackground(new Color(153, 51, 255));
        receiptButton.setForeground(Color.WHITE);

        actionPanel.add(payButton);
        actionPanel.add(deleteButton);
        actionPanel.add(receiptButton);

        payButton.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) myBookingsTable.getValueAt(selectedRow, 0);
                Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();
                if (booking.getStatus().equals("Paid")) {
                    showToast("Payment already completed.", "Info");
                } else {
                    booking.setStatus("Paid");
                    saveBookings();
                    // Refresh all tables to ensure data is updated everywhere
                    refreshAllTables();
                    showToast("Payment successful! Booking status updated.", "Success");
                }
            } else {
                showToast("Please select a booking.", "Error");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) myBookingsTable.getValueAt(selectedRow, 0);
                Booking bookingToRemove = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();

                // Set vehicle status back to available
                Vehicle vehicle = vehicles.stream().filter(v -> v.getId().equals(bookingToRemove.getVehicleId())).findFirst().get();
                vehicle.setStatus("Available");

                bookings.remove(bookingToRemove);
                saveBookings();
                saveVehicles();

                // Refresh all tables to ensure data is updated everywhere
                refreshAllTables();
                showToast("Booking canceled successfully.", "Success");
            } else {
                showToast("Please select a booking to cancel.", "Error");
            }
        });

        receiptButton.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) myBookingsTable.getValueAt(selectedRow, 0);
                Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();

                String receipt = String.format(
                        "===== Receipt =====\n" +
                                "Booking ID: %s\n" +
                                "Customer: %s\n" +
                                "Vehicle: %s\n" +
                                "Vehicle ID: %s\n" +
                                "Rental Cost: INR %s\n" +
                                "Food Items: %s\n" +
                                "Total Amount: INR %s\n" +
                                "Status: %s\n" +
                                "===================\n",
                        booking.getBookingId(), loggedInUser.getUsername(), booking.getVehicleName(),
                        booking.getVehicleId(), booking.getVehicleName(), booking.getFoodItems(),
                        booking.getTotalCost(), booking.getStatus()
                );

                JTextArea receiptArea = new JTextArea(receipt);
                receiptArea.setEditable(false);
                JOptionPane.showMessageDialog(mainFrame, new JScrollPane(receiptArea), "Booking Receipt", JOptionPane.PLAIN_MESSAGE);
            } else {
                showToast("Please select a booking to print a receipt.", "Error");
            }
        });

        panel.add(new JLabel("My Booking History", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the tab for managing vehicle data (Admin mode).
     */
    private JPanel createVehicleManagementTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table setup
        String[] columnNames = {"ID", "Name", "Type", "Rent", "Status"};
        vehicleTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable vehicleTable = new JTable(vehicleTableModel);
        JScrollPane scrollPane = new JScrollPane(vehicleTable);

        // Sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(vehicleTableModel);
        vehicleTable.setRowSorter(sorter);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.setBackground(Color.BLACK);
        JLabel searchLabel = createStyledLabel("Search by Name:");
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(153, 51, 255));
        searchButton.setForeground(Color.WHITE);

        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText, 1)); // Search by name column (index 1)
            }
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // Input and Action Panel for CRUD
        JPanel crudPanel = new JPanel(new GridBagLayout());
        crudPanel.setBackground(Color.BLACK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = createStyledLabel("Name:");
        JTextField nameField = new JTextField(15);
        JLabel typeLabel = createStyledLabel("Type:");
        String[] vehicleTypes = {"Car", "Motorcycle", "Truck"};
        JComboBox<String> typeComboBox = new JComboBox<>(vehicleTypes);
        JLabel rentLabel = createStyledLabel("Rent:");
        JTextField rentField = new JTextField(15);

        JButton addButton = new JButton("Add Vehicle");
        addButton.setBackground(new Color(153, 51, 255));
        addButton.setForeground(Color.WHITE);
        JButton updateButton = new JButton("Update Rent");
        updateButton.setBackground(Color.WHITE);
        updateButton.setForeground(Color.BLACK);
        JButton deleteButton = new JButton("Delete Vehicle");
        deleteButton.setBackground(new Color(255, 51, 51));
        deleteButton.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; crudPanel.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; crudPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; crudPanel.add(typeLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; crudPanel.add(typeComboBox, gbc);
        gbc.gridx = 0; gbc.gridy = 2; crudPanel.add(rentLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; crudPanel.add(rentField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; crudPanel.add(addButton, gbc);
        gbc.gridx = 1; gbc.gridy = 3; crudPanel.add(updateButton, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; crudPanel.add(deleteButton, gbc);

        // CRUD button actions
        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String type = (String) typeComboBox.getSelectedItem();
            String rent = rentField.getText().trim();
            if (name.isEmpty() || rent.isEmpty()) {
                showToast("Name and Rent fields cannot be empty.", "Error");
                return;
            }
            vehicles.add(new Vehicle(name, type, rent));
            saveVehicles();
            showToast("Vehicle added successfully.", "Success");
            // Refresh all tables to ensure data is updated everywhere
            refreshAllTables();
        });

        updateButton.addActionListener(e -> {
            int selectedRow = vehicleTable.getSelectedRow();
            if (selectedRow != -1) {
                String newRent = rentField.getText().trim();
                if (newRent.isEmpty()) {
                    showToast("Please enter a new rent value.", "Error");
                    return;
                }
                Vehicle selectedVehicle = vehicles.get(vehicleTable.convertRowIndexToModel(selectedRow));
                selectedVehicle.setRent(newRent);
                saveVehicles();
                showToast("Vehicle rent updated successfully.", "Success");
                // Refresh all tables to ensure data is updated everywhere
                refreshAllTables();
            } else {
                showToast("Please select a vehicle to update.", "Error");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = vehicleTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = vehicleTable.convertRowIndexToModel(selectedRow);
                vehicles.remove(modelRow);
                saveVehicles();
                showToast("Vehicle deleted successfully.", "Success");
                // Refresh all tables to ensure data is updated everywhere
                refreshAllTables();
            } else {
                showToast("Please select a vehicle to delete.", "Error");
            }
        });

        updateVehicleTable();
        panel.add(new JLabel("Vehicle Management", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(crudPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the tab for viewing and managing users (Admin mode).
     */
    private JPanel createViewUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Users Table
        String[] columnNames = {"Username","Password","Type"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable userTable = new JTable(userTableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);

        // Sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(userTableModel);
        userTable.setRowSorter(sorter);

        // Delete User button
        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(Color.BLACK);
        JButton deleteUserButton = new JButton("Delete User");
        deleteUserButton.setBackground(new Color(255, 51, 51));
        deleteUserButton.setForeground(Color.WHITE);

        deleteUserButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = userTable.convertRowIndexToModel(selectedRow);
                User selectedUser = users.get(modelRow);
                if (selectedUser.getType().equals("Admin")) {
                    showToast("Cannot delete an Admin account.", "Error");
                    return;
                }
                users.remove(modelRow);
                saveUsers();
                showToast("User deleted successfully.", "Success");
                // Refresh all tables to ensure data is updated everywhere
                refreshAllTables();
            } else {
                showToast("Please select a user to delete.", "Error");
            }
        });

        actionPanel.add(deleteUserButton);

        updateUserTable();

        panel.add(new JLabel("System Users", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the tab for viewing all booking history (Admin mode).
     */
    private JPanel createAllBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // All Bookings Table
        String[] columnNames = {"Booking ID", "Customer", "Vehicle Name", "Cost", "Status"};
        allBookingsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable allBookingsTable = new JTable(allBookingsTableModel);
        JScrollPane scrollPane = new JScrollPane(allBookingsTable);

        // Sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(allBookingsTableModel);
        allBookingsTable.setRowSorter(sorter);

        // Action Panel
        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(Color.BLACK);
        JButton changeStatusButton = new JButton("Change Status to Paid");
        changeStatusButton.setBackground(new Color(153, 51, 255));
        changeStatusButton.setForeground(Color.WHITE);

        changeStatusButton.addActionListener(e -> {
            int selectedRow = allBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) allBookingsTable.getValueAt(selectedRow, 0);
                Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();

                if (booking.getStatus().equals("Paid")) {
                    showToast("Booking is already paid.", "Info");
                } else {
                    booking.setStatus("Paid");
                    saveBookings();
                    showToast("Booking status updated to Paid.", "Success");
                    refreshAllTables();
                }
            } else {
                showToast("Please select a booking to update.", "Error");
            }
        });

        actionPanel.add(changeStatusButton);

        updateAllBookingsTable();

        panel.add(new JLabel("All Booking History", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Centralized method to refresh all tables.
     */
    private void refreshAllTables() {
        updateAvailableVehiclesTable();
        updateVehicleTable();
        updateMyBookingsTable();
        updateAllBookingsTable();
        updateUserTable();
    }

    /**
     * Populates the vehicles table model with available vehicles.
     */
    private void updateAvailableVehiclesTable() {
        if (availableVehiclesTableModel == null) return;
        availableVehiclesTableModel.setRowCount(0); // Clear existing data
        for (Vehicle v : vehicles) {
            if (v.getStatus().equals("Available")) {
                availableVehiclesTableModel.addRow(new Object[]{
                        v.getId(),
                        v.getName(),
                        v.getType(),
                        "INR " + v.getRent(),
                        v.getStatus()
                });
            }
        }
    }

    /**
     * Populates the vehicle table model.
     */
    private void updateVehicleTable() {
        if (vehicleTableModel == null) return;
        vehicleTableModel.setRowCount(0); // Clear existing data
        for (Vehicle v : vehicles) {
            vehicleTableModel.addRow(new Object[]{
                    v.getId(),
                    v.getName(),
                    v.getType(),
                    "INR " + v.getRent(),
                    v.getStatus()
            });
        }
    }

    /**
     * Populates the users table model.
     */
    private void updateUserTable() {
        if (userTableModel == null) return;
        userTableModel.setRowCount(0); // Clear existing data
        for (User u : users) {
            userTableModel.addRow(new Object[]{
                    u.getUsername(),
                    u.getPassword(),
                    u.getType()
            });
        }
    }

    /**
     * Populates the user's personal bookings table.
     */
    private void updateMyBookingsTable() {
        if (myBookingsTableModel == null) return;
        myBookingsTableModel.setRowCount(0); // Clear existing data
        bookings.stream()
                .filter(b -> b.getCustomerUsername().equals(loggedInUser.getUsername()))
                .forEach(b -> myBookingsTableModel.addRow(new Object[]{
                        b.getBookingId(),
                        b.getVehicleName(),
                        "INR " + b.getTotalCost(),
                        b.getFoodItems(),
                        b.getStatus()
                }));
    }

    /**
     * Populates the all bookings table for admin.
     */
    private void updateAllBookingsTable() {
        if (allBookingsTableModel == null) return;
        allBookingsTableModel.setRowCount(0); // Clear existing data
        bookings.forEach(b -> allBookingsTableModel.addRow(new Object[]{
                b.getBookingId(),
                b.getCustomerUsername(),
                b.getVehicleName(),
                "INR " + b.getTotalCost(),
                b.getStatus()
        }));
    }

    /**
     * Displays a custom toast message.
     */
    private void showToast(String message, String type) {
        JWindow toast = new JWindow(mainFrame);
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createLineBorder(new Color(153, 51, 255)));
        panel.setBackground(Color.DARK_GRAY);
        JLabel label = new JLabel(message, SwingConstants.CENTER);

        if (type.equals("Success")) {
            label.setForeground(new Color(51, 255, 51)); // Green
        } else if (type.equals("Error")) {
            label.setForeground(new Color(255, 51, 51)); // Red
        } else {
            label.setForeground(Color.WHITE);
        }

        panel.add(label);
        toast.setContentPane(panel);
        toast.pack();

        // Position the toast
        int x = mainFrame.getX() + (mainFrame.getWidth() - toast.getWidth()) / 2;
        int y = mainFrame.getY() + mainFrame.getHeight() - toast.getHeight() - 50;
        toast.setLocation(x, y);

        toast.setVisible(true);

        // Fade out and close after 3 seconds
        new Timer(3000, e -> toast.dispose()).start();
    }

    /**
     * Logs the user out and returns to the login screen.
     */
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(mainFrame, "Are you sure you want to log out?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loggedInUser = null;
            cardPanel.removeAll();
            cardPanel.add(createLoginPanel(), "Login");
            cardLayout.show(cardPanel, "Login");
            mainFrame.revalidate();
            mainFrame.repaint();
            showToast("Logged out successfully.", "Info");
        }
    }

    /**
     * Loads all data from files.
     */
    private void loadData() {
        loadUsers();
        loadVehicles();
        loadBookings();
    }

    /**
     * Loads the list of users from a file.
     */
private void loadUsers() {
    users = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {

        String line;

        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");

            if (data.length == 3) {
                users.add(new User(
                    data[0],
                    data[1],
                    data[2]
                ));
            }
        }

    } catch (FileNotFoundException e) {
        users = new ArrayList<>();

    } catch (IOException e) {
        users = new ArrayList<>();
    }
}

    /**
     * Saves the list of users to a file.
     */
private void saveUsers() {
    try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE))) {

        for (User u : users) {
            bw.write(
                u.getUsername() + "," +
                u.getPassword() + "," +
                u.getType()
            );
            bw.newLine();
        }

    } catch (IOException e) {
        showToast("Error saving users data.", "Error");
    }
}

    /**
     * Loads the list of vehicles from a file.
     */
   private void loadVehicles() {

    vehicles = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(VEHICLES_FILE))) {

        String line;

        while ((line = br.readLine()) != null) {

            String[] data = line.split(",");

            if (data.length == 5) {

                vehicles.add(new Vehicle(
                    data[0],
                    data[1],
                    data[2],
                    data[3],
                    data[4]
                ));
            }
        }

    } catch (FileNotFoundException e) {
        vehicles = new ArrayList<>();

    } catch (IOException e) {
        vehicles = new ArrayList<>();
    }
}

    /**
     * Saves the list of vehicles to a file.
     */
private void saveVehicles() {
    try (BufferedWriter bw = new BufferedWriter(new FileWriter(VEHICLES_FILE))) {

        for (Vehicle v : vehicles) {
            bw.write(
                v.getId() + "," +
                v.getName() + "," +
                v.getType() + "," +
                v.getRent() + "," +
                v.getStatus()
            );

            bw.newLine();
        }

    } catch (IOException e) {
        showToast("Error saving vehicles data.", "Error");
    }
}

    /**
     * Loads the list of bookings from a file.
     */
private void loadBookings() {

    bookings = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {

        String line;

        while ((line = br.readLine()) != null) {

            String[] data = line.split(",");

            if (data.length == 6) {

                bookings.add(new Booking(
                    data[0],
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    data[5]
                ));
            }
        }

    } catch (FileNotFoundException e) {
        bookings = new ArrayList<>();

    } catch (IOException e) {
        bookings = new ArrayList<>();
    }
}

    /**
     * Saves the list of bookings to a file.
     */
   private void saveBookings() {

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE))) {

        for (Booking b : bookings) {

            bw.write(
                b.getBookingId() + "," +
                b.getCustomerUsername() + "," +
                b.getVehicleName() + "," +
                b.getTotalCost() + "," +
                b.getFoodItems() + "," +
                b.getStatus()
            );

            bw.newLine();
        }

    } catch (IOException e) {
        showToast("Error saving bookings data.", "Error");
    }
}
}
