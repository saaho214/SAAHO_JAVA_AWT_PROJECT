import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * A simple data model class for a User (Admin or Student).
 * This class is serializable for file I/O.
 */
class User implements Serializable {
    private String username;
    private String password;
    private String type; // "Admin" or "User"
    private static final long serialVersionUID = 1L;

    public User(String username, String password, String type) {
        this.username = username;
        this.password = password;
        this.type = type;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return "Username: " + username + ", Type: " + type;
    }
}

/**
 * A data model class for a Student record.
 * This class is serializable for file I/O.
 */
class Student implements Serializable {
    private String name;
    private String id;
    private String admissionStatus; // "Admitted", "Applied", "Not Admitted"
    private String department;
    private String year;
    private String feeStatus; // "Paid", "Pending"
    private String email;
    private String phone;
    private static final long serialVersionUID = 1L;

    public Student(String name, String email, String phone) {
        this.name = name;
        this.id = generateId(name);
        this.email = email;
        this.phone = phone;
        this.admissionStatus = "Applied";
        this.department = "Not Selected";
        this.year = "Not Selected";
        this.feeStatus = "Pending";
    }

    // Constructor for loading from file
    public Student(String name, String id, String admissionStatus, String department, String year, String feeStatus, String email, String phone) {
        this.name = name;
        this.id = id;
        this.admissionStatus = admissionStatus;
        this.department = department;
        this.year = year;
        this.feeStatus = feeStatus;
        this.email = email;
        this.phone = phone;
    }

    // Getters
    public String getName() { return name; }
    public String getId() { return id; }
    public String getAdmissionStatus() { return admissionStatus; }
    public String getDepartment() { return department; }
    public String getYear() { return year; }
    public String getFeeStatus() { return feeStatus; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    // **NEW SETTERS TO FIX THE ERROR**
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    // Setters for existing fields
    public void setAdmissionStatus(String status) { this.admissionStatus = status; }
    public void setDepartment(String department) { this.department = department; }
    public void setYear(String year) { this.year = year; }
    public void setFeeStatus(String feeStatus) { this.feeStatus = feeStatus; }

    // Generates a unique student ID.
    private String generateId(String name) {
        String prefix = name.length() >= 4 ? name.substring(0, 4).toUpperCase() : name.toUpperCase();
        return prefix + Year.now().getValue();
    }
}

/**
 * Main application class for the Student Management System.
 * Manages all GUI components, user authentication, and file operations.
 */
public class StudentManagementSystem1 {

    private JFrame mainFrame;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTable userTable;
    private DefaultTableModel userTableModel;

    // In-memory data storage
    private List<Student> students = new ArrayList<>();
    private List<User> users = new ArrayList<>();

    private User loggedInUser;

    // Constants for file names
    private static final String USERS_FILE = "users.txt";
    private static final String STUDENTS_FILE = "students.txt";

    // Main method to run the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentManagementSystem1().showLoadingScreen());
    }

    public StudentManagementSystem1() {
        // Load data from files upon application start
        loadUsers();
        loadStudents();

        // If no users exist, create a default admin
        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "Admin"));
            saveUsers();
        }

        mainFrame = new JFrame("Student Record Management System");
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
        loadingDialog.setSize(300, 150);
        loadingDialog.setLocationRelativeTo(null);
        loadingDialog.setLayout(new BorderLayout());

        JLabel loadingLabel = new JLabel("Loading System Data...", SwingConstants.CENTER);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);

        loadingDialog.add(loadingLabel, BorderLayout.CENTER);
        loadingDialog.add(progressBar, BorderLayout.SOUTH);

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
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("System Login", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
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
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        JButton registerButton = new JButton("New Registration");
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
                JOptionPane.showMessageDialog(mainFrame, "Login successful!");
                if (loggedInUser.getType().equals("Admin")) {
                    // Navigate to admin panel
                    cardPanel.add(createAdminPanel(), "AdminPanel");
                    cardLayout.show(cardPanel, "AdminPanel");
                } else {
                    // Navigate to user panel
                    cardPanel.add(createUserPanel(), "UserPanel");
                    cardLayout.show(cardPanel, "UserPanel");
                }
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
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
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("New Registration", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(20);
        JLabel typeLabel = new JLabel("Account Type:");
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
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);

        JButton backButton = new JButton("Back to Login");
        gbc.gridy = 5;
        panel.add(backButton, gbc);

        registerButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passwordField.getPassword());
            String type = (String) typeComboBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Username and password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean userExists = users.stream().anyMatch(u -> u.getUsername().equals(username));
            if (userExists) {
                JOptionPane.showMessageDialog(mainFrame, "Username already exists. Please choose a different one.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                users.add(new User(username, password, type));
                saveUsers();
                JOptionPane.showMessageDialog(mainFrame, "Registration successful!");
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
        // Find the student record associated with the logged-in user
        String userIdPrefix = loggedInUser.getUsername().length() >= 4 ? loggedInUser.getUsername().substring(0, 4).toUpperCase() : loggedInUser.getUsername().toUpperCase();
        String currentYear = String.valueOf(Year.now().getValue());
        Student currentStudent = students.stream()
                .filter(s -> s.getId().startsWith(userIdPrefix) && s.getId().endsWith(currentYear))
                .findFirst()
                .orElse(null);

        // If no student record exists, create a new one.
        if (currentStudent == null) {
            currentStudent = new Student(loggedInUser.getUsername(), "N/A", "N/A");
            students.add(currentStudent);
            saveStudents();
        }

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardTab(currentStudent));
        tabbedPane.addTab("Pay Fees", createPayFeesTab(currentStudent));
        tabbedPane.addTab("Generate Bill", createGenerateBillTab(currentStudent));
        tabbedPane.addTab("Admission/Details", createAdmissionDetailsTab(currentStudent));

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(createMenuBar(), BorderLayout.NORTH);
        userPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        userPanel.add(logoutButton, BorderLayout.SOUTH);

        return userPanel;
    }

    /**
     * Creates the admin-mode panel with tabs for students and users.
     */
    private JPanel createAdminPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Students", createStudentManagementTab());
        tabbedPane.addTab("View Users", createViewUsersTab());

        JPanel adminPanel = new JPanel(new BorderLayout());
        adminPanel.add(createMenuBar(), BorderLayout.NORTH);
        adminPanel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        adminPanel.add(logoutButton, BorderLayout.SOUTH);

        return adminPanel;
    }

    /**
     * Creates the menu bar for the main frame.
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutMenuItem = new JMenuItem("Logout");
        logoutMenuItem.addActionListener(e -> logout());
        fileMenu.add(logoutMenuItem);

        JMenu themeMenu = new JMenu("Theme");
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
            JOptionPane.showMessageDialog(mainFrame, "Could not load theme.", "Theme Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Creates the dashboard tab for the user.
     */
    private JPanel createDashboardTab(Student student) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Welcome, " + student.getName() + "!", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(title);

        panel.add(new JLabel("Your Customer ID: " + student.getId()));
        panel.add(new JLabel("Admission Status: " + student.getAdmissionStatus()));
        panel.add(new JLabel("Department: " + student.getDepartment()));
        panel.add(new JLabel("Year: " + student.getYear()));
        panel.add(new JLabel("Fee Status: " + student.getFeeStatus()));
        panel.add(new JLabel("Email: " + student.getEmail()));
        panel.add(new JLabel("Phone: " + student.getPhone()));

        return panel;
    }

    /**
     * Creates the tab for paying fees.
     */
    private JPanel createPayFeesTab(Student student) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Fee Payment Simulation", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel statusLabel = new JLabel("Current Fee Status: " + student.getFeeStatus());
        gbc.gridy = 1;
        panel.add(statusLabel, gbc);

        JButton payButton = new JButton("Simulate Payment");
        gbc.gridy = 2;
        payButton.addActionListener(e -> {
            if (student.getFeeStatus().equals("Paid")) {
                JOptionPane.showMessageDialog(mainFrame, "Fees are already paid.");
            } else {
                student.setFeeStatus("Paid");
                statusLabel.setText("Current Fee Status: " + student.getFeeStatus());
                JOptionPane.showMessageDialog(mainFrame, "Fee payment simulated successfully!");
                saveStudents();
                updateStudentTable(); // Reflect change on admin side
            }
        });
        panel.add(payButton, gbc);

        return panel;
    }

    /**
     * Creates the tab for generating a bill.
     */
    private JPanel createGenerateBillTab(Student student) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Generate Bill", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        JButton generateButton = new JButton("Generate Tuition Bill");
        gbc.gridy = 1;
        generateButton.addActionListener(e -> {
            JTextArea billArea = new JTextArea(10, 30);
            billArea.setEditable(false);
            String billContent = String.format(
                    "----- Tuition Bill -----\n" +
                            "Student Name: %s\n" +
                            "Student ID: %s\n" +
                            "Department: %s\n" +
                            "Academic Year: %s\n" +
                            "Fee Status: %s\n" +
                            "--------------------------\n" +
                            "Tuition Fee: $5000\n" +
                            "Other Charges: $250\n" +
                            "--------------------------\n" +
                            "Total Amount: $5250\n" +
                            "--------------------------\n",
                    student.getName(), student.getId(), student.getDepartment(), student.getYear(), student.getFeeStatus());

            billArea.setText(billContent);
            JOptionPane.showMessageDialog(mainFrame, new JScrollPane(billArea), "Student Bill", JOptionPane.INFORMATION_MESSAGE);
        });
        panel.add(generateButton, gbc);

        return panel;
    }

    /**
     * Creates the tab for admission and detail selection.
     */
    private JPanel createAdmissionDetailsTab(Student student) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Admission & Details", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        // Populate fields with current student data using getters
        JLabel nameLabel = new JLabel("Full Name:");
        JTextField nameField = new JTextField(student.getName(), 20);
        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(student.getEmail(), 20);
        JLabel phoneLabel = new JLabel("Phone:");
        JTextField phoneField = new JTextField(student.getPhone(), 20);

        String[] departments = {"Computer Science", "Electrical Engineering", "Mechanical Engineering", "Civil Engineering"};
        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        JComboBox<String> deptComboBox = new JComboBox<>(departments);
        JComboBox<String> yearComboBox = new JComboBox<>(years);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; panel.add(nameLabel, gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);
        gbc.gridy = 2; gbc.gridx = 0; panel.add(emailLabel, gbc);
        gbc.gridx = 1; panel.add(emailField, gbc);
        gbc.gridy = 3; gbc.gridx = 0; panel.add(phoneLabel, gbc);
        gbc.gridx = 1; panel.add(phoneField, gbc);

        gbc.gridy = 4; gbc.gridx = 0; panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; panel.add(deptComboBox, gbc);
        gbc.gridy = 5; gbc.gridx = 0; panel.add(new JLabel("Year/Standard:"), gbc);
        gbc.gridx = 1; panel.add(yearComboBox, gbc);

        // Pre-select current values
        deptComboBox.setSelectedItem(student.getDepartment());
        yearComboBox.setSelectedItem(student.getYear());

        JButton submitButton = new JButton("Submit/Update Details");
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        submitButton.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();

            if (newName.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Please fill in all details.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // **UPDATED CODE: Use setter methods instead of direct access**
            student.setName(newName);
            student.setEmail(newEmail);
            student.setPhone(newPhone);
            student.setAdmissionStatus("Admitted");
            student.setDepartment((String) deptComboBox.getSelectedItem());
            student.setYear((String) yearComboBox.getSelectedItem());

            JOptionPane.showMessageDialog(mainFrame, "Details saved successfully!");
            saveStudents();
            updateStudentTable(); // Reflect changes on admin side
        });
        panel.add(submitButton, gbc);

        return panel;
    }

    /**
     * Creates the tab for managing student data (Admin mode).
     */
    private JPanel createStudentManagementTab() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table setup
        String[] columnNames = {"ID", "Name", "Admission Status", "Department", "Year", "Fee Status"};
        studentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Disable editing cells directly
            }
        };
        studentTable = new JTable(studentTableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);

        // Sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(studentTableModel);
        studentTable.setRowSorter(sorter);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (searchText.length() == 0) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText));
            }
        });

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // Action panel for admin actions
        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton updateStatusButton = new JButton("Update Fee Status");
        updateStatusButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(mainFrame, "Please select a student to update.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int modelRow = studentTable.convertRowIndexToModel(selectedRow);
            Student selectedStudent = students.get(modelRow);

            String newStatus = (String) JOptionPane.showInputDialog(
                    mainFrame,
                    "Select new fee status for " + selectedStudent.getName() + ":",
                    "Update Fee Status",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Paid", "Pending"},
                    selectedStudent.getFeeStatus());

            if (newStatus != null) {
                selectedStudent.setFeeStatus(newStatus);
                saveStudents();
                updateStudentTable();
                JOptionPane.showMessageDialog(mainFrame, "Fee status updated successfully!");
            }
        });
        actionPanel.add(updateStatusButton);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        updateStudentTable();
        return panel;
    }

    /**
     * Creates the tab for viewing users (Admin mode).
     */
    private JPanel createViewUsersTab() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = {"Username","Password", "Type"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);

        updateUserTable();
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Updates the student table with data from the students list.
     */
    private void updateStudentTable() {
        studentTableModel.setRowCount(0); // Clear existing data
        for (Student s : students) {
            studentTableModel.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getAdmissionStatus(),
                    s.getDepartment(),
                    s.getYear(),
                    s.getFeeStatus()
            });
        }
    }

    /**
     * Updates the user table with data from the users list.
     */
    private void updateUserTable() {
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
     * Saves the list of users to a file.
     */
    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                writer.println(user.getUsername() + "," +
                            user.getPassword() + "," +
                            user.getType());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Error saving users data.",
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads the list of users from a file.
     */
    private void loadUsers() {
        users = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 3) {
                    users.add(new User(parts[0], parts[1], parts[2]));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Users file not found.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves the list of students to a file.
     */
    private void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student student : students) {
                writer.println( student.getId() + "," +
                                student.getName() + "," +
                                student.getAdmissionStatus() + "," +
                                student.getDepartment() + "," +
                                student.getYear() + "," +
                                student.getFeeStatus());
                            
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Error saving students data.",
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }   

    /**
     * Loads the list of students from a file.
     */
    private void loadStudents() {
        students = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 3) {
                    students.add(new Student(parts[0], parts[1], parts[2]));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Students file not found.");
        } catch (IOException e) {
            e.printStackTrace();
        }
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
        }
    }
}


//vehicle Management System for using awt/swing (professional app UI look white +purpul+black) with admin/user mode with all possible functionalities can add in it with authentication , file handling , data show in tabular format ,generate bill, view users/admin of system , id will combination of "4 letter + year", option of new registration of admin/ user both , view history at admin , delete users , update user info, delete user bookings, toggle button ,load animation and toast message, print receipt with all detail , feature of add ,update, delete movies , view users of system , sort , search movie at admin mode and at user add some require feature like book ticket , food item , seat etc, delete it , simulation of transaction and changed status of transaction of booking