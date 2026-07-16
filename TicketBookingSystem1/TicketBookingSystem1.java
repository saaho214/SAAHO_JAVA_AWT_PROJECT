import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A comprehensive Ticket Booking Management System built with Java Swing.
 * This version includes bug fixes for dropdowns, a more compact UI, and a theme toggle.
 * It also corrects issues with viewing, updating, and deleting bookings.
 */
public class TicketBookingSystem1 extends JFrame implements ActionListener {

    // --- UI Constants for Professional Look ---
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 28);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 14);

    // Color schemes for light and dark themes
    private static final Map<String, Color> LIGHT_THEME = new HashMap<>();
    private static final Map<String, Color> DARK_THEME = new HashMap<>();
    private String currentTheme = "light";

    // --- Data File Paths ---
    private static final String USERS_FILE = "users.txt";
    private static final String TICKETS_FILE = "tickets.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";

    // --- Data Collections (in-memory storage) ---
    private static Map<String, User> users = new HashMap<>();
    private static Map<String, Ticket> tickets = new HashMap<>();
    private static ArrayList<Booking> bookings = new ArrayList<>();

    // Currently logged-in user
    private User currentUser = null;

    // --- GUI Components and Layout ---
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // Login Screen Components
    private JTextField idField;
    private JPasswordField passwordField;

    // Registration Screen Components
    private JTextField regNameField;
    private JTextField regIdField;
    private JPasswordField regPassField;
    private JComboBox<String> regRoleChoice;

    // User Dashboard Components
    private JLabel welcomeLabel;

    // Booking Panel Components
    private JComboBox<String> travelModeChoice;
    private JComboBox<String> originChoice;
    private JComboBox<String> destinationChoice;
    private JTextField passengersField;

    // Admin Panel Components - Declared at the class level
    private JComboBox<String> addModeChoice;
    private JTextField addOriginField;
    private JTextField addDestinationField;
    private JTextField addPriceField;
    private JTextField addSeatsField;
    private JButton viewTicketsButton;

    // UI elements to be styled dynamically
    private JPanel loginPanel, registerPanel, adminPanel, userPanel, bookTicketPanel;

    /**
     * Main constructor for the GUI application.
     */
    public TicketBookingSystem1() {
        super("Ticket Booking Management System");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initializeColorThemes();

        // Load data from files on startup
        loadUsers();
        loadTickets();
        loadBookings();

        // Set up the main window properties
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setResizable(false);
        setLocationRelativeTo(null); // Center the window

        // Create and add all screen panels to the main panel
        loginPanel = createLoginPanel();
        registerPanel = createRegistrationPanel();
        adminPanel = createAdminPanel();
        userPanel = createUserPanel();
        bookTicketPanel = createBookTicketPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registerPanel, "Register");
        mainPanel.add(adminPanel, "Admin");
        mainPanel.add(userPanel, "User");
        mainPanel.add(bookTicketPanel, "BookTicket");

        // Add a top panel for the theme toggle button
        JPanel containerPanel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton themeToggle = new JButton("Toggle Theme");
        themeToggle.addActionListener(e -> toggleTheme());
        styleButton(themeToggle);
        topPanel.add(themeToggle);

        containerPanel.add(topPanel, BorderLayout.NORTH);
        containerPanel.add(mainPanel, BorderLayout.CENTER);

        add(containerPanel);

        // Apply initial theme
        applyTheme(currentTheme);

        // Show the initial screen
        cardLayout.show(mainPanel, "Login");
        setVisible(true);
    }

    // --- Theming Methods ---

    /** Initializes the color maps for light and dark themes. */
    private void initializeColorThemes() {
        // Light Theme Colors
        LIGHT_THEME.put("primary", new Color(52, 152, 219));
        LIGHT_THEME.put("background", new Color(248, 249, 250));
        LIGHT_THEME.put("panel", Color.WHITE);
        LIGHT_THEME.put("text", new Color(44, 62, 80));
        LIGHT_THEME.put("buttonText", Color.WHITE);
        LIGHT_THEME.put("buttonBackground", new Color(52, 152, 219));

        // Dark Theme Colors
        DARK_THEME.put("primary", new Color(137, 207, 240)); // Lighter blue
        DARK_THEME.put("background", new Color(30, 39, 46));
        DARK_THEME.put("panel", new Color(44, 53, 60));
        DARK_THEME.put("text", new Color(236, 240, 241));
        DARK_THEME.put("buttonText", Color.WHITE);
        DARK_THEME.put("buttonBackground", new Color(69, 90, 100));
    }

    /** Toggles the application's theme between light and dark. */
    private void toggleTheme() {
        currentTheme = currentTheme.equals("light") ? "dark" : "light";
        applyTheme(currentTheme);
    }

    /**
     * Applies the specified theme to all relevant UI components.
     * @param themeName "light" or "dark"
     */
    private void applyTheme(String themeName) {
        Map<String, Color> theme = themeName.equals("light") ? LIGHT_THEME : DARK_THEME;

        // Apply colors to all main panels
        mainPanel.setBackground(theme.get("background"));
        loginPanel.setBackground(theme.get("panel"));
        registerPanel.setBackground(theme.get("panel"));
        adminPanel.setBackground(theme.get("background"));
        userPanel.setBackground(theme.get("background"));
        bookTicketPanel.setBackground(theme.get("panel"));

        // Set colors for labels and other components
        for (Component comp : loginPanel.getComponents()) {
            if (comp instanceof JLabel) comp.setForeground(theme.get("text"));
        }
        for (Component comp : registerPanel.getComponents()) {
            if (comp instanceof JLabel) comp.setForeground(theme.get("text"));
        }
        for (Component comp : bookTicketPanel.getComponents()) {
            if (comp instanceof JLabel) comp.setForeground(theme.get("text"));
        }
        welcomeLabel.setForeground(theme.get("primary"));

        // Set panel borders and colors
        adminPanel.setBorder(BorderFactory.createEmptyBorder());
        JComponent[] panels = {loginPanel, registerPanel, bookTicketPanel};
        for (JComponent panel : panels) {
            panel.setBorder(new EmptyBorder(50, 50, 50, 50));
        }

        // Repaint all components to show changes
        SwingUtilities.updateComponentTreeUI(this);
    }

    // --- GUI Panel Creation Methods ---

    /** Creates the login panel with a professional layout. */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginTitle = new JLabel("User Login", SwingConstants.CENTER);
        loginTitle.setFont(TITLE_FONT);

        JLabel idLabel = new JLabel("User ID:");
        idLabel.setFont(LABEL_FONT);
        idField = new JTextField(15);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(LABEL_FONT);
        passwordField = new JPasswordField(15);

        JButton loginButton = new JButton("Login");
        loginButton.setActionCommand("LoginSubmit");
        loginButton.addActionListener(this);
        styleButton(loginButton);

        JButton registerButton = new JButton("New Registration");
        registerButton.setActionCommand("ShowRegister");
        registerButton.addActionListener(this);
        styleButton(registerButton);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; panel.add(loginTitle, gbc);
        gbc.gridy = 1; gbc.gridwidth = 1; panel.add(idLabel, gbc);
        gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(passwordLabel, gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(loginButton, gbc);
        gbc.gridy = 4;
        panel.add(registerButton, gbc);

        return panel;
    }

    /** Creates the registration panel with a professional layout. */
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel regTitle = new JLabel("New User Registration", SwingConstants.CENTER);
        regTitle.setFont(TITLE_FONT);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(LABEL_FONT);
        regNameField = new JTextField(15);

        JLabel idLabel = new JLabel("Suggested ID:");
        idLabel.setFont(LABEL_FONT);
        regIdField = new JTextField(15);
        regIdField.setEditable(false);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(LABEL_FONT);
        regPassField = new JPasswordField(15);

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(LABEL_FONT);
        regRoleChoice = new JComboBox<>(new String[]{"User", "Admin"});

        JButton regSubmitButton = new JButton("Register");
        regSubmitButton.setActionCommand("RegisterSubmit");
        regSubmitButton.addActionListener(this);
        styleButton(regSubmitButton);

        JButton regBackButton = new JButton("Back to Login");
        regBackButton.setActionCommand("BackToLogin");
        regBackButton.addActionListener(this);
        styleButton(regBackButton);

        // Listener to generate ID as the user types
        regNameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateId(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateId(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
            private void updateId() {
                String name = regNameField.getText();
                if (name.length() >= 4) {
                    String id = name.substring(0, 4).toLowerCase() + LocalDate.now().getYear();
                    regIdField.setText(id);
                } else {
                    regIdField.setText("Type at least 4 chars");
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; panel.add(regTitle, gbc);
        gbc.gridy = 1; gbc.gridwidth = 1; panel.add(nameLabel, gbc);
        gbc.gridx = 1; panel.add(regNameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(idLabel, gbc);
        gbc.gridx = 1; panel.add(regIdField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(passwordLabel, gbc);
        gbc.gridx = 1; panel.add(regPassField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; panel.add(roleLabel, gbc);
        gbc.gridx = 1; panel.add(regRoleChoice, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; panel.add(regSubmitButton, gbc);
        gbc.gridy = 6; panel.add(regBackButton, gbc);

        return panel;
    }

    /** Creates a professional admin dashboard panel. */
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));

        // Left side: Admin control buttons
        JPanel controlPanel = new JPanel(new GridLayout(7, 1, 10, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Admin Functions"));

        JButton manageTicketsButton = new JButton("Manage Travel Routes");
        manageTicketsButton.setActionCommand("ManageTickets");
        manageTicketsButton.addActionListener(this);

        JButton viewUsersButton = new JButton("View All Users");
        viewUsersButton.setActionCommand("ViewUsers");
        viewUsersButton.addActionListener(this);

        JButton deleteUsersButton = new JButton("Delete Users");
        deleteUsersButton.setActionCommand("DeleteUsers");
        deleteUsersButton.addActionListener(this);

        JButton viewBookingsButton = new JButton("View All Bookings");
        viewBookingsButton.setActionCommand("ViewBookings");
        viewBookingsButton.addActionListener(this);

        JButton deleteBookingsButton = new JButton("Delete Bookings");
        deleteBookingsButton.setActionCommand("DeleteBookings");
        deleteBookingsButton.addActionListener(this);

        JButton logoutAdminButton = new JButton("Logout");
        logoutAdminButton.setActionCommand("Logout");
        logoutAdminButton.addActionListener(this);

        styleButton(manageTicketsButton);
        styleButton(viewUsersButton);
        styleButton(deleteUsersButton);
        styleButton(viewBookingsButton);
        styleButton(deleteBookingsButton);
        styleButton(logoutAdminButton);

        controlPanel.add(manageTicketsButton);
        controlPanel.add(viewUsersButton);
        controlPanel.add(deleteUsersButton);
        controlPanel.add(viewBookingsButton);
        controlPanel.add(deleteBookingsButton);
        controlPanel.add(logoutAdminButton);

        // Right side: Panel for adding new travel routes
        JPanel addTicketPanel = new JPanel(new GridBagLayout());
        addTicketPanel.setBorder(BorderFactory.createTitledBorder("Add New Travel Route"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Smaller insets for compact look
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addModeChoice = new JComboBox<>(new String[]{"Bus", "Flight","Train"});
        addOriginField = new JTextField(10); // Smaller text field size
        addDestinationField = new JTextField(10);
        addPriceField = new JTextField(10);
        addSeatsField = new JTextField(10);
        JButton addTicketButton = new JButton("Add Route");
        addTicketButton.setActionCommand("AddTicket");
        addTicketButton.addActionListener(this);
        styleButton(addTicketButton);

        gbc.gridx = 0; gbc.gridy = 0; addTicketPanel.add(new JLabel("Mode:"), gbc);
        gbc.gridx = 1; addTicketPanel.add(addModeChoice, gbc);
        gbc.gridx = 0; gbc.gridy = 1; addTicketPanel.add(new JLabel("Origin:"), gbc);
        gbc.gridx = 1; addTicketPanel.add(addOriginField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; addTicketPanel.add(new JLabel("Destination:"), gbc);
        gbc.gridx = 1; addTicketPanel.add(addDestinationField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; addTicketPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1; addTicketPanel.add(addPriceField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; addTicketPanel.add(new JLabel("Total Seats:"), gbc);
        gbc.gridx = 1; addTicketPanel.add(addSeatsField, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; addTicketPanel.add(addTicketButton, gbc);

        panel.add(controlPanel);
        panel.add(addTicketPanel);

        return panel;
    }

    /** Creates a professional user dashboard panel. */
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));

        // Top section for welcome and navigation
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        welcomeLabel = new JLabel("Welcome, User!");
        welcomeLabel.setFont(TITLE_FONT);
        headerPanel.add(welcomeLabel);

        // Main content panel
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 20));

        // Left side: Booking functions
        JPanel bookingPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        bookingPanel.setBorder(BorderFactory.createTitledBorder("Booking Functions"));

        JButton bookTicketButton = new JButton("Book a Ticket");
        bookTicketButton.setActionCommand("ShowBookTicket");
        bookTicketButton.addActionListener(this);

        JButton viewBookingsButton = new JButton("View My Bookings");
        viewBookingsButton.setActionCommand("ViewMyBookings");
        viewBookingsButton.addActionListener(this);

        JButton logoutUserButton = new JButton("Logout");
        logoutUserButton.setActionCommand("Logout");
        logoutUserButton.addActionListener(this);

        styleButton(bookTicketButton);
        styleButton(viewBookingsButton);
        styleButton(logoutUserButton);

        bookingPanel.add(bookTicketButton);
        bookingPanel.add(viewBookingsButton);
        bookingPanel.add(logoutUserButton);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(bookingPanel, BorderLayout.CENTER);

        return panel;
    }

    /** Creates the booking panel with a professional layout. */
private JPanel createBookTicketPanel() {

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(new EmptyBorder(50, 50, 50, 50));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;


    JLabel bookTitle = new JLabel("Book Your Ticket", SwingConstants.CENTER);
    bookTitle.setFont(TITLE_FONT);


    travelModeChoice = new JComboBox<>(new String[]{"Bus", "Plane"});
    originChoice = new JComboBox<>();
    destinationChoice = new JComboBox<>();
    passengersField = new JTextField(10);


    JButton searchButton = new JButton("Search Routes");
    searchButton.setActionCommand("SearchRoutes");
    searchButton.addActionListener(this);
    styleButton(searchButton);


    // Hidden ticket availability button
    viewTicketsButton = new JButton("View Available Tickets");
    viewTicketsButton.setActionCommand("ViewTickets");
    viewTicketsButton.addActionListener(this);
    styleButton(viewTicketsButton);

    // Initially hidden
    viewTicketsButton.setVisible(false);


    JButton backButton = new JButton("Back to Dashboard");
    backButton.setActionCommand("BackToUser");
    backButton.addActionListener(this);
    styleButton(backButton);


    // Update routes when travel mode changes
    travelModeChoice.addActionListener(e -> updateRouteDropdowns());


    // Layout

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    panel.add(bookTitle, gbc);


    gbc.gridwidth = 1;

    gbc.gridx = 0;
    gbc.gridy = 1;
    panel.add(new JLabel("Travel Mode:"), gbc);

    gbc.gridx = 1;
    panel.add(travelModeChoice, gbc);


    gbc.gridx = 0;
    gbc.gridy = 2;
    panel.add(new JLabel("Origin:"), gbc);

    gbc.gridx = 1;
    panel.add(originChoice, gbc);


    gbc.gridx = 0;
    gbc.gridy = 3;
    panel.add(new JLabel("Destination:"), gbc);

    gbc.gridx = 1;
    panel.add(destinationChoice, gbc);


    gbc.gridx = 0;
    gbc.gridy = 4;
    panel.add(new JLabel("No. of Passengers:"), gbc);

    gbc.gridx = 1;
    panel.add(passengersField, gbc);


    gbc.gridx = 0;
    gbc.gridy = 5;
    gbc.gridwidth = 2;
    panel.add(searchButton, gbc);


    // Hidden option slot
    gbc.gridy = 6;
    panel.add(viewTicketsButton, gbc);


    gbc.gridy = 7;
    panel.add(backButton, gbc);


    // Load initial routes
    updateRouteDropdowns();


    return panel;
}


    /** Applies a consistent, professional style to a button. */
    private void styleButton(JButton button) {
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setOpaque(true);
        // Theming will handle colors
    }

    // --- Action Handling ---

    @Override
   public void actionPerformed(ActionEvent e) {

    String command = e.getActionCommand();

    switch (command) {

        case "LoginSubmit":
            handleLogin();
            break;

        case "ShowRegister":
            cardLayout.show(mainPanel, "Register");
            break;

        case "RegisterSubmit":
            handleRegistration();
            break;

        case "BackToLogin":
            cardLayout.show(mainPanel, "Login");
            clearFields();
            break;

        case "Logout":
            currentUser = null;
            cardLayout.show(mainPanel, "Login");
            clearFields();
            break;


        // ADMIN SECTION
        case "ManageTickets":
            showManageTicketsDialog();
            break;

        case "AddTicket":
            handleAddTicket();
            break;

        case "ViewUsers":
            viewAllUsers();
            break;

        case "DeleteUsers":
            deleteUsers();
            break;

        case "ViewBookings":
            viewAllBookings();
            break;

        case "DeleteBookings":
            deleteBookings();
            break;


        // USER SECTION
        case "ShowBookTicket":
            cardLayout.show(mainPanel, "BookTicket");
            updateRouteDropdowns();

            // Hide ticket list button when opening page
            if(viewTicketsButton != null) {
                viewTicketsButton.setVisible(false);
            }
            break;


        case "SearchRoutes":

            // Existing search function
            searchAndBookTicket();

            // Show hidden ticket availability option
            if(viewTicketsButton != null) {
                viewTicketsButton.setVisible(true);
            }

            JOptionPane.showMessageDialog(
                this,
                "Routes searched successfully!"
            );

            break;


        case "ViewTickets":

    JTextArea ticketArea = new JTextArea();
    ticketArea.setEditable(false);
    ticketArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

    StringBuilder data = new StringBuilder();

    for (Ticket t : tickets.values()) {

        if (t.getAvailableSeats() > 0) {

            data.append(
                "Ticket ID       : " + t.getTicketId() +
                "\nTravel Mode     : " + t.getTravelMode() +
                "\nRoute           : " + t.getOrigin() +
                " -> " + t.getDestination() +
                "\nTotal Seats     : " + t.getTotalSeats() +
                "\nAvailable Seats : " + t.getAvailableSeats() +
                "\nPrice           : ₹" + t.getPrice() +
                "\n====================================\n\n"
            );
        }
    }


    if (data.length() == 0) {
        data.append("No tickets available!");
    }


    ticketArea.setText(data.toString());


    // Add scroll bar
    JScrollPane scrollPane = new JScrollPane(ticketArea);

    // Set popup size
    scrollPane.setPreferredSize(new Dimension(600, 400));


    JOptionPane.showMessageDialog(
        this,
        scrollPane,
        "Available Tickets",
        JOptionPane.INFORMATION_MESSAGE
    );

    break;


        case "ViewMyBookings":
            viewMyBookings();
            break;


        case "BackToUser":
            cardLayout.show(mainPanel, "User");
            break;
    }
}

    // --- Business Logic Methods ---

    private void handleLogin() {
        String id = idField.getText();
        String password = new String(passwordField.getPassword());

        if (users.containsKey(id) && users.get(id).getPassword().equals(password)) {
            currentUser = users.get(id);
            if (currentUser.getRole().equals("Admin")) {
                cardLayout.show(mainPanel, "Admin");
            } else {
                welcomeLabel.setText("Welcome, " + currentUser.getName() + "!");
                cardLayout.show(mainPanel, "User");
            }
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid ID or Password.");
        }
    }

    private void handleRegistration() {
        String name = regNameField.getText();
        String id = regIdField.getText();
        String password = new String(regPassField.getPassword());
        String role = (String) regRoleChoice.getSelectedItem();

        if (name.length() < 4 || id.isEmpty() || password.isEmpty() || users.containsKey(id)) {
            JOptionPane.showMessageDialog(this, "Registration failed. Please fill all fields correctly or choose a different name.");
            return;
        }

        User newUser = new User(id, password, name, role);
        users.put(id, newUser);
        saveUsers();
        JOptionPane.showMessageDialog(this, "Registration successful! Your ID is: " + id + ". Please use it to log in.");
        cardLayout.show(mainPanel, "Login");
        clearFields();
    }

    private void handleAddTicket() {
        String mode = (String) addModeChoice.getSelectedItem();
        String origin = addOriginField.getText();
        String destination = addDestinationField.getText();

        try {
            double price = Double.parseDouble(addPriceField.getText());
            int totalSeats = Integer.parseInt(addSeatsField.getText());

            if (origin.isEmpty() || destination.isEmpty() || price <= 0 || totalSeats <= 0) {
                JOptionPane.showMessageDialog(this, "Please fill all fields correctly.");
                return;
            }

            String ticketId = UUID.randomUUID().toString();
            Ticket newTicket = new Ticket(ticketId, mode, origin, destination, totalSeats, totalSeats, price);
            tickets.put(ticketId, newTicket);
            saveTickets();

            JOptionPane.showMessageDialog(this, "Route added successfully!");
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price or seats. Please enter numbers.");
        }
    }

    private void updateRouteDropdowns() {
        String selectedMode = (String) travelModeChoice.getSelectedItem();
        originChoice.removeAllItems();
        destinationChoice.removeAllItems();

        // Populate dropdowns with unique origins and destinations for the selected mode
        tickets.values().stream()
                .filter(t -> t.getTravelMode().equals(selectedMode))
                .map(Ticket::getOrigin)
                .distinct()
                .forEach(originChoice::addItem);

        tickets.values().stream()
                .filter(t -> t.getTravelMode().equals(selectedMode))
                .map(Ticket::getDestination)
                .distinct()
                .forEach(destinationChoice::addItem);
    }

    private void searchAndBookTicket() {
        String selectedMode = (String) travelModeChoice.getSelectedItem();
        String selectedOrigin = (String) originChoice.getSelectedItem();
        String selectedDestination = (String) destinationChoice.getSelectedItem();
        int passengers;

        try {
            passengers = Integer.parseInt(passengersField.getText());
            if (passengers <= 0) {
                JOptionPane.showMessageDialog(this, "Number of passengers must be a positive number.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of passengers.");
            return;
        }

        // Find a matching ticket with enough available seats
        Ticket foundTicket = tickets.values().stream()
                .filter(t -> t.getTravelMode().equals(selectedMode)
                        && t.getOrigin().equals(selectedOrigin)
                        && t.getDestination().equals(selectedDestination)
                        && t.getAvailableSeats() >= passengers)
                .findFirst()
                .orElse(null);

        if (foundTicket != null) {
            // Process the booking
            foundTicket.setAvailableSeats(foundTicket.getAvailableSeats() - passengers);
            saveTickets();

            String bookingId = UUID.randomUUID().toString();
            double totalPrice = foundTicket.getPrice() * passengers;
            Booking newBooking = new Booking(bookingId, currentUser.getId(), selectedMode,
                    selectedOrigin + " to " + selectedDestination,
                    passengers, totalPrice);
            bookings.add(newBooking);
            saveBookings();

            JOptionPane.showMessageDialog(this, "Booking Successful!\n" +
                    "Booking ID: " + bookingId + "\n" +
                    "Total Price: $" + String.format("%.2f", totalPrice));

            generateBill(newBooking, foundTicket);
            cardLayout.show(mainPanel, "User");
        } else {
            JOptionPane.showMessageDialog(this, "No tickets found for the selected route or not enough seats available.");
        }
    }

    private void generateBill(Booking booking, Ticket ticket) {
        JTextArea billText = new JTextArea();
        billText.setEditable(false);
        billText.setFont(new Font("Monospaced", Font.PLAIN, 12));

        String billContent = String.format(
                "========================================\n" +
                        "            TICKET BOOKING BILL         \n" +
                        "========================================\n" +
                        "Booking ID: %s\n" +
                        "User ID: %s\n" +
                        "Name: %s\n" +
                        "----------------------------------------\n" +
                        "Travel Mode: %s\n" +
                        "Route: %s\n" +
                        "Date: %s\n" +
                        "Passengers: %d\n" +
                        "Price per Seat: $%.2f\n" +
                        "----------------------------------------\n" +
                        "Total Amount: $%.2f\n" +
                        "========================================\n",
                booking.getBookingId(),
                booking.getUserId(),
                currentUser.getName(),
                booking.getTravelMode(),
                booking.getRoute(),
                LocalDate.now().toString(),
                booking.getNumSeats(),
                ticket.getPrice(),
                booking.getTotalPrice()
        );
        billText.setText(billContent);
        JOptionPane.showMessageDialog(this, new JScrollPane(billText), "Booking Confirmation & Bill", JOptionPane.PLAIN_MESSAGE);
    }

    private void viewAllUsers() {
        String[] columnNames = {"ID", "Name", "Role"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        users.values().forEach(user -> model.addRow(new Object[]{user.getId(), user.getName(), user.getRole()}));
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JOptionPane.showMessageDialog(this, scrollPane, "All Users", JOptionPane.PLAIN_MESSAGE);
    }

    private void deleteUsers() {
        String[] columnNames = {"ID", "Name", "Role"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        ArrayList<User> userList = users.values().stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .collect(Collectors.toCollection(ArrayList::new));
        for (User user : userList) {
            model.addRow(new Object[]{user.getId(), user.getName(), user.getRole()});
        }
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JButton deleteButton = new JButton("Delete Selected User");
        styleButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String userIdToDelete = (String) model.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete user ID: " + userIdToDelete + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    users.remove(userIdToDelete);
                    saveUsers();
                    model.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "User " + userIdToDelete + " has been deleted.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to delete.");
            }
        });
        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(deleteButton, BorderLayout.SOUTH);
        JDialog dialog = new JDialog(this, "Delete Users", true);
        dialog.add(dialogPanel);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void viewAllBookings() {
        String[] columnNames = {"Booking ID", "User ID", "Mode", "Route", "Passengers", "Price"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookings.forEach(booking -> model.addRow(new Object[]{booking.getBookingId(), booking.getUserId(), booking.getTravelMode(), booking.getRoute(), booking.getNumSeats(), String.format("$%.2f", booking.getTotalPrice())}));
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JOptionPane.showMessageDialog(this, scrollPane, "All Bookings", JOptionPane.PLAIN_MESSAGE);
    }

    private void deleteBookings() {
        String[] columnNames = {"Booking ID", "User ID", "Mode", "Route", "Passengers", "Price"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookings.forEach(booking -> model.addRow(new Object[]{booking.getBookingId(), booking.getUserId(), booking.getTravelMode(), booking.getRoute(), booking.getNumSeats(), String.format("$%.2f", booking.getTotalPrice())}));
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JButton deleteButton = new JButton("Delete Selected Booking");
        styleButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String bookingIdToDelete = (String) model.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete booking ID: " + bookingIdToDelete + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    bookings.removeIf(b -> b.getBookingId().equals(bookingIdToDelete));
                    saveBookings();
                    model.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "Booking " + bookingIdToDelete + " has been deleted.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a booking to delete.");
            }
        });
        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(deleteButton, BorderLayout.SOUTH);
        JDialog dialog = new JDialog(this, "Delete Bookings", true);
        dialog.add(dialogPanel);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void viewMyBookings() {
        String[] columnNames = {"Booking ID", "Mode", "Route", "Passengers", "Price"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        bookings.stream()
                .filter(b -> b.getUserId().equals(currentUser.getId()))
                .forEach(booking -> model.addRow(new Object[]{booking.getBookingId(), booking.getTravelMode(), booking.getRoute(), booking.getNumSeats(), String.format("$%.2f", booking.getTotalPrice())}));
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JButton deleteButton = new JButton("Cancel Selected Booking");
        styleButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String bookingIdToDelete = (String) model.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel booking ID: " + bookingIdToDelete + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    bookings.removeIf(b -> b.getBookingId().equals(bookingIdToDelete));
                    saveBookings();
                    model.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "Booking " + bookingIdToDelete + " has been cancelled.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a booking to cancel.");
            }
        });
        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(deleteButton, BorderLayout.SOUTH);
        JDialog dialog = new JDialog(this, "My Bookings", true);
        dialog.add(dialogPanel);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showManageTicketsDialog() {
        String[] columnNames = {"ID", "Mode", "Origin", "Destination", "Price", "Available Seats"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        tickets.values().forEach(t -> model.addRow(new Object[]{t.getTicketId(), t.getTravelMode(), t.getOrigin(), t.getDestination(), t.getPrice(), t.getAvailableSeats()}));
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JOptionPane.showMessageDialog(this, scrollPane, "Manage Travel Routes", JOptionPane.PLAIN_MESSAGE);
    }

    // --- File Handling Methods ---

    private void loadUsers() {
        try (Scanner scanner = new Scanner(new File(USERS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split(",");
                if (parts.length == 4) {
                    users.put(parts[0], new User(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Users file not found. Creating a new one.");
        }
    }

    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users.values()) {
                writer.println(user.getId() + "," + user.getPassword() + "," + user.getName() + "," + user.getRole());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving user data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTickets() {
        try (Scanner scanner = new Scanner(new File(TICKETS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split(",");
                if (parts.length == 7) {
                    Ticket ticket = new Ticket(parts[0], parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), Double.parseDouble(parts[6]));
                    tickets.put(parts[0], ticket);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Tickets file not found. Creating a new one.");
        }
    }

    private void saveTickets() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TICKETS_FILE))) {
            for (Ticket ticket : tickets.values()) {
                writer.println(ticket.getTicketId() + "," + ticket.getTravelMode() + "," + ticket.getOrigin() + "," + ticket.getDestination() + "," + ticket.getTotalSeats() + "," + ticket.getAvailableSeats() + "," + ticket.getPrice());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving tickets data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBookings() {
        try (Scanner scanner = new Scanner(new File(BOOKINGS_FILE))) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split(",");
                if (parts.length == 6) {
                    Booking booking = new Booking(parts[0], parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), Double.parseDouble(parts[5]));
                    bookings.add(booking);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Bookings file not found. Creating a new one.");
        }
    }

    private void saveBookings() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Booking booking : bookings) {
                writer.println(booking.getBookingId() + "," + booking.getUserId() + "," + booking.getTravelMode() + "," + booking.getRoute() + "," + booking.getNumSeats() + "," + booking.getTotalPrice());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving bookings data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        idField.setText("");
        passwordField.setText("");
        regNameField.setText("");
        regIdField.setText("");
        regPassField.setText("");
        if (addOriginField != null) addOriginField.setText("");
        if (addDestinationField != null) addDestinationField.setText("");
        if (addPriceField != null) addPriceField.setText("");
        if (addSeatsField != null) addSeatsField.setText("");
        passengersField.setText("");
    }

    // --- Model Classes ---

    private static class User {
        private String id;
        private String password;
        private String name;
        private String role;

        public User(String id, String password, String name, String role) {
            this.id = id;
            this.password = password;
            this.name = name;
            this.role = role;
        }

        public String getId() { return id; }
        public String getPassword() { return password; }
        public String getName() { return name; }
        public String getRole() { return role; }
    }

    private static class Ticket {
        private String ticketId;
        private String travelMode;
        private String origin;
        private String destination;
        private int totalSeats;
        private int availableSeats;
        private double price;

        public Ticket(String ticketId, String travelMode, String origin, String destination, int totalSeats, int availableSeats, double price) {
            this.ticketId = ticketId;
            this.travelMode = travelMode;
            this.origin = origin;
            this.destination = destination;
            this.totalSeats = totalSeats;
            this.availableSeats = availableSeats;
            this.price = price;
        }

        public String getTicketId() { return ticketId; }
        public String getTravelMode() { return travelMode; }
        public String getOrigin() { return origin; }
        public String getDestination() { return destination; }
        public int getTotalSeats() { return totalSeats; }
        public int getAvailableSeats() { return availableSeats; }
        public double getPrice() { return price; }
        public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    }

    private static class Booking {
        private String bookingId;
        private String userId;
        private String travelMode;
        private String route;
        private int numSeats;
        private double totalPrice;

        public Booking(String bookingId, String userId, String travelMode, String route, int numSeats, double totalPrice) {
            this.bookingId = bookingId;
            this.userId = userId;
            this.travelMode = travelMode;
            this.route = route;
            this.numSeats = numSeats;
            this.totalPrice = totalPrice;
        }

        public String getBookingId() { return bookingId; }
        public String getUserId() { return userId; }
        public String getTravelMode() { return travelMode; }
        public String getRoute() { return route; }
        public int getNumSeats() { return numSeats; }
        public double getTotalPrice() { return totalPrice; }
    }

    /**
     * Main method to run the application.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicketBookingSystem1::new);
    }
}
