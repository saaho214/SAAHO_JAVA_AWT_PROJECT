import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.*;
import java.io.*;
// Replace wildcards with specific imports
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import javax.swing.table.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Color;
import java.awt.event.ActionListener;

public class Dashboard extends JFrame {
    private String userRole, username;
    private JTabbedPane tabbedPane;
    private JPanel headerPanel;
    private boolean isDarkTheme = true;
    private DefaultTableModel tableModel; 
    private JTextField fieldUser, fieldPass, fieldName, fieldEmail;
    private JComboBox<String> roleCombo;
    private JTable table;
    private DefaultTableModel quizModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JToolBar tools;
    private JTextField fQ, fA, fB, fC, fD, fAns;
    private JComboBox<String> fCat;

    public Dashboard(String role, String username) {
        this.userRole = role;
        this.username = username;

        setTitle("Enterprise Portal - " + role);
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        headerPanel = createHeader();
        tabbedPane = new JTabbedPane();
        
        buildTabsForRole();

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        applyThemeStyles();
    }

    private void buildTabsForRole() {
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            tabbedPane.addTab("👥 User Management", createAdminUserTable());
            tabbedPane.addTab("📝 Quiz Dashboard", setQuizExam("System Stats & Overview"));
            tabbedPane.addTab("✍️ Quiz Editor", createQuizAdminTab());
            tabbedPane.addTab("📈 User Progress", createProgressTab("Sorting & Score Analytics"));
        } else {
            tabbedPane.addTab("🧠 Take Quiz", createUserQuizTab());
            tabbedPane.addTab("📊 My Scores", showScore("View Performance"));
        }
}

    // --- ADMIN: USER MANAGEMENT TAB (CRUD + SORT/FILTER) --

private JPanel createAdminUserTable() {
    JPanel p = new JPanel(new BorderLayout(10, 10));
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // 1. Table Setup
    tableModel = new DefaultTableModel(new String[]{"Username", "Password", "Role", "Full Name", "Email"}, 0);
    JTable table = new JTable(tableModel);
    table.setRowHeight(30);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    loadUserData();

    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    table.setRowSorter(sorter);
    loadUserData();

    // 2. Toolbar with Search Field
    JToolBar tools = new JToolBar();
    tools.setFloatable(false);
    JTextField searchField = new JTextField(15);
    searchField.putClientProperty("JTextField.placeholderText", "Search records...");
    searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        private void filter() {
            String text = searchField.getText();
            if (text.trim().length() == 0) sorter.setRowFilter(null);
            else sorter.setRowFilter(javax.swing.RowFilter.regexFilter("(?i)" + text));
        }
    });
    tools.add(new JLabel(" Search: ")); tools.add(searchField);
    p.add(tools, BorderLayout.NORTH);

    // 3. Modernized CRUD Form with Background Image
    JPanel formPanel = new JPanel(new GridBagLayout()) {
        private final Image bg = new javax.swing.ImageIcon("q.jpg").getImage();
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
        }
    };
    formPanel.setPreferredSize(new Dimension(800, 200)); // Adjust form size here
    formPanel.setOpaque(false);
    formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.WHITE), "User Record Editor"));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 10, 5, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    fieldUser = new JTextField(15); 
    fieldPass = new JTextField(15);
    JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});
    roleCombo.setPreferredSize(new Dimension(165, 25));
    fieldName = new JTextField(15);
    fieldEmail = new JTextField(15);

    addFormField(formPanel, "Username:", fieldUser, gbc, 0, 0);
    addFormField(formPanel, "Password:", fieldPass, gbc, 2, 0);
    addFormField(formPanel, "Role:", roleCombo, gbc, 0, 1);
    addFormField(formPanel, "Full Name:", fieldName, gbc, 2, 1);
    addFormField(formPanel, "Email:", fieldEmail, gbc, 0, 2);

    // 4. Action Buttons
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    btnPanel.setOpaque(false);
    
    JButton btnDelete = createStyledButton("Delete", new Color(200, 50, 50));
    JButton btnClear = createStyledButton("Clear", new Color(100, 100, 100));
    
    JButton btnSave = createStyledButton("Add New Record", new Color(0, 150, 0));
    table.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            fieldUser.setText((String) tableModel.getValueAt(row, 0));
            fieldPass.setText((String) tableModel.getValueAt(row, 1));
            roleCombo.setSelectedItem(tableModel.getValueAt(row, 2));
            fieldName.setText((String) tableModel.getValueAt(row, 3));
            fieldEmail.setText((String) tableModel.getValueAt(row, 4));
            btnSave.setText("Update Record");
            btnSave.setBackground(new Color(0, 120, 215));
        }
    });

    btnSave.addActionListener(e -> {
        String newUser = fieldUser.getText();
        String newPass = fieldPass.getText();
        String newRole = roleCombo.getSelectedItem().toString();
        String newName = fieldName.getText();
        String newEmail = fieldEmail.getText();
        
        // Validation
        if(newUser.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty!");
            return;
        }

        try {
            // 1. Read existing records
            java.util.List<String> lines = new java.util.ArrayList<>();
            java.io.File file = new java.io.File("data/users.txt");
            if (file.exists()) {
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
                String line;
                while ((line = br.readLine()) != null) lines.add(line);
                br.close();
            }

            // 2. Logic: Update existing or Add new
            int selectedRow = table.getSelectedRow();
            String record = newUser + "|" + newPass + "|" + newRole + "|" + newName + "|" + newEmail;

            if (selectedRow != -1) {
                // UPDATE: Replace the line at the selected index
                int modelRow = table.convertRowIndexToModel(selectedRow);
                lines.set(modelRow, record);
                clearFormFields();
                JOptionPane.showMessageDialog(this, "Record Updated Successfully!");
            } else {
                // ADD: Append new line
                lines.add(record);
                clearFormFields();
                JOptionPane.showMessageDialog(this, "New Record Added Successfully!");
            }

            // 3. Write everything back to file
            java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(file));
            for (String l : lines) pw.println(l);
            pw.close();

            // 4. Refresh Table
            loadUserData();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving to file: " + ex.getMessage());
        }
    });
    
    btnDelete.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();
        
        // 1. Validation: Ensure a row is actually selected
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.");
            return;
        }

        // 2. Confirm the action
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete the user: " + fieldUser.getText() + "?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Read file into list
                java.util.List<String> lines = new java.util.ArrayList<>();
                java.io.File file = new java.io.File("data/users.txt");
                if (file.exists()) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
                    String line;
                    while ((line = br.readLine()) != null) lines.add(line);
                    br.close();
                }

                // Remove the record based on model index
                int modelRow = table.convertRowIndexToModel(selectedRow);
                if (modelRow >= 0 && modelRow < lines.size()) {
                    lines.remove(modelRow);
                }

                // Write back to file
                java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(file));
                for (String l : lines) pw.println(l);
                pw.close();

                // Refresh and clear form
                loadUserData();
                clearFormFields(); // Helper method to reset the UI
                JOptionPane.showMessageDialog(this, "Record deleted successfully.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting record: " + ex.getMessage());
            }
        }
    });

    btnClear.addActionListener(e -> {
        table.clearSelection();
        fieldUser.setText("");
        fieldPass.setText("");
        fieldName.setText("");
        fieldEmail.setText("");
        roleCombo.setSelectedIndex(0);
        
        btnSave.setText("Add New Record");
        btnSave.setBackground(new Color(0, 150, 0));
    });

    btnPanel.add(btnClear); btnPanel.add(btnDelete); btnPanel.add(btnSave);
    
    JPanel southPanel = new JPanel(new BorderLayout());
    southPanel.setOpaque(false);
    southPanel.add(formPanel, BorderLayout.CENTER);
    southPanel.add(btnPanel, BorderLayout.SOUTH);

    p.add(new JScrollPane(table), BorderLayout.CENTER);
    p.add(southPanel, BorderLayout.SOUTH);
    return p;
}
private void clearFormFields() {
    fieldUser.setText("");
    fieldPass.setText("");
    fieldName.setText("");
    if (roleCombo != null) roleCombo.setSelectedIndex(0);
    fieldEmail.setText("");
}

private void addFormField(JPanel p, String labelText, JComponent field, GridBagConstraints gbc, int x, int y) {
    JLabel label = new JLabel(labelText);
    label.setForeground(Color.WHITE);
    gbc.gridx = x; gbc.gridy = y;
    p.add(label, gbc);
    
    gbc.gridx = x + 1;
    p.add(field, gbc);
}

private JButton createStyledButton(String text, Color bg) {
    JButton btn = new JButton(text);
    btn.setBackground(bg);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setPreferredSize(new Dimension(140, 35));
    return btn;
}

private void loadUserData() {
    tableModel.setRowCount(0);
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("data/users.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            tableModel.addRow(line.split("\\|"));
        }
    } catch (Exception e) { e.printStackTrace(); }
}

    // --- QUIZ SYSTEM TABS ---
private JPanel createQuizAdminTab() {
    ensureFilesExist();
    JPanel p = new JPanel(new BorderLayout(10, 10));
    
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    p.setBackground(new Color(245, 245, 245));

    // 1. Table & Sorter
    quizModel = new DefaultTableModel(new String[]{"Question", "A", "B", "C", "D", "Answer", "Category"}, 0);
    table = new JTable(quizModel);
    sorter = new TableRowSorter<>(quizModel);
    table.setRowSorter(sorter);
    loadQuizFile("data/quiz.txt", quizModel);

    // 2. Modern Toolbar
    tools = new JToolBar();
    tools.setFloatable(false);
    JComboBox<String> categoryFilter = new JComboBox<>(new String[]{"All", "Java", "Python", "C++", "C"});
    categoryFilter.addActionListener(e -> {
        String selected = categoryFilter.getSelectedItem().toString();
        sorter.setRowFilter(selected.equals("All") ? null : javax.swing.RowFilter.regexFilter(selected, 6));
    });
    tools.add(new JLabel(" Filter by Subject: "));
    tools.add(categoryFilter);
    p.add(tools, BorderLayout.NORTH);

    // 3. Modernized Form
        JPanel form = new JPanel(new GridBagLayout()) {
        private final Image bg = new javax.swing.ImageIcon("z.jpg").getImage();
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
        }
    };

    form.setBorder(BorderFactory.createTitledBorder("Quiz Details"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    fQ = new JTextField(20); fA = new JTextField(10); fB = new JTextField(10);
    fC = new JTextField(10); fD = new JTextField(10); fAns = new JTextField(10);
    fCat = new JComboBox<>(new String[]{"Java", "Python", "Math", "C", "C++"});


    // Grid Layout Helper Logic
    addFormField(form, "Question:", fQ, gbc, 0, 0, 3);
    addFormField(form, "A:", fA, gbc, 0, 1, 1);
    addFormField(form, "B:", fB, gbc, 2, 1, 1);
    addFormField(form, "C:", fC, gbc, 0, 2, 1);
    addFormField(form, "D:", fD, gbc, 2, 2, 1);
    addFormField(form, "Correct:", fAns, gbc, 0, 3, 1);
    addFormField(form, "Subject:", fCat, gbc, 2, 3, 1);

    // 4. Buttons (using your createStyledButton method)
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton btnSave = createStyledButton("Save Record", new Color(0, 120, 215));
    JButton btnDelete = createStyledButton("Delete", new Color(200, 50, 50));
    
    btnSave.addActionListener(e -> {
        String data = String.format("%s|%s|%s|%s|%s|%s|%s", 
            fQ.getText(), fA.getText(), fB.getText(), fC.getText(), fD.getText(), 
            fAns.getText(), fCat.getSelectedItem().toString());
        saveToFile("data/quiz.txt", data, table.getSelectedRow(), quizModel);
    });
    
    btnPanel.add(btnDelete); btnPanel.add(btnSave);

    JPanel southPanel = new JPanel(new BorderLayout());
    southPanel.add(form, BorderLayout.CENTER);
    southPanel.add(btnPanel, BorderLayout.SOUTH);

    p.add(new JScrollPane(table), BorderLayout.CENTER);
    p.add(southPanel, BorderLayout.SOUTH);
    return p;
}

// Helper to make GridBag layout cleaner
private void addFormField(JPanel p, String label, JComponent field,GridBagConstraints gbc, int x, int y, int width) {
    JLabel lbl = new JLabel(label);
    lbl.setForeground(Color.WHITE);   
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.gridwidth = 1;
    p.add(lbl, gbc);
    gbc.gridx = x + 1;
    gbc.gridwidth = width;
    p.add(field, gbc);
}


private void loadQuizFile(String fileName, DefaultTableModel model) {
    model.setRowCount(0);
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(fileName))) {
        String line;
        while ((line = br.readLine()) != null) {
            if(!line.trim().isEmpty()) model.addRow(line.split("\\|"));
        }
    } catch (Exception e) { e.printStackTrace(); }
}

private void saveToFile(String fileName, String data, int row, DefaultTableModel model) {
    try {
        java.util.List<String> lines = new java.util.ArrayList<>();
        java.io.File file = new java.io.File(fileName);
        if (file.exists()) lines = java.nio.file.Files.readAllLines(file.toPath());
        
        if (row != -1) lines.set(table.convertRowIndexToModel(row), data);
        else lines.add(data);
        
        java.nio.file.Files.write(file.toPath(), lines);
        loadQuizFile(fileName, model);
        JOptionPane.showMessageDialog(this, "Saved Successfully!");
    } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
}

private void deleteFromFile(String fileName, int row, DefaultTableModel model) {
    if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row!"); return; }
    try {
        java.util.List<String> lines = java.nio.file.Files.readAllLines(new java.io.File(fileName).toPath());
        lines.remove(table.convertRowIndexToModel(row));
        java.nio.file.Files.write(new java.io.File(fileName).toPath(), lines);
        loadQuizFile(fileName, model);
    } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
}

private void ensureFilesExist() {
    String[] files = {"data/users.txt", "data/quiz.txt", "data/exams.txt" , "data/results.txt"};
    for (String f : files) {
        try {
            java.io.File file = new java.io.File(f);
            if (!file.exists()) file.createNewFile();
        } catch (Exception e) { e.printStackTrace(); }
    }
}

private JPanel setQuizExam(String title) {
    ensureFilesExist();
    JPanel p = new JPanel(new BorderLayout(5, 5));
    p.setOpaque(false);
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // 1. Table Setup
    String[] cols = {"Date", "Time", "Class", "Subject", "Qty", "Result"};
    DefaultTableModel examModel = new DefaultTableModel(cols, 0);
    JTable examTable = new JTable(examModel);
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(examModel);
    examTable.setRowSorter(sorter);
    loadQuizFile("data/exams.txt", examModel);

    // 2. Form Components (Promoted to method scope)
    JSpinner dateSpinner = createSpinner("yyyy-MM-dd", new Dimension(140, 25));
    JSpinner timeSpinner = createSpinner("HH:mm", new Dimension(140, 25));
    JTextField fieldClass = new JTextField(10);
    JComboBox<String> examSubject = new JComboBox<>(new String[]{"Java", "Python", "C++", "C", "Math"});
    JSpinner questionCount = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
    JSpinner resultSpinner = createSpinner("yyyy-MM-dd", new Dimension(140, 25));

    // 3. Selection Logic (Click table to edit)
    examTable.getSelectionModel().addListSelectionListener(e -> {
        int row = examTable.getSelectedRow();
        if (row != -1) {
            fieldClass.setText(examTable.getValueAt(row, 2).toString());
            examSubject.setSelectedItem(examTable.getValueAt(row, 3));
            questionCount.setValue(Integer.parseInt(examTable.getValueAt(row, 4).toString()));
            // Note: Date parsing logic would go here to set the spinners
        }
    });

    JButton btnUpdate = createStyledButton("Update", new Color(0, 150, 0));
    btnUpdate.addActionListener(e -> {
        int row = examTable.getSelectedRow();
        if (row != -1) {
            int modelRow = examTable.convertRowIndexToModel(row);
            String record = String.format("%tF|%tR|%s|%s|%s|%tF", 
                dateSpinner.getValue(), timeSpinner.getValue(), fieldClass.getText(), 
                examSubject.getSelectedItem(), questionCount.getValue(), resultSpinner.getValue());
            saveToFile("data/exams.txt", record, modelRow, examModel);
            loadQuizFile("data/exams.txt", examModel);
        }
    });

    JButton btnDelete = createStyledButton("Delete", new Color(200, 50, 50));
    btnDelete.addActionListener(e -> {
        int row = examTable.getSelectedRow();
        if (row != -1) {
            deleteFromFile("data/exams.txt", examTable.convertRowIndexToModel(row), examModel);
            loadQuizFile("data/exams.txt", examModel);
        }
    });

    // 5. Filter Input
    JTextField filterField = new JTextField(15);
    filterField.addKeyListener(new java.awt.event.KeyAdapter() {
        public void keyReleased(java.awt.event.KeyEvent e) {
            sorter.setRowFilter(javax.swing.RowFilter.regexFilter("(?i)" + filterField.getText()));
        }
    });

    // Layout Assembly
    JPanel controls = new JPanel();
    controls.add(new JLabel("Search:")); controls.add(filterField);
    controls.add(btnUpdate); 
    controls.add(btnDelete);

    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 
        new JScrollPane(examTable), 
        buildFormPanel(dateSpinner, timeSpinner, fieldClass, examSubject, questionCount, resultSpinner, examTable, examModel)
    );
    
    p.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
    p.add(splitPane, BorderLayout.CENTER);
    p.add(controls, BorderLayout.SOUTH);
    return p;
}

private JPanel buildFormPanel(JSpinner date, JSpinner time, JTextField fieldClass,JComboBox<String> subject, JSpinner count, JSpinner result, 
JTable examTable, DefaultTableModel model) {
    JPanel form = new JPanel(new GridBagLayout()) {
        private final Image bg = new javax.swing.ImageIcon("i.jpg").getImage();
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
        }
    };
    form.setOpaque(false);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    
    // Add Fields
    JComponent[] fields = {date, time, fieldClass, subject, count, result};
    String[] labels = {"Date:", "Time:", "Class:", "Subject:", "Qty:", "Result:"};
    for (int i = 0; i < labels.length; i++) {
        gbc.gridx = 0; gbc.gridy = i;
        JLabel lbl = new JLabel(labels[i]); lbl.setForeground(Color.WHITE);
        form.add(lbl, gbc);
        gbc.gridx = 1; form.add(fields[i], gbc);
    }

    // Buttons Panel
    JPanel btnPanel = new JPanel(new FlowLayout());
    btnPanel.setOpaque(false);
    
    JButton btnSchedule = createStyledButton("Schedule", new Color(0, 120, 215));

    // Schedule Logic
    btnSchedule.addActionListener(e -> {
        String record = String.format("%tF|%tR|%s|%s|%s|%tF", date.getValue(), time.getValue(), fieldClass.getText(), subject.getSelectedItem(), count.getValue(), result.getValue());
        saveToFile("data/exams.txt", record, -1, model);
    });
    
    btnPanel.add(btnSchedule); 
    gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
    form.add(btnPanel, gbc);
    return form;
}

private JSpinner createSpinner(String format, Dimension d) {
    JSpinner s = new JSpinner(new SpinnerDateModel());
    s.setEditor(new JSpinner.DateEditor(s, format));
    s.setPreferredSize(d);
    return s;
}

private JPanel createProgressTab(String title) {
    ensureFilesExist();
    JPanel p = new JPanel(new BorderLayout(10, 10));
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // 1. Setup Table
    String[] cols = {"Student", "Subject", "Score", "Date", "Status"};
    DefaultTableModel progressModel = new DefaultTableModel(cols, 0);
    JTable table = new JTable(progressModel);
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(progressModel);
    table.setRowSorter(sorter);
    
    // Use your existing loading method
    loadQuizFile("data/results.txt", progressModel);

    // 2. Filter Bar
    JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    JComboBox<String> categoryFilter = new JComboBox<>(new String[]{"All", "Java", "Python", "C++", "C", "Math"});
    JTextField searchField = new JTextField(12);
    
    filterPanel.add(new JLabel("Subject:"));
    filterPanel.add(categoryFilter);
    filterPanel.add(new JLabel("Search:"));
    filterPanel.add(searchField);

    // 3. Filter Logic
    java.awt.event.ActionListener filterAction = e -> {
        String sub = categoryFilter.getSelectedItem().toString();
        String name = searchField.getText();
        
        java.util.List<javax.swing.RowFilter<Object, Object>> filters = new java.util.ArrayList<>();
        if (!sub.equals("All")) filters.add(javax.swing.RowFilter.regexFilter(sub, 1));
        if (!name.isEmpty()) filters.add(javax.swing.RowFilter.regexFilter("(?i)" + name, 0));
        
        sorter.setRowFilter(javax.swing.RowFilter.andFilter(filters));
    };

    categoryFilter.addActionListener(filterAction);
    searchField.addKeyListener(new java.awt.event.KeyAdapter() {
        public void keyReleased(java.awt.event.KeyEvent e) { filterAction.actionPerformed(null); }
    });

    // 4. Organize Layout
    JPanel headerPanel = new JPanel(new BorderLayout());
    JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
    titleLbl.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
    
    headerPanel.add(titleLbl, BorderLayout.NORTH);
    headerPanel.add(filterPanel, BorderLayout.SOUTH);

    // Add components to main panel
    p.add(headerPanel, BorderLayout.NORTH);
    p.add(new JScrollPane(table), BorderLayout.CENTER); // Table now occupies remaining space
    
    return p;
}

// --- THEME ENGINE ---
private void applyThemeStyles() {
    Color bg = isDarkTheme ? new Color(45, 45, 45) : Color.WHITE;
    headerPanel.setBackground(bg);
    tabbedPane.setBackground(bg);
    SwingUtilities.updateComponentTreeUI(this);
}

private JPanel createHeader() {
    JPanel header = new JPanel(new BorderLayout());
    header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    JLabel welcomeLabel = new JLabel("Welcome, " + username + " [" + userRole + "]");
    JButton btnLogout = new JButton("Logout");

    
    btnLogout.addActionListener(e -> {
        AuthSystem.clearDashboardInstance(); 
        dispose();
        new AuthSystem().setVisible(true);
    });

    header.add(welcomeLabel, BorderLayout.WEST);
    header.add(btnLogout, BorderLayout.EAST);
    return header;
}

    private JPanel createUserQuizTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        
        // 1. Table Setup (Read-Only)
        String[] cols = {"Date", "Time", "Class", "Subject", "Qty", "Deadline"};
        DefaultTableModel examModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable examTable = new JTable(examModel);
        loadQuizFile("data/exams.txt", examModel);

        // 2. Control Panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnStart = new JButton("Start Selected Quiz");
        btnStart.setEnabled(false); // Only enable when row is selected
        
        examTable.getSelectionModel().addListSelectionListener(e -> 
            btnStart.setEnabled(examTable.getSelectedRow() != -1)
        );

        // 3. Start Quiz Logic
        btnStart.addActionListener(e -> {
            int row = examTable.getSelectedRow();
            String subject = examTable.getValueAt(row, 3).toString();
            int questionCount = Integer.parseInt(examTable.getValueAt(row, 4).toString());
            
            startQuizSession(subject, questionCount);
        });

        controls.add(new JLabel("Available Exams:"));
        controls.add(btnStart);

        p.add(new JScrollPane(examTable), BorderLayout.CENTER);
        p.add(controls, BorderLayout.SOUTH);
        
        return p;
    }

    private void exportToCSV(DefaultTableModel model) {
        try (PrintWriter pw = new PrintWriter(new File("MyReport.csv"))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    pw.print(model.getValueAt(i, j) + (j == model.getColumnCount() - 1 ? "" : ","));
                }
                pw.println();
            }
            JOptionPane.showMessageDialog(null, "Report exported to MyReport.csv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Export failed: " + e.getMessage());
        }
    }


private JPanel showScore(String title) {
    JPanel p = new JPanel(new BorderLayout(10, 10));
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JPanel cardsContainer = new JPanel();
    cardsContainer.setLayout(new javax.swing.BoxLayout(cardsContainer, javax.swing.BoxLayout.Y_AXIS));
    
    // 1. Load Exam Details into a Map (Key: Subject)
    java.util.Map<String, String[]> examMap = new java.util.HashMap<>();
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("data/exams.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\|");
            if (parts.length >= 6) examMap.put(parts[3], parts); // Subject is at index 3
        }
    } catch (Exception e) { e.printStackTrace(); }

    // 2. Load Results and build Cards
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("data/results.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] res = line.split("\\|");
            if (res.length >= 5 && res[0].trim().equalsIgnoreCase(username.trim())) {
                String subject = res[1].trim();
                String[] examData = examMap.get(subject);
                
                // Combine them into a single array for the report card
                String[] fullData = new String[9];
                fullData[0] = res[0]; // Student
                fullData[1] = res[1]; // Subject
                fullData[2] = res[2]; // Score
                fullData[3] = res[3]; // Date
                fullData[4] = res[4]; // Status
                
                if (examData != null) {
                    fullData[5] = examData[1]; // Time
                    fullData[6] = examData[2]; // Class
                    fullData[7] = examData[4]; // Qty
                    fullData[8] = examData[5]; // Deadline
                } else {
                    java.util.Arrays.fill(fullData, 5, 9, "N/A");
                }
                
                JPanel card = createReportCard(fullData);
                card.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
                cardsContainer.add(card);
                cardsContainer.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
            }
        }
    } catch (Exception e) { e.printStackTrace(); }

    JScrollPane scrollPane = new JScrollPane(cardsContainer);
    scrollPane.setBorder(null);
    p.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
    p.add(scrollPane, BorderLayout.CENTER);
    return p;
}

private JPanel createReportCard(String[] data) {
    // We now have 8 rows of information
    JPanel card = new JPanel(new java.awt.GridLayout(8, 2, 5, 2));
    
    // TitledBorder using Subject
    javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder("Subject: " + data[1]);
    border.setTitleFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
    card.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    
    // Increased height to 250 to fit the extra fields
    card.setMaximumSize(new java.awt.Dimension(450, 250));

    // Basic Data
    card.add(new JLabel("Student:"));   card.add(new JLabel(data[0]));
    card.add(new JLabel("Class:"));     card.add(new JLabel(data[6])); // Assuming index 6
    card.add(new JLabel("Exam Date:")); card.add(new JLabel(data[3]));
    card.add(new JLabel("Exam Time:")); card.add(new JLabel(data[5])); // Assuming index 5
    card.add(new JLabel("Score:"));     card.add(new JLabel(data[2]));
    card.add(new JLabel("Qty/Attempt:")); card.add(new JLabel(data[7])); // Assuming index 7
    card.add(new JLabel("Deadline:"));  card.add(new JLabel(data[8])); // Assuming index 8
    
    // Result/Status
    JLabel statusLbl = new JLabel(data[4].toUpperCase());
    statusLbl.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
    statusLbl.setForeground(data[4].equalsIgnoreCase("Passed") ? new Color(39, 174, 96) : Color.RED);
    
    card.add(new JLabel("Status:"));    card.add(statusLbl);
    
    return card;
}


private void startQuizSession(String subject, int count) {
    java.util.List<String> allQuestions = new java.util.ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader("data/quiz.txt"))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] col = line.split("\\|");
            // col[6] is the 7th column (Subject/Category)
            if (col.length >= 7) {
                if (col[6].trim().equalsIgnoreCase(subject.trim())) {
                    allQuestions.add(line);
                }
            }
        }
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        return;
    }

    if (allQuestions.size() < count) {
        JOptionPane.showMessageDialog(this, "Not enough questions! Available: " + allQuestions.size());
        return;
    }

    java.util.Collections.shuffle(allQuestions);
    openQuizDialog(allQuestions.subList(0, count));
}


private void openQuizDialog(java.util.List<String> questions) {
    JDialog d = new JDialog(this, "Quiz in Progress", true);
    d.setLayout(new BorderLayout(15, 15));
    d.getContentPane().setBackground(new java.awt.Color(240, 240, 240));

    final int[] index = {0};
    final int[] score = {0};

    // UI Components
    JLabel lblQ = new JLabel("", SwingConstants.CENTER);
    lblQ.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
    lblQ.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JPanel optP = new JPanel(new java.awt.GridLayout(4, 1, 10, 10));
    optP.setOpaque(false);
    ButtonGroup group = new ButtonGroup();
    JRadioButton[] rb = {new JRadioButton(), new JRadioButton(), new JRadioButton(), new JRadioButton()};
    for(JRadioButton r : rb) { 
        r.setOpaque(false); 
        group.add(r); 
        optP.add(r); 
    }

    // Display Logic
    java.util.function.Consumer<Integer> showQ = (i) -> {
        String[] p = questions.get(i).split("\\|");
        lblQ.setText("<html><center>" + p[0] + "</center></html>"); // p[0] is Question
        for(int j=0; j<4; j++) rb[j].setText(p[j+1]); // p[1..4] are Options
        group.clearSelection();
    };

    showQ.accept(0);

    JButton btnNext = new JButton("Next");
    btnNext.addActionListener(e -> {
        // 1. Scoring Logic
        String[] p = questions.get(index[0]).split("\\|");
        String correct = p[5].trim(); // p[5] is Answer
        String subject = p[6].trim(); // p[6] is Subject
        
        for (JRadioButton r : rb) {
            if (r.isSelected() && r.getText().trim().equals(correct)) {
                score[0]++;
                break;
            }
        }

        // 2. Navigation Logic
        index[0]++;
        if (index[0] < questions.size()) {
            showQ.accept(index[0]);
            if (index[0] == questions.size() - 1) btnNext.setText("Finish");
        } else {
            String status = (score[0] >= (questions.size() / 2.0)) ? "Passed" : "Failed";
            saveResult(username, subject, score[0], status);
            d.dispose();
            JOptionPane.showMessageDialog(this, "Quiz Finished! Score: " + score[0] + "/" + questions.size() + " (" + status + ")");
        }
    });

    d.add(lblQ, BorderLayout.NORTH);
    d.add(optP, BorderLayout.CENTER);
    d.add(btnNext, BorderLayout.SOUTH);
    d.setSize(450, 350);
    d.setLocationRelativeTo(this);
    d.setVisible(true);
}

private void saveResult(String user, String subject, int score, String status) {
    String filename = "data/results.txt";
    String content = user + "|" + subject + "|" + score + "|" + java.time.LocalDate.now() + "|" + status;
    
    try {
        java.io.File file = new java.io.File(filename);
        if (!file.exists()) file.createNewFile();
        
        try (java.io.FileWriter fw = new java.io.FileWriter(file, true);
             java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
            pw.println(content);
        }
        System.out.println("Success! Wrote to: " + file.getAbsolutePath());
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Critical File Error: " + e.getMessage());
    }
}

}
// 
// card.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);















