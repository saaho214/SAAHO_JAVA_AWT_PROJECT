import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class MovieTicketSystem1 extends JFrame implements ActionListener {

    // --- UI Constants & Components ---
    private static final Color PRIMARY_ORANGE = new Color(255, 140, 0); // Dark Orange
    private static final Color ACCENT_ORANGE = new Color(255, 165, 0); // Orange
    private static final Color TEXT_BLACK = new Color(30, 30, 30);
    private static final Color BACKGROUND_WHITE = new Color(245, 245, 245);
    private static final Color PURE_WHITE = Color.WHITE;
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 14);

    private JPanel mainPanel;
    private CardLayout cardLayout;

    // Login and registration components
    private JToggleButton modeToggle;
    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JTextField regNameField;
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JComboBox<String> regRoleChoice;

    // Admin dashboard components
    private JTable movieTable, userTable, bookingTable;
    private DefaultTableModel movieTableModel, userTableModel, bookingTableModel;
    private JTextField movieTitleField, movieGenreField, moviePriceField, movieSeatsField;
    private JDialog movieDialog;

    // User dashboard components
    private JPanel userMoviesPanel;

    // Data stores
    private Map<String, User> users = new HashMap<>();
    private Map<String, Movie> movies = new HashMap<>();
    private Map<String, Booking> bookings = new HashMap<>();
    private User loggedInUser;

    // --- File Paths ---
    private static final String USERS_FILE = "users.dat";
    private static final String MOVIES_FILE = "movies.dat";
    private static final String BOOKINGS_FILE = "bookings.dat";

    public MovieTicketSystem1() {
        // Set a nice look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        loadData();

        setTitle("Movie Ticket System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 800));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);

        // Add the main views to the CardLayout
        mainPanel.add(createLoginPanel(), "Login");
        mainPanel.add(createRegistrationPanel(), "Register");

        cardLayout.show(mainPanel, "Login");
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- UI Panel Creation Methods ---

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(TEXT_BLACK);
        panel.setBorder(new EmptyBorder(100, 150, 100, 150));

        JLabel titleLabel = new JLabel("Movieplex", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 60));
        titleLabel.setForeground(PRIMARY_ORANGE);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(TEXT_BLACK);
        centerPanel.setBorder(new EmptyBorder(30, 0, 30, 0));

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        modePanel.setBackground(TEXT_BLACK);
        modeToggle = new JToggleButton("User Mode");
        styleToggleButton(modeToggle);
        modeToggle.addActionListener(e -> modeToggle.setText(modeToggle.isSelected() ? "Admin Mode" : "User Mode"));
        modePanel.add(modeToggle);
        centerPanel.add(modePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        loginUsernameField = createStyledTextField();
        loginPasswordField = createStyledPasswordField();

        centerPanel.add(createInputPanel("Username:", loginUsernameField));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(createInputPanel("Password:", loginPasswordField));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(TEXT_BLACK);
        JButton loginButton = createStyledButton("LOGIN");
        loginButton.setActionCommand("LoginSubmit");
        loginButton.addActionListener(this);
        JButton registerButton = createStyledButton("REGISTER");
        registerButton.setActionCommand("ShowRegister");
        registerButton.addActionListener(this);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        centerPanel.add(buttonPanel);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(TEXT_BLACK);
        panel.setBorder(new EmptyBorder(100, 150, 100, 150));

        JLabel titleLabel = new JLabel("New Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(PRIMARY_ORANGE);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(TEXT_BLACK);
        centerPanel.setBorder(new EmptyBorder(30, 0, 30, 0));

        regNameField = createStyledTextField();
        regUsernameField = createStyledTextField();
        regPasswordField = createStyledPasswordField();
        regRoleChoice = new JComboBox<>(new String[]{"User", "Admin"});
        styleComboBox(regRoleChoice);

        centerPanel.add(createInputPanel("Full Name:", regNameField));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Panel for username field and generate button
        JPanel usernamePanel = new JPanel(new BorderLayout(10, 0));
        usernamePanel.setBackground(TEXT_BLACK);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(FONT_PLAIN);
        usernameLabel.setForeground(PURE_WHITE);

        JPanel usernameInputPanel = new JPanel(new BorderLayout(5, 0));
        usernameInputPanel.setBackground(TEXT_BLACK);
        JButton generateBtn = createStyledButton("Generate");
        generateBtn.setFont(FONT_PLAIN);
        generateBtn.setMargin(new Insets(5, 10, 5, 10));
        generateBtn.addActionListener(e -> {
            String name = regNameField.getText();
            if (!name.trim().isEmpty()) {
                String generatedUsername = generateRandomUsername(name);
                regUsernameField.setText(generatedUsername);
            } else {
                showToast("Please enter your name first.");
            }
        });

        usernameInputPanel.add(regUsernameField, BorderLayout.CENTER);
        usernameInputPanel.add(generateBtn, BorderLayout.EAST);

        usernamePanel.add(usernameLabel, BorderLayout.WEST);
        usernamePanel.add(usernameInputPanel, BorderLayout.CENTER);

        centerPanel.add(usernamePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        centerPanel.add(createInputPanel("Password:", regPasswordField));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(createInputPanel("Role:", regRoleChoice));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(TEXT_BLACK);
        JButton regSubmitButton = createStyledButton("Register");
        regSubmitButton.setActionCommand("RegisterSubmit");
        regSubmitButton.addActionListener(this);
        JButton backButton = createStyledButton("Back to Login");
        backButton.setActionCommand("BackToLogin");
        backButton.addActionListener(this);

        buttonPanel.add(regSubmitButton);
        buttonPanel.add(backButton);
        centerPanel.add(buttonPanel);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdminDashboard() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBackground(BACKGROUND_WHITE);
        dashboardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_ORANGE);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel welcomeLabel = new JLabel("Admin Dashboard", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(PURE_WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = createStyledButton("Logout");
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            cardLayout.show(mainPanel, "Login");
            clearFields();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);
        dashboardPanel.add(headerPanel, BorderLayout.NORTH);

        // Main content with tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BACKGROUND_WHITE);
        tabbedPane.setFont(FONT_BOLD);

        tabbedPane.addTab("Manage Movies", createMovieManagementPanel());
        tabbedPane.addTab("Manage Users", createUserManagementPanel());
        tabbedPane.addTab("View Bookings", createBookingHistoryPanel());

        tabbedPane.setSelectedIndex(0);
        dashboardPanel.add(tabbedPane, BorderLayout.CENTER);

        return dashboardPanel;
    }

    private JPanel createMovieManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_WHITE);

        // Movie list table
        movieTableModel = new DefaultTableModel(new String[]{"ID", "Title", "Genre", "Price", "Seats"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        movieTable = new JTable(movieTableModel);
        styleTable(movieTable);
        JScrollPane scrollPane = new JScrollPane(movieTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        controlPanel.setBackground(BACKGROUND_WHITE);

        JButton addBtn = createStyledButton("Add Movie");
        addBtn.addActionListener(e -> showMovieDialog(null));
        JButton updateBtn = createStyledButton("Update Movie");
        updateBtn.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow != -1) {
                String movieId = (String) movieTable.getValueAt(selectedRow, 0);
                showMovieDialog(movieId);
            } else {
                showToast("Please select a movie to update.");
            }
        });
        JButton deleteBtn = createStyledButton("Delete Movie");
        deleteBtn.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow != -1) {
                String movieId = (String) movieTable.getValueAt(selectedRow, 0);
                deleteMovie(movieId);
            } else {
                showToast("Please select a movie to delete.");
            }
        });

        // Search and Sort
        JTextField searchField = createStyledTextField(15);
        JButton searchBtn = createStyledButton("Search");
        searchBtn.addActionListener(e -> updateMovieTable(searchField.getText()));

        String[] sortOptions = {"ID", "Title", "Genre", "Price"};
        JComboBox<String> sortCombo = new JComboBox<>(sortOptions);
        styleComboBox(sortCombo);
        JButton sortBtn = createStyledButton("Sort");
        sortBtn.addActionListener(e -> sortMovies((String) sortCombo.getSelectedItem()));

        controlPanel.add(new JLabel("Search:"));
        controlPanel.add(searchField);
        controlPanel.add(searchBtn);
        controlPanel.add(new JLabel("Sort by:"));
        controlPanel.add(sortCombo);
        controlPanel.add(sortBtn);
        controlPanel.add(addBtn);
        controlPanel.add(updateBtn);
        controlPanel.add(deleteBtn);

        panel.add(controlPanel, BorderLayout.SOUTH);

        updateMovieTable("");
        return panel;
    }

    private void showMovieDialog(String movieId) {
        movieDialog = new JDialog(this, movieId == null ? "Add New Movie" : "Update Movie", true);

        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        movieTitleField = createStyledTextField();
        movieGenreField = createStyledTextField();
        moviePriceField = createStyledTextField();
        movieSeatsField = new JTextField();

        if (movieId != null) {
            Movie movie = movies.get(movieId);
            if (movie != null) {
                movieTitleField.setText(movie.getTitle());
                movieGenreField.setText(movie.getGenre());
                moviePriceField.setText(String.valueOf(movie.getPrice()));
                movieSeatsField.setText(String.valueOf(movie.getAvailableSeats()));
            }
        }

        contentPanel.add(createLabel("Title:"));
        contentPanel.add(movieTitleField);
        contentPanel.add(createLabel("Genre:"));
        contentPanel.add(movieGenreField);
        contentPanel.add(createLabel("Price ($):"));
        contentPanel.add(moviePriceField);
        contentPanel.add(createLabel("Seats:"));
        contentPanel.add(movieSeatsField);

        JButton saveBtn = createStyledButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                String title = movieTitleField.getText();
                String genre = movieGenreField.getText();
                double price = Double.parseDouble(moviePriceField.getText());
                int seats = Integer.parseInt(movieSeatsField.getText());

                if (movieId == null) {
                    addMovie(title, genre, price, seats);
                } else {
                    updateMovie(movieId, title, genre, price, seats);
                }
                movieDialog.dispose();
            } catch (NumberFormatException ex) {
                showToast("Invalid price or seats.");
            }
        });

        contentPanel.add(new JLabel(""));
        contentPanel.add(saveBtn);

        movieDialog.add(contentPanel);
        movieDialog.pack();
        movieDialog.setLocationRelativeTo(this);
        movieDialog.setVisible(true);
    }

    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_WHITE);

        userTableModel = new DefaultTableModel(new String[]{"ID", "Username", "Name", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        styleTable(userTable);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        controlPanel.setBackground(BACKGROUND_WHITE);
        JButton deleteUserBtn = createStyledButton("Delete User");
        deleteUserBtn.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                String userId = (String) userTable.getValueAt(selectedRow, 0);
                deleteUser(userId);
            } else {
                showToast("Please select a user to delete.");
            }
        });

        controlPanel.add(deleteUserBtn);
        panel.add(controlPanel, BorderLayout.SOUTH);

        updateUserTable();
        return panel;
    }

    private JPanel createBookingHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_WHITE);

        bookingTableModel = new DefaultTableModel(new String[]{"ID", "Movie", "User", "Tickets", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingTable = new JTable(bookingTableModel);
        styleTable(bookingTable);
        JScrollPane scrollPane = new JScrollPane(bookingTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        controlPanel.setBackground(BACKGROUND_WHITE);
        JButton deleteBookingBtn = createStyledButton("Delete Booking");
        deleteBookingBtn.addActionListener(e -> {
            int selectedRow = bookingTable.getSelectedRow();
            if (selectedRow != -1) {
                String bookingId = (String) bookingTable.getValueAt(selectedRow, 0);
                deleteBooking(bookingId);
            } else {
                showToast("Please select a booking to delete.");
            }
        });
        controlPanel.add(deleteBookingBtn);
        panel.add(controlPanel, BorderLayout.SOUTH);

        updateBookingTable();
        return panel;
    }

    private JPanel createUserDashboard() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBackground(BACKGROUND_WHITE);
        dashboardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_ORANGE);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel welcomeLabel = new JLabel("Welcome, " + loggedInUser.getName(), SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(PURE_WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = createStyledButton("Logout");
        logoutButton.addActionListener(e -> {
            loggedInUser = null;
            cardLayout.show(mainPanel, "Login");
            clearFields();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);
        dashboardPanel.add(headerPanel, BorderLayout.NORTH);

        // Main content
        userMoviesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        userMoviesPanel.setBackground(BACKGROUND_WHITE);
        JScrollPane scrollPane = new JScrollPane(userMoviesPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dashboardPanel.add(scrollPane, BorderLayout.CENTER);

        updateUserMoviesPanel();

        return dashboardPanel;
    }

    // --- Action Handling ---
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        switch (command) {
            case "LoginSubmit":
                authenticateAndLogin();
                break;
            case "ShowRegister":
                cardLayout.show(mainPanel, "Register");
                clearFields();
                break;
            case "RegisterSubmit":
                handleRegistration();
                break;
            case "BackToLogin":
                cardLayout.show(mainPanel, "Login");
                clearFields();
                break;
        }
    }

    private void authenticateAndLogin() {
        showLoading(true);
        String username = loginUsernameField.getText();
        String password = new String(loginPasswordField.getPassword());
        String intendedRole = modeToggle.isSelected() ? "Admin" : "User";

        User user = users.get(username);

        if (user != null && user.getPassword().equals(password) && user.getRole().equals(intendedRole)) {
            loggedInUser = user;
            if (user.getRole().equals("Admin")) {
                mainPanel.add(createAdminDashboard(), "AdminDashboard");
                cardLayout.show(mainPanel, "AdminDashboard");
            } else {
                mainPanel.add(createUserDashboard(), "UserDashboard");
                cardLayout.show(mainPanel, "UserDashboard");
            }
            showToast("Login successful!");
        } else {
            showToast("Invalid username, password, or role.");
        }
        showLoading(false);
    }

    private void handleRegistration() {
        showLoading(true);
        String name = regNameField.getText();
        String username = regUsernameField.getText();
        String password = new String(regPasswordField.getPassword());
        String role = (String) regRoleChoice.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || users.containsKey(username)) {
            showToast("Registration failed. Username may already exist or fields are empty.");
            showLoading(false);
            return;
        }

        String userId = generateId(name);
        User newUser = new User(userId, username, password, name, role);
        users.put(username, newUser);
        saveUsers();
        showToast("Registration successful!");

        cardLayout.show(mainPanel, "Login");
        clearFields();
        showLoading(false);
    }

    /**
     * Generates a random username based on the full name.
     * The username is a sanitized version of the name with a random 4-digit number appended.
     * @param name The user's full name.
     * @return A randomly generated username.
     */
    private String generateRandomUsername(String name) {
        String sanitizedName = name.replaceAll("\\s", "").toLowerCase();
        Random random = new Random();
        int randomNumber = random.nextInt(9000) + 1000; // Generates a number between 1000 and 9999
        return sanitizedName + randomNumber;
    }

    // --- Admin Functionality ---

    private void updateMovieTable(String query) {
        movieTableModel.setRowCount(0);
        movies.values().stream()
                .filter(m -> m.getTitle().toLowerCase().contains(query.toLowerCase()) || m.getGenre().toLowerCase().contains(query.toLowerCase()))
                .forEach(m -> movieTableModel.addRow(new Object[]{m.getId(), m.getTitle(), m.getGenre(), m.getPrice(), m.getAvailableSeats()}));
    }

    private void sortMovies(String sortBy) {
        List<Movie> movieList = new ArrayList<>(movies.values());

        Comparator<Movie> comparator = null;
        switch (sortBy) {
            case "ID": comparator = Comparator.comparing(Movie::getId); break;
            case "Title": comparator = Comparator.comparing(Movie::getTitle); break;
            case "Genre": comparator = Comparator.comparing(Movie::getGenre); break;
            case "Price": comparator = Comparator.comparing(Movie::getPrice); break;
        }

        if (comparator != null) movieList.sort(comparator);

        movies.clear();
        for (Movie movie : movieList) {
            movies.put(movie.getId(), movie);
        }
        updateMovieTable("");
    }

    private void addMovie(String title, String genre, double price, int seats) {
        String movieId = generateId(title);
        Movie newMovie = new Movie(movieId, title, genre, price, seats);
        movies.put(movieId, newMovie);
        saveMovies();
        updateMovieTable("");
        showToast("Movie added successfully!");
    }

    private void updateMovie(String movieId, String title, String genre, double price, int seats) {
        Movie movie = movies.get(movieId);
        if (movie != null) {
            movie.setTitle(title);
            movie.setGenre(genre);
            movie.setPrice(price);
            movie.setAvailableSeats(seats);
            saveMovies();
            updateMovieTable("");
            showToast("Movie updated successfully!");
        }
    }

    private void deleteMovie(String movieId) {
        int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this movie?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.YES_OPTION) {
            movies.remove(movieId);
            saveMovies();
            updateMovieTable("");
            showToast("Movie deleted successfully!");
        }
    }

    private void updateUserTable() {
        userTableModel.setRowCount(0);
        users.values().forEach(u -> userTableModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getName(), u.getRole()}));
    }

    private void deleteUser(String userId) {
        int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.YES_OPTION) {
            users.values().removeIf(u -> u.getUserId().equals(userId));
            // Also delete their bookings
            bookings.values().removeIf(b -> b.getUserId().equals(userId));
            saveUsers();
            saveBookings();
            updateUserTable();
            showToast("User and their bookings deleted successfully!");
        }
    }

    private void updateBookingTable() {
        bookingTableModel.setRowCount(0);
        bookings.values().forEach(b -> bookingTableModel.addRow(new Object[]{b.getBookingId(), b.getMovieTitle(), b.getUsername(), b.getTickets().size(), b.getStatus()}));
    }

    private void deleteBooking(String bookingId) {
        int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this booking?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.YES_OPTION) {
            bookings.remove(bookingId);
            saveBookings();
            updateBookingTable();
            showToast("Booking deleted successfully!");
        }
    }

    // --- User Functionality ---

    private void updateUserMoviesPanel() {
        userMoviesPanel.removeAll();
        for (Movie movie : movies.values()) {
            JPanel movieCard = new JPanel(new BorderLayout(10, 10));
            movieCard.setBackground(PURE_WHITE);
            movieCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_ORANGE, 2, true),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JLabel titleLabel = new JLabel(movie.getTitle(), SwingConstants.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            titleLabel.setForeground(TEXT_BLACK);

            JLabel detailsLabel = new JLabel("<html>Genre: " + movie.getGenre() + "<br>Price: $" + movie.getPrice() + "<br>Seats: " + movie.getAvailableSeats() + "</html>");
            detailsLabel.setFont(FONT_PLAIN);

            JButton bookBtn = createStyledButton("Book Tickets");
            bookBtn.addActionListener(e -> showBookingDialog(movie));

            movieCard.add(titleLabel, BorderLayout.NORTH);
            movieCard.add(detailsLabel, BorderLayout.CENTER);
            movieCard.add(bookBtn, BorderLayout.SOUTH);
            userMoviesPanel.add(movieCard);
        }
        userMoviesPanel.revalidate();
        userMoviesPanel.repaint();
    }

    private void showBookingDialog(Movie movie) {
        JDialog bookingDialog = new JDialog(this, "Book Tickets for " + movie.getTitle(), true);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBackground(BACKGROUND_WHITE);

        // Seat selection
        JPanel seatPanel = new JPanel(new GridLayout(5, 10, 5, 5));
        seatPanel.setBorder(BorderFactory.createTitledBorder("Select Seats"));
        List<String> selectedSeats = new ArrayList<>();
        int totalSeats = movie.getAvailableSeats();
        for (int i = 1; i <= Math.min(50, totalSeats); i++) {
            JToggleButton seatButton = new JToggleButton(String.valueOf(i));
            seatButton.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            styleSeatButton(seatButton);
            seatButton.addActionListener(e -> {
                if (seatButton.isSelected()) {
                    selectedSeats.add(seatButton.getText());
                } else {
                    selectedSeats.remove(seatButton.getText());
                }
            });
            seatPanel.add(seatButton);
        }

        // Food items
        JPanel foodPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        foodPanel.setBorder(BorderFactory.createTitledBorder("Add Food Items"));
        Map<String, JSpinner> foodSpinners = new LinkedHashMap<>();
        Map<String, Double> foodPrices = new HashMap<>();
        foodPrices.put("Popcorn", 5.0);
        foodPrices.put("Soda", 3.0);
        foodPrices.put("Nachos", 6.5);

        for (String food : foodPrices.keySet()) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            itemPanel.add(new JLabel(food + " ($" + foodPrices.get(food) + "):"));
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
            foodSpinners.put(food, spinner);
            itemPanel.add(spinner);
            foodPanel.add(itemPanel);
        }

        mainContent.add(seatPanel, BorderLayout.CENTER);
        mainContent.add(foodPanel, BorderLayout.EAST);

        // Final booking button
        JButton bookBtn = createStyledButton("Confirm Booking & Pay");
        bookBtn.addActionListener(e -> {
            if (selectedSeats.isEmpty()) {
                showToast("Please select at least one seat.");
                return;
            }

            int numTickets = selectedSeats.size();
            double ticketTotal = numTickets * movie.getPrice();
            double foodTotal = 0;
            Map<String, Integer> foodItems = new HashMap<>();
            for (Map.Entry<String, JSpinner> entry : foodSpinners.entrySet()) {
                int quantity = (Integer) entry.getValue().getValue();
                if (quantity > 0) {
                    foodItems.put(entry.getKey(), quantity);
                    foodTotal += quantity * foodPrices.get(entry.getKey());
                }
            }

            double total = ticketTotal + foodTotal;

            showToast("Simulating payment...");

            // Payment simulation
            javax.swing.Timer timer = new javax.swing.Timer(1500, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Update movie seats and save booking
                    movie.setAvailableSeats(movie.getAvailableSeats() - numTickets);
                    saveMovies();

                    String bookingId = generateId(loggedInUser.getUserId() + movie.getId());
                    Booking newBooking = new Booking(bookingId, loggedInUser.getUserId(), movie.getTitle(), loggedInUser.getUsername(), total, selectedSeats, foodItems, "Confirmed");
                    bookings.put(bookingId, newBooking);
                    saveBookings();

                    showToast("Transaction successful!");

                    // Generate and show receipt
                    generateReceipt(newBooking);
                    bookingDialog.dispose();
                    updateUserMoviesPanel();
                }
            });
            timer.setRepeats(false);
            timer.start();
        });

        contentPanel.add(mainContent, BorderLayout.CENTER);
        contentPanel.add(bookBtn, BorderLayout.SOUTH);

        bookingDialog.add(contentPanel);
        bookingDialog.pack();
        bookingDialog.setLocationRelativeTo(this);
        bookingDialog.setVisible(true);
    }

    private void generateReceipt(Booking booking) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("================ RECEIPT ================\n");
        receipt.append("Booking ID: ").append(booking.getBookingId()).append("\n");
        receipt.append("Customer: ").append(booking.getUsername()).append("\n");
        receipt.append("Movie: ").append(booking.getMovieTitle()).append("\n");
        receipt.append("---------------------------------------\n");
        receipt.append("Tickets:\n");
        receipt.append("  Seats: ").append(String.join(", ", booking.getTickets())).append("\n");
        receipt.append("  Ticket Price: $").append(String.format("%.2f", booking.getTotalAmount() / booking.getTickets().size())).append("\n");
        receipt.append("---------------------------------------\n");
        if (!booking.getFoodItems().isEmpty()) {
            receipt.append("Food Items:\n");
            booking.getFoodItems().forEach((food, qty) -> receipt.append("  ").append(food).append(" x ").append(qty).append("\n"));
            receipt.append("---------------------------------------\n");
        }
        receipt.append("Total Amount: $").append(String.format("%.2f", booking.getTotalAmount())).append("\n");
        receipt.append("Status: ").append(booking.getStatus()).append("\n");
        receipt.append("=======================================\n");

        JTextArea receiptArea = new JTextArea(receipt.toString());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(receiptArea);

        JOptionPane.showMessageDialog(this, scrollPane, "Booking Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    // --- Helper Methods ---

    private void clearFields() {
        loginUsernameField.setText("");
        loginPasswordField.setText("");
        regNameField.setText("");
        regUsernameField.setText("");
        regPasswordField.setText("");
    }

    private String generateId(String name) {
        String prefix = name.length() >= 4 ? name.substring(0, 4) : name;
        String year = String.valueOf(LocalDate.now().getYear());
        return prefix.toLowerCase().replaceAll("\\s", "") + year + "_" + UUID.randomUUID().toString().substring(0, 4);
    }

    private void showToast(String message) {
        JDialog toastDialog = new JDialog(this, "", false);
        toastDialog.setLayout(new BorderLayout());
        toastDialog.setUndecorated(true);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(30, 30, 30, 200));
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(label);

        toastDialog.add(panel);
        toastDialog.pack();
        int x = getX() + (getWidth() - toastDialog.getWidth()) / 2;
        int y = getY() + getHeight() - toastDialog.getHeight() - 50;
        toastDialog.setLocation(x, y);
        toastDialog.setVisible(true);

        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> toastDialog.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private void showLoading(boolean show) {
        if (show) {
            JDialog loadingDialog = new JDialog(this, "Loading...", false);
            loadingDialog.setLayout(new BorderLayout());
            loadingDialog.setUndecorated(true);
            loadingDialog.setBackground(new Color(0, 0, 0, 0));

            JPanel panel = new JPanel();
            panel.setBackground(new Color(30, 30, 30, 200));
            panel.setBorder(new EmptyBorder(20, 40, 20, 40));

            JLabel label = new JLabel("Loading...", SwingConstants.CENTER);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Segoe UI", Font.BOLD, 16));
            panel.add(label);

            loadingDialog.add(panel);
            loadingDialog.pack();
            loadingDialog.setLocationRelativeTo(this);
            loadingDialog.setVisible(true);
            mainPanel.putClientProperty("loadingDialog", loadingDialog);
        } else {
            JDialog loadingDialog = (JDialog) mainPanel.getClientProperty("loadingDialog");
            if (loadingDialog != null) {
                loadingDialog.dispose();
            }
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_PLAIN);
        label.setForeground(TEXT_BLACK); // Change label color for better contrast
        return label;
    }

    private JTextField createStyledTextField() {
        return createStyledTextField(20);
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_PLAIN);
        field.setForeground(TEXT_BLACK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_ORANGE, 2),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(FONT_PLAIN);
        field.setForeground(TEXT_BLACK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_ORANGE, 2),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, PRIMARY_ORANGE, PURE_WHITE);
        return button;
    }

    private void styleButton(AbstractButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(FONT_BOLD);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bg.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bg);
            }
        });
    }

    private void styleToggleButton(JToggleButton button) {
        button.setBackground(TEXT_BLACK);
        button.setForeground(PRIMARY_ORANGE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_ORANGE, 2),
                new EmptyBorder(10, 20, 10, 20)));
    }

    private void styleSeatButton(JToggleButton button) {
        button.setBackground(ACCENT_ORANGE.brighter());
        button.setForeground(TEXT_BLACK);
        button.setBorder(BorderFactory.createLineBorder(PRIMARY_ORANGE, 1));
        button.setPreferredSize(new Dimension(50, 40));
        button.addActionListener(e -> {
            if (button.isSelected()) {
                button.setBackground(PRIMARY_ORANGE);
            } else {
                button.setBackground(ACCENT_ORANGE.brighter());
            }
        });
    }

    private void styleTable(JTable table) {
        table.getTableHeader().setBackground(TEXT_BLACK);
        table.getTableHeader().setForeground(PRIMARY_ORANGE);
        table.getTableHeader().setFont(FONT_BOLD);
        table.setBackground(PURE_WHITE);
        table.setForeground(TEXT_BLACK);
        table.setFont(FONT_PLAIN);
        table.setRowHeight(25);
        table.setSelectionBackground(ACCENT_ORANGE);
        table.setSelectionForeground(PURE_WHITE);
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_PLAIN);
        combo.setBackground(PURE_WHITE);
        combo.setForeground(TEXT_BLACK);
    }

    private JPanel createInputPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(TEXT_BLACK);

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_PLAIN);
        label.setForeground(PURE_WHITE);

        panel.add(label, BorderLayout.WEST);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    // --- File Handling ---

    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            users = (HashMap<String, User>) ois.readObject();
        } catch (FileNotFoundException e) {
            // Create default admin and user if file not found
            if (users.isEmpty()) {
                users.put("admin", new User(generateId("Admin"), "admin", "admin123", "Admin", "Admin"));
                users.put("user", new User(generateId("User"), "user", "user123", "User", "User"));
                saveUsers();
            }
        } catch (ClassNotFoundException e) {
            // Create default admin and user if file not found
            if (users.isEmpty()) {
                users.put("admin", new User(generateId("Admin"), "admin", "admin123", "Admin", "Admin"));
                users.put("user", new User(generateId("User"), "user", "user123", "User", "User"));
                saveUsers();
            }
        } catch (IOException e) {
            // Create default admin and user if file not found
            if (users.isEmpty()) {
                users.put("admin", new User(generateId("Admin"), "admin", "admin123", "Admin", "Admin"));
                users.put("user", new User(generateId("User"), "user", "user123", "User", "User"));
                saveUsers();
            }
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(MOVIES_FILE))) {
            movies = (HashMap<String, Movie>) ois.readObject();
        } catch (FileNotFoundException e) {
            // File will be created on first save
        } catch (ClassNotFoundException e) {
            // File will be created on first save
        } catch (IOException e) {
            // File will be created on first save
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BOOKINGS_FILE))) {
            bookings = (HashMap<String, Booking>) ois.readObject();
        } catch (FileNotFoundException e) {
            // File will be created on first save
        } catch (ClassNotFoundException e) {
            // File will be created on first save
        } catch (IOException e) {
            // File will be created on first save
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            showToast("Error saving users: " + e.getMessage());
        }
    }

    private void saveMovies() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(MOVIES_FILE))) {
            oos.writeObject(movies);
        } catch (IOException e) {
            showToast("Error saving movies: " + e.getMessage());
        }
    }

    private void saveBookings() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BOOKINGS_FILE))) {
            oos.writeObject(bookings);
        } catch (IOException e) {
            showToast("Error saving bookings: " + e.getMessage());
        }
    }

    // --- Data Classes (Serializable) ---

    static class User implements Serializable {
        private String userId, username, password, name, role;
        public User(String id, String username, String password, String name, String role) {
            this.userId = id; this.username = username; this.password = password; this.name = name; this.role = role;
        }
        public String getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getName() { return name; }
        public String getRole() { return role; }
    }

    static class Movie implements Serializable {
        private String movieId, title, genre;
        private double price;
        private int availableSeats;
        public Movie(String id, String title, String genre, double price, int seats) {
            this.movieId = id; this.title = title; this.genre = genre; this.price = price; this.availableSeats = seats;
        }
        public String getId() { return movieId; }
        public String getTitle() { return title; }
        public String getGenre() { return genre; }
        public double getPrice() { return price; }
        public int getAvailableSeats() { return availableSeats; }
        public void setTitle(String title) { this.title = title; }
        public void setGenre(String genre) { this.genre = genre; }
        public void setPrice(double price) { this.price = price; }
        public void setAvailableSeats(int seats) { this.availableSeats = seats; }
    }

    static class Booking implements Serializable {
        private String bookingId, userId, movieTitle, username, status;
        private double totalAmount;
        private List<String> tickets;
        private Map<String, Integer> foodItems;
        public Booking(String id, String user, String movie, String username, double total, List<String> tickets, Map<String, Integer> food, String status) {
            this.bookingId = id; this.userId = user; this.movieTitle = movie; this.username = username; this.totalAmount = total; this.tickets = tickets; this.foodItems = food; this.status = status;
        }
        public String getBookingId() { return bookingId; }
        public String getUserId() { return userId; }
        public String getMovieTitle() { return movieTitle; }
        public String getUsername() { return username; }
        public double getTotalAmount() { return totalAmount; }
        public List<String> getTickets() { return tickets; }
        public Map<String, Integer> getFoodItems() { return foodItems; }
        public String getStatus() { return status; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MovieTicketSystem1::new);
    }
}
