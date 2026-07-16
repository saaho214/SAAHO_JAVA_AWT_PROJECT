import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.time.Year;
import java.util.UUID;

/**
 * Main application class for the Gym Management System.
 * Manages all GUI components and data operations.
 */
public class GymManagementSystem1 {

    private JFrame mainFrame;
    private JPanel cardPanel;
    private CardLayout cardLayout;

    // UI Colors
    private static final Color BLACK = new Color(30, 30, 30);
    private static final Color WHITE = new Color(255, 255, 255);
    private static final Color CYAN = new Color(0, 204, 204);

    // File names
    private static final String USERS_FILE = "users.txt";
    private static final String MEMBERSHIPS_FILE = "memberships.txt";
    private static final String TRAINERS_FILE = "trainers.txt";
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String DIETS_FILE = "diets.txt";

    // In-memory data
    private List<User> users = new ArrayList<>();
    private List<Membership> memberships = new ArrayList<>();
    private List<Trainer> trainers = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private List<DietPlan> dietPlans = new ArrayList<>();

    private User loggedInUser;

    // Table Models
    private DefaultTableModel userTableModel;
    private DefaultTableModel membershipTableModel;
    private DefaultTableModel trainerTableModel;
    private DefaultTableModel roomTableModel;
    private DefaultTableModel userBookingsTableModel;
    private DefaultTableModel allBookingsTableModel;
    private DefaultTableModel allDietPlansTableModel;
    private DefaultTableModel myDietPlansTableModel;

    // JComboBoxes for forms
    private JComboBox<String> trainerComboBox;
    private JComboBox<String> roomComboBox;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GymManagementSystem1().showLoadingScreen());
    }

    public GymManagementSystem1() {
        mainFrame = new JFrame("Gym Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Load data on startup
        loadAllData();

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
        loadingDialog.getContentPane().setBackground(BLACK);

        JLabel loadingLabel = new JLabel("Loading System Data...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.BOLD, 18));
        loadingLabel.setForeground(CYAN);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBackground(WHITE);
        progressBar.setForeground(CYAN);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(BLACK);
        panel.add(loadingLabel, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);

        loadingDialog.add(panel);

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
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Gym Management", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(CYAN);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(WHITE);
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(WHITE);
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
        loginButton.setBackground(CYAN);
        loginButton.setForeground(BLACK);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        JButton registerButton = new JButton("New Registration");
        registerButton.setBackground(WHITE);
        registerButton.setForeground(BLACK);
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
     * Creates the registration panel.
     */
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("New Registration", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(CYAN);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(WHITE);
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(WHITE);
        JPasswordField passwordField = new JPasswordField(20);
        JLabel typeLabel = new JLabel("Account Type:");
        typeLabel.setForeground(WHITE);
        String[] types = {"User", "Admin"};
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
        registerButton.setBackground(CYAN);
        registerButton.setForeground(BLACK);
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);

        JButton backButton = new JButton("Back to Login");
        backButton.setBackground(WHITE);
        backButton.setForeground(BLACK);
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
        tabbedPane.setBackground(WHITE);
        tabbedPane.setForeground(BLACK);

        tabbedPane.addTab("Dashboard", createDashboardTab());
        tabbedPane.addTab("Manage Membership", createMembershipTab());
        tabbedPane.addTab("Book Trainer/Room", createBookingTab());
        tabbedPane.addTab("My Bookings", createMyBookingsTab());
        tabbedPane.addTab("Manage Diet Plan", createUserDietPlanTab());

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(CYAN);
        logoutButton.setForeground(BLACK);
        logoutButton.addActionListener(e -> logout());
        userPanel.add(logoutButton, BorderLayout.SOUTH);

        return userPanel;
    }

    /**
     * Creates the admin-mode panel with different functional tabs.
     */
    private JPanel createAdminPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(WHITE);
        tabbedPane.setForeground(BLACK);

        tabbedPane.addTab("Dashboard", createDashboardTab());
        tabbedPane.addTab("Manage Users", createManageUsersTab());
        tabbedPane.addTab("Manage Trainers", createManageTrainersTab());
        tabbedPane.addTab("Manage Rooms", createManageRoomsTab());
        tabbedPane.addTab("View All Bookings", createAllBookingsTab());
        tabbedPane.addTab("Manage Diet Plans", createAdminDietPlanTab());

        JPanel adminPanel = new JPanel(new BorderLayout());
        adminPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(CYAN);
        logoutButton.setForeground(BLACK);
        logoutButton.addActionListener(e -> logout());
        adminPanel.add(logoutButton, BorderLayout.SOUTH);

        return adminPanel;
    }

    /**
     * Creates the dashboard tab.
     */
    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Welcome, " + loggedInUser.getUsername() + "!", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(CYAN);
        panel.add(title);

        JLabel accountType = new JLabel("Account Type: " + loggedInUser.getType(), SwingConstants.CENTER);
        accountType.setForeground(WHITE);
        panel.add(accountType);

        // Add a motivational quote or something
        JLabel quote = new JLabel("<html><center>The body achieves what the mind believes.</center></html>", SwingConstants.CENTER);
        quote.setFont(new Font("Serif", Font.ITALIC, 16));
        quote.setForeground(new Color(150, 150, 150));
        panel.add(quote);

        return panel;
    }

    /**
     * Creates the Manage Membership tab for users.
     */
    private JPanel createMembershipTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Membership userMembership = memberships.stream()
                .filter(m -> m.getUsername().equals(loggedInUser.getUsername()))
                .findFirst()
                .orElse(null);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Your Membership", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(CYAN);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(title, gbc);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setForeground(WHITE);
        JLabel statusValue = new JLabel(userMembership != null ? "Active" : "Inactive");
        statusValue.setForeground(userMembership != null ? new Color(50, 205, 50) : new Color(255, 69, 0));
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.gridx = 0; formPanel.add(statusLabel, gbc);
        gbc.gridx = 1; formPanel.add(statusValue, gbc);

        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setForeground(WHITE);
        JLabel typeValue = new JLabel(userMembership != null ? userMembership.getType() : "N/A");
        typeValue.setForeground(WHITE);
        gbc.gridy = 2; gbc.gridx = 0; formPanel.add(typeLabel, gbc);
        gbc.gridx = 1; formPanel.add(typeValue, gbc);

        JLabel datesLabel = new JLabel("Dates:");
        datesLabel.setForeground(WHITE);
        JLabel datesValue = new JLabel(userMembership != null ? userMembership.getStartDate() + " to " + userMembership.getEndDate() : "N/A");
        datesValue.setForeground(WHITE);
        gbc.gridy = 3; gbc.gridx = 0; formPanel.add(datesLabel, gbc);
        gbc.gridx = 1; formPanel.add(datesValue, gbc);

        // Options to manage membership
        String[] membershipTypes = {"Standard (29.99/mo)", "Premium (49.99/mo)"};
        JComboBox<String> membershipTypeBox = new JComboBox<>(membershipTypes);
        JButton applyButton = new JButton("Apply for Membership");
        applyButton.setBackground(CYAN);
        applyButton.setForeground(BLACK);

        gbc.gridy = 4; gbc.gridx = 0; formPanel.add(new JLabel("New Membership:"), gbc);
        gbc.gridx = 1; formPanel.add(membershipTypeBox, gbc);
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2; formPanel.add(applyButton, gbc);

        applyButton.addActionListener(e -> {
            String selectedType = (String) membershipTypeBox.getSelectedItem();
            String membershipId = generateId("MEMB");
            String startDate = java.time.LocalDate.now().toString();
            String endDate = java.time.LocalDate.now().plusMonths(1).toString();

            Membership newMembership = new Membership(membershipId, loggedInUser.getUsername(), selectedType.split(" ")[0], startDate, endDate);
            memberships.add(newMembership);
            saveMemberships();
            showToast("Membership applied! Please make a payment.", "Success");
            refreshAllTables();
        });

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the tab for booking trainers/rooms.
     */
    private JPanel createBookingTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel trainerLabel = new JLabel("Select Trainer:");
        trainerLabel.setForeground(WHITE);
        trainerComboBox = new JComboBox<>();
        JLabel roomLabel = new JLabel("Select Room:");
        roomLabel.setForeground(WHITE);
        roomComboBox = new JComboBox<>();

        updateTrainerAndRoomComboBoxes();

        JButton bookButton = new JButton("Book Session");
        bookButton.setBackground(CYAN);
        bookButton.setForeground(BLACK);

        bookButton.addActionListener(e -> {
            String selectedTrainer = (String) trainerComboBox.getSelectedItem();
            String selectedRoom = (String) roomComboBox.getSelectedItem();

            if (selectedTrainer == null || selectedRoom == null) {
                showToast("Please select a trainer and room.", "Error");
                return;
            }

            String trainerId = trainers.stream().filter(t -> t.getName().equals(selectedTrainer)).findFirst().get().getId();
            String roomId = rooms.stream().filter(r -> r.getName().equals(selectedRoom)).findFirst().get().getId();

            String bookingId = generateId("BOOK");
            Booking newBooking = new Booking(bookingId, loggedInUser.getUsername(), trainerId, roomId, "N/A", "N/A", "Pending");
            bookings.add(newBooking);
            saveBookings();
            showToast("Session booked successfully! Awaiting payment.", "Success");
            refreshAllTables();
        });

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(trainerLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(trainerComboBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(roomLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(roomComboBox, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; formPanel.add(bookButton, gbc);

        panel.add(formPanel, BorderLayout.NORTH);
        return panel;
    }

    /**
     * Creates the tab for viewing user's personal bookings.
     */
    private JPanel createMyBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"ID", "Trainer", "Room", "Status"};
        userBookingsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable myBookingsTable = new JTable(userBookingsTableModel);
        JScrollPane scrollPane = new JScrollPane(myBookingsTable);

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(BLACK);
        JButton payButton = new JButton("Simulate Payment (UPI)");
        payButton.setBackground(CYAN);
        payButton.setForeground(BLACK);

        JButton deleteButton = new JButton("Cancel Booking");
        deleteButton.setBackground(new Color(255, 51, 51));
        deleteButton.setForeground(WHITE);

        payButton.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) myBookingsTable.getValueAt(selectedRow, 0);
                Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();
                if (booking.getPaymentStatus().equals("Paid")) {
                    showToast("Payment already completed.", "Info");
                } else {
                    simulatePayment(booking);
                }
            } else {
                showToast("Please select a booking.", "Error");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                int choice = JOptionPane.showConfirmDialog(mainFrame, "Are you sure you want to cancel this booking?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    String bookingId = (String) myBookingsTable.getValueAt(selectedRow, 0);
                    bookings.removeIf(b -> b.getBookingId().equals(bookingId));
                    saveBookings();
                    refreshAllTables();
                    showToast("Booking canceled successfully.", "Success");
                }
            } else {
                showToast("Please select a booking to cancel.", "Error");
            }
        });

        actionPanel.add(payButton);
        actionPanel.add(deleteButton);

        updateUserBookingsTable();

        panel.add(new JLabel("My Bookings", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Creates the tab for managing user's diet plans.
     */
    private JPanel createUserDietPlanTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"ID", "Details"};
        myDietPlansTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable myDietPlanTable = new JTable(myDietPlansTableModel);
        JScrollPane scrollPane = new JScrollPane(myDietPlanTable);

        // Add a "View Details" button to show the full plan in a pop-up
        JButton viewDetailsButton = new JButton("View Full Plan");
        viewDetailsButton.setBackground(CYAN);
        viewDetailsButton.setForeground(BLACK);
        viewDetailsButton.addActionListener(e -> {
            int selectedRow = myDietPlanTable.getSelectedRow();
            if (selectedRow != -1) {
                String planDetails = (String) myDietPlanTable.getValueAt(selectedRow, 1);
                JTextArea textArea = new JTextArea(planDetails);
                textArea.setWrapStyleWord(true);
                textArea.setLineWrap(true);
                textArea.setEditable(false);
                JScrollPane textScrollPane = new JScrollPane(textArea);
                textScrollPane.setPreferredSize(new Dimension(400, 300));
                JOptionPane.showMessageDialog(mainFrame, textScrollPane, "Diet Plan Details", JOptionPane.PLAIN_MESSAGE);
            } else {
                showToast("Please select a plan to view.", "Error");
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(BLACK);
        buttonPanel.add(viewDetailsButton);

        updateUserDietPlansTable();

        panel.add(new JLabel("Your Diet Plans", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the tab for managing users (Admin mode).
     */
    private JPanel createManageUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Users Table
        String[] columnNames = {"Username", "Type"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable userTable = new JTable(userTableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(BLACK);
        JButton deleteUserButton = new JButton("Delete User");
        deleteUserButton.setBackground(new Color(255, 51, 51));
        deleteUserButton.setForeground(WHITE);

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
     * Creates the tab for managing trainers (Admin mode).
     */
    private JPanel createManageTrainersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Trainer Table
        String[] columnNames = {"ID", "Name", "Specialty", "Availability"};
        trainerTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable trainerTable = new JTable(trainerTableModel);
        JScrollPane scrollPane = new JScrollPane(trainerTable);

        // CRUD Panel
        JPanel crudPanel = new JPanel(new GridBagLayout());
        crudPanel.setBackground(BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Name:"); nameLabel.setForeground(WHITE); JTextField nameField = new JTextField(15);
        JLabel specialtyLabel = new JLabel("Specialty:"); specialtyLabel.setForeground(WHITE); JTextField specialtyField = new JTextField(15);
        JLabel availabilityLabel = new JLabel("Availability:"); availabilityLabel.setForeground(WHITE); JCheckBox availabilityBox = new JCheckBox("Available"); availabilityBox.setBackground(BLACK); availabilityBox.setForeground(WHITE);

        JButton addButton = new JButton("Add Trainer"); addButton.setBackground(CYAN); addButton.setForeground(BLACK);
        JButton updateButton = new JButton("Update Trainer"); updateButton.setBackground(WHITE); updateButton.setForeground(BLACK);
        JButton deleteButton = new JButton("Delete Trainer"); deleteButton.setBackground(new Color(255, 51, 51)); deleteButton.setForeground(WHITE);

        gbc.gridx = 0; gbc.gridy = 0; crudPanel.add(nameLabel, gbc); gbc.gridx = 1; crudPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; crudPanel.add(specialtyLabel, gbc); gbc.gridx = 1; crudPanel.add(specialtyField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; crudPanel.add(availabilityLabel, gbc); gbc.gridx = 1; crudPanel.add(availabilityBox, gbc);
        gbc.gridx = 0; gbc.gridy = 3; crudPanel.add(addButton, gbc); gbc.gridx = 1; crudPanel.add(updateButton, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; crudPanel.add(deleteButton, gbc);

        trainerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && trainerTable.getSelectedRow() != -1) {
                int modelRow = trainerTable.convertRowIndexToModel(trainerTable.getSelectedRow());
                Trainer trainer = trainers.get(modelRow);
                nameField.setText(trainer.getName());
                specialtyField.setText(trainer.getSpecialty());
                availabilityBox.setSelected(trainer.isAvailable());
            }
        });

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String specialty = specialtyField.getText().trim();
            if (name.isEmpty() || specialty.isEmpty()) {
                showToast("Name and specialty are required.", "Error");
                return;
            }
            String id = generateId("TRNR");
            trainers.add(new Trainer(id, name, specialty, availabilityBox.isSelected()));
            saveTrainers();
            showToast("Trainer added successfully.", "Success");
            refreshAllTables();
        });

        updateButton.addActionListener(e -> {
            int selectedRow = trainerTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = trainerTable.convertRowIndexToModel(selectedRow);
                Trainer trainer = trainers.get(modelRow);
                trainer.setName(nameField.getText().trim());
                trainer.setSpecialty(specialtyField.getText().trim());
                trainer.setAvailable(availabilityBox.isSelected());
                saveTrainers();
                showToast("Trainer updated successfully.", "Success");
                refreshAllTables();
            } else {
                showToast("Please select a trainer to update.", "Error");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = trainerTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = trainerTable.convertRowIndexToModel(selectedRow);
                trainers.remove(modelRow);
                saveTrainers();
                showToast("Trainer deleted successfully.", "Success");
                refreshAllTables();
            } else {
                showToast("Please select a trainer to delete.", "Error");
            }
        });

        updateTrainerTable();
        panel.add(new JLabel("Trainer Management", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(crudPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Creates the tab for managing rooms (Admin mode).
     */
    private JPanel createManageRoomsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Room Table
        String[] columnNames = {"ID", "Name", "Capacity", "Is Booked"};
        roomTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable roomTable = new JTable(roomTableModel);
        JScrollPane scrollPane = new JScrollPane(roomTable);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(roomTableModel);
        roomTable.setRowSorter(sorter);

        // CRUD Panel
        JPanel crudPanel = new JPanel(new GridBagLayout());
        crudPanel.setBackground(BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Name:"); nameLabel.setForeground(WHITE); JTextField nameField = new JTextField(15);
        JLabel capacityLabel = new JLabel("Capacity:"); capacityLabel.setForeground(WHITE); JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        JButton addButton = new JButton("Add Room"); addButton.setBackground(CYAN); addButton.setForeground(BLACK);
        JButton updateButton = new JButton("Update Room"); updateButton.setBackground(WHITE); updateButton.setForeground(BLACK);
        JButton deleteButton = new JButton("Delete Room"); deleteButton.setBackground(new Color(255, 51, 51)); deleteButton.setForeground(WHITE);

        gbc.gridx = 0; gbc.gridy = 0; crudPanel.add(nameLabel, gbc); gbc.gridx = 1; crudPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; crudPanel.add(capacityLabel, gbc); gbc.gridx = 1; crudPanel.add(capacitySpinner, gbc);
        gbc.gridx = 0; gbc.gridy = 2; crudPanel.add(addButton, gbc); gbc.gridx = 1; crudPanel.add(updateButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; crudPanel.add(deleteButton, gbc);

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && roomTable.getSelectedRow() != -1) {
                int modelRow = roomTable.convertRowIndexToModel(roomTable.getSelectedRow());
                Room room = rooms.get(modelRow);
                nameField.setText(room.getName());
                capacitySpinner.setValue(room.getCapacity());
            }
        });

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            int capacity = (int) capacitySpinner.getValue();
            if (name.isEmpty()) {
                showToast("Name is required.", "Error");
                return;
            }
            String id = generateId("ROOM");
            rooms.add(new Room(id, name, capacity, false));
            saveRooms();
            showToast("Room added successfully.", "Success");
            refreshAllTables();
        });

        updateButton.addActionListener(e -> {
            int selectedRow = roomTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = roomTable.convertRowIndexToModel(selectedRow);
                Room room = rooms.get(modelRow);
                room.setName(nameField.getText().trim());
                room.setCapacity((int) capacitySpinner.getValue());
                saveRooms();
                showToast("Room updated successfully.", "Success");
                refreshAllTables();
            } else {
                showToast("Please select a room to update.", "Error");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = roomTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = roomTable.convertRowIndexToModel(selectedRow);
                rooms.remove(modelRow);
                saveRooms();
                showToast("Room deleted successfully.", "Success");
                refreshAllTables();
            } else {
                showToast("Please select a room to delete.", "Error");
            }
        });

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        searchPanel.setBackground(BLACK);
        JLabel searchLabel = new JLabel("Search Rooms:"); searchLabel.setForeground(WHITE);
        JTextField searchField = new JTextField(15);
        JButton searchButton = new JButton("Search"); searchButton.setBackground(CYAN); searchButton.setForeground(BLACK);

        searchButton.addActionListener(e -> {
            String text = searchField.getText().trim();
            if (text.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1));
            }
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        updateRoomTable();
        panel.add(new JLabel("Room Management", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(crudPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Creates the tab for viewing all bookings (Admin mode).
     */
    private JPanel createAllBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"Booking ID", "Customer", "Trainer", "Room", "Status"};
        allBookingsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable allBookingsTable = new JTable(allBookingsTableModel);
        JScrollPane scrollPane = new JScrollPane(allBookingsTable);

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(BLACK);
        JButton changeStatusButton = new JButton("Change Status to Paid");
        changeStatusButton.setBackground(CYAN);
        changeStatusButton.setForeground(BLACK);
        JButton deleteBookingButton = new JButton("Delete Booking");
        deleteBookingButton.setBackground(new Color(255, 51, 51));
        deleteBookingButton.setForeground(WHITE);

        changeStatusButton.addActionListener(e -> {
            int selectedRow = allBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) allBookingsTable.getValueAt(selectedRow, 0);
                Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().get();
                if (booking.getPaymentStatus().equals("Paid")) {
                    showToast("Booking is already paid.", "Info");
                } else {
                    booking.setPaymentStatus("Paid");
                    saveBookings();
                    showToast("Booking status updated to Paid.", "Success");
                    refreshAllTables();
                }
            } else {
                showToast("Please select a booking to update.", "Error");
            }
        });

        deleteBookingButton.addActionListener(e -> {
            int selectedRow = allBookingsTable.getSelectedRow();
            if (selectedRow != -1) {
                int choice = JOptionPane.showConfirmDialog(mainFrame, "Are you sure you want to delete this booking?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    String bookingId = (String) allBookingsTable.getValueAt(selectedRow, 0);
                    bookings.removeIf(b -> b.getBookingId().equals(bookingId));
                    saveBookings();
                    refreshAllTables();
                    showToast("Booking deleted successfully.", "Success");
                }
            } else {
                showToast("Please select a booking to delete.", "Error");
            }
        });

        actionPanel.add(changeStatusButton);
        actionPanel.add(deleteBookingButton);

        updateAllBookingsTable();

        panel.add(new JLabel("All Booking History", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Creates the tab for managing all diet plans (Admin mode).
     */
    private JPanel createAdminDietPlanTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Diet Plan Table
        String[] columnNames = {"ID", "Username", "Details"};
        allDietPlansTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable dietPlanTable = new JTable(allDietPlansTableModel);
        JScrollPane scrollPane = new JScrollPane(dietPlanTable);

        // CRUD Panel
        JPanel crudPanel = new JPanel(new GridBagLayout());
        crudPanel.setBackground(BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Assign to User:"); userLabel.setForeground(WHITE);
        JComboBox<String> userComboBox = new JComboBox<>();
        List<String> usernames = users.stream().map(User::getUsername).collect(Collectors.toList());
        for (String username : usernames) {
            userComboBox.addItem(username);
        }

        JLabel detailsLabel = new JLabel("Plan Details:"); detailsLabel.setForeground(WHITE);
        JTextArea detailsArea = new JTextArea(5, 20);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setLineWrap(true);
        JScrollPane detailsScrollPane = new JScrollPane(detailsArea);

        JButton saveButton = new JButton("Save Diet Plan"); saveButton.setBackground(CYAN); saveButton.setForeground(BLACK);

        saveButton.addActionListener(e -> {
            String username = (String) userComboBox.getSelectedItem();
            String details = detailsArea.getText();
            if (username == null || details.isEmpty()) {
                showToast("Please select a user and provide plan details.", "Error");
                return;
            }
            String id = generateId("DIET");
            dietPlans.add(new DietPlan(id, username, details));
            saveDietPlans();
            showToast("Diet plan saved successfully.", "Success");
            detailsArea.setText("");
            refreshAllTables();
        });

        gbc.gridx = 0; gbc.gridy = 0; crudPanel.add(userLabel, gbc); gbc.gridx = 1; crudPanel.add(userComboBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1; crudPanel.add(detailsLabel, gbc); gbc.gridx = 1; crudPanel.add(detailsScrollPane, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; crudPanel.add(saveButton, gbc);

        updateAllDietPlansTable();

        panel.add(new JLabel("All Diet Plans", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(crudPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Simulates a 3-step UPI payment process.
     */
    private void simulatePayment(Booking booking) {
        // Step 1: Prompt for payment
        int step1 = JOptionPane.showConfirmDialog(mainFrame, "Simulate UPI payment for this booking?", "Step 1: Confirm Payment", JOptionPane.YES_NO_OPTION);
        if (step1 == JOptionPane.NO_OPTION) return;

        // Step 2: Show processing status
        JDialog processingDialog = new JDialog(mainFrame, "Processing...", true);
        processingDialog.setSize(250, 100);
        processingDialog.setLocationRelativeTo(mainFrame);
        JLabel processingLabel = new JLabel("Processing Transaction...", SwingConstants.CENTER);
        processingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        processingDialog.add(processingLabel);

        Timer timer = new Timer(2000, e -> {
            processingDialog.dispose();

            // Step 3: Show success/failure
            Random rand = new Random();
            boolean success = rand.nextBoolean();
            if (success) {
                booking.setPaymentStatus("Paid");
                saveBookings();
                refreshAllTables();
                showToast("Payment successful! Status updated.", "Success");
                showReceipt(booking);
            } else {
                showToast("Payment failed. Please try again.", "Error");
            }
        });
        timer.setRepeats(false);
        timer.start();
        processingDialog.setVisible(true);
    }

    /**
     * Generates and displays a detailed receipt for a booking.
     */
    private void showReceipt(Booking booking) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("===== Gym Booking Receipt =====\n");
        receipt.append("Booking ID: ").append(booking.getBookingId()).append("\n");
        receipt.append("Customer: ").append(loggedInUser.getUsername()).append("\n");
        receipt.append("--------------------------------\n");

        Trainer trainer = trainers.stream().filter(t -> t.getId().equals(booking.getTrainerId())).findFirst().orElse(null);
        Room room = rooms.stream().filter(r -> r.getId().equals(booking.getRoomId())).findFirst().orElse(null);

        if (trainer != null) receipt.append("Trainer: ").append(trainer.getName()).append("\n");
        if (room != null) receipt.append("Room: ").append(room.getName()).append("\n");

        receipt.append("Booking Date: ").append(booking.getDate()).append("\n");
        receipt.append("Booking Time: ").append(booking.getTime()).append("\n");
        receipt.append("Payment Status: ").append(booking.getPaymentStatus()).append("\n");

        receipt.append("===============================\n");

        JTextArea receiptArea = new JTextArea(receipt.toString());
        receiptArea.setEditable(false);
        JOptionPane.showMessageDialog(mainFrame, new JScrollPane(receiptArea), "Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    // --- Data loading and saving methods ---
    private void loadAllData() {
        loadUsers();
        loadMemberships();
        loadTrainers();
        loadRooms();
        loadBookings();
        loadDietPlans();

        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "Admin"));
            users.add(new User("user1", "user123", "User"));
            saveUsers();
        }
    }

    private void loadUsers() {
        users.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    users.add(new User(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {}
    }

    private void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                writer.write(user.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving user data.", "Error"); }
    }

    private void loadMemberships() {
        memberships.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(MEMBERSHIPS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    memberships.add(new Membership(parts[0], parts[1], parts[2], parts[3], parts[4]));
                }
            }
        } catch (IOException e) {}
    }

    private void saveMemberships() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERSHIPS_FILE))) {
            for (Membership m : memberships) {
                writer.write(m.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving membership data.", "Error"); }
    }

    private void loadTrainers() {
        trainers.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(TRAINERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    trainers.add(new Trainer(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3])));
                }
            }
        } catch (IOException e) {}
    }

    private void saveTrainers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRAINERS_FILE))) {
            for (Trainer t : trainers) {
                writer.write(t.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving trainer data.", "Error"); }
    }

    private void loadRooms() {
        rooms.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(ROOMS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    rooms.add(new Room(parts[0], parts[1], Integer.parseInt(parts[2]), Boolean.parseBoolean(parts[3])));
                }
            }
        } catch (IOException e) {}
    }

    private void saveRooms() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOMS_FILE))) {
            for (Room r : rooms) {
                writer.write(r.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving room data.", "Error"); }
    }

    private void loadBookings() {
        bookings.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 7);
                if (parts.length == 7) {
                    bookings.add(new Booking(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
                }
            }
        } catch (IOException e) {}
    }

    private void saveBookings() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Booking b : bookings) {
                writer.write(b.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving booking data.", "Error"); }
    }

    private void loadDietPlans() {
        dietPlans.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(DIETS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    dietPlans.add(new DietPlan(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {}
    }

    private void saveDietPlans() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DIETS_FILE))) {
            for (DietPlan d : dietPlans) {
                writer.write(d.toString());
                writer.newLine();
            }
        } catch (IOException e) { showToast("Error saving diet data.", "Error"); }
    }

    // --- Table update methods ---
    private void refreshAllTables() {
        if (userTableModel != null) updateUserTable();
        if (membershipTableModel != null) updateMembershipTable();
        if (trainerTableModel != null) updateTrainerTable();
        if (roomTableModel != null) updateRoomTable();
        if (userBookingsTableModel != null) updateUserBookingsTable();
        if (allBookingsTableModel != null) updateAllBookingsTable();
        if (allDietPlansTableModel != null) updateAllDietPlansTable();
        if (myDietPlansTableModel != null) updateUserDietPlansTable();

        updateTrainerAndRoomComboBoxes();
    }

    private void updateUserTable() {
        userTableModel.setRowCount(0);
        for (User user : users) {
            userTableModel.addRow(new Object[]{user.getUsername(), user.getType()});
        }
    }

    private void updateMembershipTable() {
        if (membershipTableModel == null) return;
        membershipTableModel.setRowCount(0);
        for (Membership m : memberships) {
            membershipTableModel.addRow(new Object[]{m.getId(), m.getUsername(), m.getType(), m.getStartDate(), m.getEndDate()});
        }
    }

    private void updateTrainerTable() {
        if (trainerTableModel == null) return;
        trainerTableModel.setRowCount(0);
        for (Trainer t : trainers) {
            trainerTableModel.addRow(new Object[]{t.getId(), t.getName(), t.getSpecialty(), t.isAvailable()});
        }
    }

    private void updateRoomTable() {
        if (roomTableModel == null) return;
        roomTableModel.setRowCount(0);
        for (Room r : rooms) {
            roomTableModel.addRow(new Object[]{r.getId(), r.getName(), r.getCapacity(), r.isBooked()});
        }
    }

    private void updateUserBookingsTable() {
        if (userBookingsTableModel == null || loggedInUser == null) return;
        userBookingsTableModel.setRowCount(0);
        for (Booking booking : bookings) {
            if (booking.getUserId().equals(loggedInUser.getUsername())) {
                String trainerName = trainers.stream().filter(t -> t.getId().equals(booking.getTrainerId())).map(Trainer::getName).findFirst().orElse("N/A");
                String roomName = rooms.stream().filter(r -> r.getId().equals(booking.getRoomId())).map(Room::getName).findFirst().orElse("N/A");
                userBookingsTableModel.addRow(new Object[]{booking.getBookingId(), trainerName, roomName, booking.getPaymentStatus()});
            }
        }
    }

    private void updateAllBookingsTable() {
        if (allBookingsTableModel == null) return;
        allBookingsTableModel.setRowCount(0);
        for (Booking booking : bookings) {
            String trainerName = trainers.stream().filter(t -> t.getId().equals(booking.getTrainerId())).map(Trainer::getName).findFirst().orElse("N/A");
            String roomName = rooms.stream().filter(r -> r.getId().equals(booking.getRoomId())).map(Room::getName).findFirst().orElse("N/A");
            allBookingsTableModel.addRow(new Object[]{booking.getBookingId(), booking.getUserId(), trainerName, roomName, booking.getPaymentStatus()});
        }
    }

    private void updateAllDietPlansTable() {
        if (allDietPlansTableModel == null) return;
        allDietPlansTableModel.setRowCount(0);
        for (DietPlan d : dietPlans) {
            allDietPlansTableModel.addRow(new Object[]{d.getId(), d.getUsername(), d.getDetails()});
        }
    }

    private void updateUserDietPlansTable() {
        if (myDietPlansTableModel == null || loggedInUser == null) return;
        myDietPlansTableModel.setRowCount(0);
        for (DietPlan d : dietPlans) {
            if (d.getUsername().equals(loggedInUser.getUsername())) {
                myDietPlansTableModel.addRow(new Object[]{d.getId(), d.getDetails()});
            }
        }
    }

    private void updateTrainerAndRoomComboBoxes() {
        if (trainerComboBox != null) {
            trainerComboBox.removeAllItems();
            trainers.stream().filter(Trainer::isAvailable).forEach(t -> trainerComboBox.addItem(t.getName()));
        }
        if (roomComboBox != null) {
            roomComboBox.removeAllItems();
            rooms.stream().filter(r -> !r.isBooked()).forEach(r -> roomComboBox.addItem(r.getName()));
        }
    }

    // --- Utility Methods ---
    private String generateId(String prefix) {
        return prefix + "_" + Year.now().getValue() + "_" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private void showToast(String message, String type) {
        JWindow toast = new JWindow(mainFrame);
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createLineBorder(CYAN));
        panel.setBackground(BLACK);
        JLabel label = new JLabel(message, SwingConstants.CENTER);

        if (type.equals("Success")) {
            label.setForeground(CYAN);
        } else if (type.equals("Error")) {
            label.setForeground(new Color(255, 51, 51));
        } else {
            label.setForeground(WHITE);
        }

        panel.add(label);
        toast.setContentPane(panel);
        toast.pack();

        int x = mainFrame.getX() + (mainFrame.getWidth() - toast.getWidth()) / 2;
        int y = mainFrame.getY() + mainFrame.getHeight() - toast.getHeight() - 50;
        toast.setLocation(x, y);

        toast.setVisible(true);

        new Timer(3000, e -> toast.dispose()).start();
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(mainFrame, "Are you sure you want to log out?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loggedInUser = null;
            cardPanel.removeAll();
            cardPanel.add(createLoginPanel(), "Login");
            cardPanel.add(createRegistrationPanel(), "Registration");
            cardLayout.show(cardPanel, "Login");
            mainFrame.revalidate();
            mainFrame.repaint();
            showToast("Logged out successfully.", "Info");
        }
    }
}

// --- Data Models ---
class User {
    private String username;
    private String password;
    private String type;

    public User(String username, String password, String type) {
        this.username = username;
        this.password = password;
        this.type = type;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getType() { return type; }

    @Override
    public String toString() { return username + "," + password + "," + type; }
}

class Membership {
    private String id;
    private String username;
    private String type;
    private String startDate;
    private String endDate;

    public Membership(String id, String username, String type, String startDate, String endDate) {
        this.id = id;
        this.username = username;
        this.type = type;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getType() { return type; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }

    @Override
    public String toString() { return id + "," + username + "," + type + "," + startDate + "," + endDate; }
}

class Trainer {
    private String id;
    private String name;
    private String specialty;
    private boolean isAvailable;

    public Trainer(String id, String name, String specialty, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.isAvailable = isAvailable;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public boolean isAvailable() { return isAvailable; }

    public void setName(String name) { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setAvailable(boolean available) { isAvailable = available; }

    @Override
    public String toString() { return id + "," + name + "," + specialty + "," + isAvailable; }
}

class Room {
    private String id;
    private String name;
    private int capacity;
    private boolean isBooked;

    public Room(String id, String name, int capacity, boolean isBooked) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.isBooked = isBooked;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public boolean isBooked() { return isBooked; }

    public void setName(String name) { this.name = name; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setBooked(boolean booked) { isBooked = booked; }

    @Override
    public String toString() { return id + "," + name + "," + capacity + "," + isBooked; }
}

class Booking {
    private String bookingId;
    private String userId;
    private String trainerId;
    private String roomId;
    private String date;
    private String time;
    private String paymentStatus;

    public Booking(String bookingId, String userId, String trainerId, String roomId, String date, String time, String paymentStatus) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.trainerId = trainerId;
        this.roomId = roomId;
        this.date = date;
        this.time = time;
        this.paymentStatus = paymentStatus;
    }

    public String getBookingId() { return bookingId; }
    public String getUserId() { return userId; }
    public String getTrainerId() { return trainerId; }
    public String getRoomId() { return roomId; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getPaymentStatus() { return paymentStatus; }

    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    @Override
    public String toString() { return bookingId + "," + userId + "," + trainerId + "," + roomId + "," + date + "," + time + "," + paymentStatus; }
}

class DietPlan {
    private String id;
    private String username;
    private String details;

    public DietPlan(String id, String username, String details) {
        this.id = id;
        this.username = username;
        this.details = details;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getDetails() { return details; }

    public void setDetails(String details) { this.details = details; }

    @Override
    public String toString() { return id + "," + username + "," + details; }
}
