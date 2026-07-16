import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.io.*;

// --- IN-MEMORY DATA MODELS (Simulating Database Entities) ---
class MenuItem {
    String name, category;
    double price;
    MenuItem(String name, String category, double price) {
        this.name = name; this.category = category; this.price = price;
    }
}

class Employee {
    String name, role, username;
    Employee(String name, String role, String username) {
        this.name = name; this.role = role; this.username = username;
    }
}

class RestaurantOrder {
    int tableId;
    String items, notes, status;
    double total;
    RestaurantOrder(int tableId, String items, double total, String notes, String status) {
        this.tableId = tableId; this.items = items; this.total = total; this.notes = notes; this.status = status;
    }
}


// --- MAIN SYSTEM CLASS ---
public class RestaurantManagementSystem extends JFrame {
    
    static final String MENU_FILE = "database/menu.txt";
    static final String EMPLOYEE_FILE = "database/employees.txt";
    static final String ORDER_FILE = "database/orders.txt";
    static final String REVENUE_FILE = "database/revenue.txt";

    private void saveMenu() {
    try (PrintWriter pw = new PrintWriter(new FileWriter(MENU_FILE))) {
        for (MenuItem m : menuData) {
            pw.println(m.name + "," + m.category + "," + m.price);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void saveEmployees() {
    try (PrintWriter pw = new PrintWriter(new FileWriter(EMPLOYEE_FILE))) {
        for (Employee emp : employeeData) {
            pw.println(emp.name + "," + emp.role + "," + emp.username);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void saveOrders() {
    try (PrintWriter pw = new PrintWriter(new FileWriter(ORDER_FILE))) {
        for (RestaurantOrder o : orderData) {
            pw.println(o.tableId + "|" +
                       o.items.replace("\n",";") + "|" +
                       o.total + "|" +
                       o.notes + "|" +
                       o.status);
        }
    } catch(IOException e){
        e.printStackTrace();
    }
}


private void saveRevenue() {
    try (PrintWriter pw = new PrintWriter(new FileWriter(REVENUE_FILE))) {
        pw.println(totalRevenue);
    } catch(IOException e){
        e.printStackTrace();
    }
}


private void loadMenu() {

    File file = new File(MENU_FILE);

    if(!file.exists()) return;

    menuData.clear();

    try(BufferedReader br = new BufferedReader(new FileReader(file))){

        String line;

        while((line = br.readLine()) != null){

            String[] p = line.split(",");

            menuData.add(new MenuItem(
                    p[0],
                    p[1],
                    Double.parseDouble(p[2])));
        }

    }catch(Exception e){
        e.printStackTrace();
    }
}


private void loadEmployees(){

    File file = new File(EMPLOYEE_FILE);

    if(!file.exists()) return;

    employeeData.clear();

    try(BufferedReader br = new BufferedReader(new FileReader(file))){

        String line;

        while((line = br.readLine()) != null){

            String[] p = line.split(",");

            employeeData.add(new Employee(
                    p[0],
                    p[1],
                    p[2]));
        }

    }catch(Exception e){
        e.printStackTrace();
    }
}

private void loadOrders(){

    File file = new File(ORDER_FILE);

    if(!file.exists()) return;

    orderData.clear();

    try(BufferedReader br = new BufferedReader(new FileReader(file))){

        String line;

        while((line = br.readLine()) != null){

            String[] p = line.split("\\|");

            orderData.add(new RestaurantOrder(
                    Integer.parseInt(p[0]),
                    p[1].replace(";","\n"),
                    Double.parseDouble(p[2]),
                    p[3],
                    p[4]));
        }

    }catch(Exception e){
        e.printStackTrace();
    }
}


private void loadRevenue(){

    File file = new File(REVENUE_FILE);

    if(!file.exists()) return;

    try(BufferedReader br = new BufferedReader(new FileReader(file))){

        totalRevenue = Double.parseDouble(br.readLine());

    }catch(Exception e){
        e.printStackTrace();
    }
}



    // Global Static In-Memory "Database" Lists
    static ArrayList<MenuItem> menuData = new ArrayList<>();
    static ArrayList<Employee> employeeData = new ArrayList<>();
    static ArrayList<RestaurantOrder> orderData = new ArrayList<>();
    static String[] tableStatuses = {"Available", "Available", "Occupied", "Available", "Occupied", "Available","Available", "Available", "Occupied", "Available", "Occupied", "Available"};
    static double totalRevenue = 450.50;

    // GUI Layout Components
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContainer = new JPanel(cardLayout);

    public RestaurantManagementSystem() {
        setTitle("Restaurant Management System (In-Memory)");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

loadMenu();
loadEmployees();
loadOrders();
loadRevenue();


        // Seed Initial Simulation Data
        if(menuData.isEmpty()) {
            menuData.add(new MenuItem("Classic Burger", "Mains", 12.99));
            menuData.add(new MenuItem("Caesar Salad", "Appetizers", 8.50));
            menuData.add(new MenuItem("Iced Latte", "Drinks", 4.50));
            
            employeeData.add(new Employee("Alice Smith", "Admin", "admin"));
            employeeData.add(new Employee("Bob Jones", "Manager", "manager"));
            employeeData.add(new Employee("Charlie Brown", "Waiter", "waiter"));

            orderData.add(new RestaurantOrder(3, "Classic Burger x2", 25.98, "No onions", "Cooking"));
            orderData.add(new RestaurantOrder(5, "Iced Latte x1", 4.50, "Extra Ice", "Ready for Pickup"));

                saveMenu();
    saveEmployees();
    saveOrders();
    saveRevenue();

        }

        // Build screens and add to CardLayout container
        mainContainer.add(createLoginScreen(), "LOGIN");
        mainContainer.add(createAdminDashboard(), "ADMIN");
        mainContainer.add(createManagerDashboard(), "MANAGER");
        mainContainer.add(createWaiterDashboard(), "WAITER");

        add(mainContainer);
        cardLayout.show(mainContainer, "LOGIN");
    }

    // ==========================================
    // 0. AUTHENTICATION / LOGIN SCREEN
    // ==========================================
    private JPanel createLoginScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("RESTAURANT RMS LOGIN", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; panel.add(new JLabel("Username:"), gbc);
        JTextField userField = new JTextField(15);
        gbc.gridx = 1; panel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Password:"), gbc);
        JPasswordField passField = new JPasswordField(15);
        gbc.gridx = 1; panel.add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());

            // Simple routing validation based on hardcoded triggers
            if (user.equals("admin") && pass.equals("admin")) {
                refreshAllDashboards();
                cardLayout.show(mainContainer, "ADMIN");
            } else if (user.equals("manager") && pass.equals("manager")) {
                refreshAllDashboards();
                cardLayout.show(mainContainer, "MANAGER");
            } else if (user.equals("waiter") && pass.equals("waiter")) {
                refreshAllDashboards();
                cardLayout.show(mainContainer, "WAITER");
            } else {
                JOptionPane.showMessageDialog(panel, "Invalid Credentials! (Try admin/admin, manager/manager, waiter/waiter)", "Login Error", JOptionPane.ERROR_MESSAGE);
            }
            userField.setText(""); passField.setText("");
        });

        return panel;
    }

    // ==========================================
    // 1. ADMIN DASHBOARD
    // ==========================================
    private DefaultTableModel menuModel, staffModel;
    private JLabel revenueLabel;

    private JPanel createAdminDashboard() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header Navbar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        JLabel title = new JLabel(" Admin Control Panel", JLabel.LEFT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> cardLayout.show(mainContainer, "LOGIN"));
        header.add(title, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // TAB A: Menu Engineering Setup
        JPanel menuTab = new JPanel(new BorderLayout());
        String[] menuCols = {"Dish Name", "Category", "Price ($)"};
        menuModel = new DefaultTableModel(menuCols, 0);
        JTable menuTable = new JTable(menuModel);
        menuTab.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel menuForm = new JPanel(new FlowLayout());
        JTextField dishNameF = new JTextField(10);
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Appetizers", "Mains", "Drinks", "Desserts"});
        JTextField priceF = new JTextField(5);
        JButton addDishBtn = new JButton("Add Item");
        menuForm.add(new JLabel("Name:")); menuForm.add(dishNameF);
        menuForm.add(new JLabel("Category:")); menuForm.add(catBox);
        menuForm.add(new JLabel("Price:")); menuForm.add(priceF);
        menuForm.add(addDishBtn);
        menuTab.add(menuForm, BorderLayout.SOUTH);

        addDishBtn.addActionListener(e -> {
            try {
                String name = dishNameF.getText();
                String cat = catBox.getSelectedItem().toString();
                double price = Double.parseDouble(priceF.getText());
                if(!name.isEmpty()) {
                    menuData.add(new MenuItem(name, cat, price));
                    saveMenu();
                    refreshAllDashboards();
                    dishNameF.setText(""); priceF.setText("");
                }
            } catch(Exception ex) { JOptionPane.showMessageDialog(mainPanel, "Enter a valid price structure."); }
        });

        // TAB B: Employee & Staffing CRM
        JPanel staffTab = new JPanel(new BorderLayout());
        String[] staffCols = {"Staff Name", "System Role", "System Username"};
        staffModel = new DefaultTableModel(staffCols, 0);
        JTable staffTable = new JTable(staffModel);
        staffTab.add(new JScrollPane(staffTable), BorderLayout.CENTER);

        JPanel staffForm = new JPanel(new FlowLayout());
        JTextField staffNameF = new JTextField(10);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Admin", "Manager", "Waiter"});
        JTextField staffUserF = new JTextField(8);
        JButton addStaffBtn = new JButton("Hire Staff");
        staffForm.add(new JLabel("Name:")); staffForm.add(staffNameF);
        staffForm.add(new JLabel("Role:")); staffForm.add(roleBox);
        staffForm.add(new JLabel("Username:")); staffForm.add(staffUserF);
        staffForm.add(addStaffBtn);
        staffTab.add(staffForm, BorderLayout.SOUTH);

        addStaffBtn.addActionListener(e -> {
            String name = staffNameF.getText();
            String role = roleBox.getSelectedItem().toString();
            String user = staffUserF.getText();
            if(!name.isEmpty() && !user.isEmpty()){
                employeeData.add(new Employee(name, role, user));
                saveEmployees();
                refreshAllDashboards();
                staffNameF.setText(""); staffUserF.setText("");
            }
        });

        // TAB C: Analytics & Operational Summary Reports
        JPanel reportTab = new JPanel(new GridBagLayout());
        revenueLabel = new JLabel("Total Processed Sales Volume: $0.00");
        revenueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        reportTab.add(revenueLabel);

        tabs.addTab("Menu Engineering", menuTab);
        tabs.addTab("Employee & Role Assignment", staffTab);
        tabs.addTab("Financial Reports", reportTab);
        mainPanel.add(tabs, BorderLayout.CENTER);

        return mainPanel;
    }

    // ==========================================
    // 2. MANAGER DASHBOARD
    // ==========================================
    private JPanel tableMapPanel;
    private DefaultTableModel activeOrdersModel;

    private JPanel createManagerDashboard() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Navbar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        JLabel title = new JLabel(" Floor Manager Command Center", JLabel.LEFT);
        title.setForeground(Color.WHITE); title.setFont(new Font("Arial", Font.BOLD, 16));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> cardLayout.show(mainContainer, "LOGIN"));
        header.add(title, BorderLayout.WEST); header.add(logout, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);

        // Left Panel: Real-Time Table Status Floor Grid Map
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Floor Plan Grid View"));
        tableMapPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        leftPanel.add(tableMapPanel, BorderLayout.CENTER);
        
        JButton restockAlertBtn = new JButton("Check Urgent Inventory Levels");
        restockAlertBtn.addActionListener(e -> JOptionPane.showMessageDialog(mainPanel, "SYSTEM CHECK: Ingredient volumes optimum. Raw materials stable.", "Supplier Stock Notification", JOptionPane.INFORMATION_MESSAGE));
        leftPanel.add(restockAlertBtn, BorderLayout.SOUTH);

        // Right Panel: Supervised Active Orders & Immediate Billing Configuration
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Active Table Transactions / Active Orders"));
        String[] orderCols = {"Table", "Ordered Items", "Total ($)", "Cook Status"};
        activeOrdersModel = new DefaultTableModel(orderCols, 0);
        JTable orderTable = new JTable(activeOrdersModel);
        rightPanel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton checkoutBtn = new JButton("Process Invoice Settlement (Cash/Card)");
        actionPanel.add(checkoutBtn);
        rightPanel.add(actionPanel, BorderLayout.SOUTH);

        checkoutBtn.addActionListener(e -> {
            int selectedRow = orderTable.getSelectedRow();
            if(selectedRow != -1) {
                int tableId = (int) activeOrdersModel.getValueAt(selectedRow, 0);
                double total = (double) activeOrdersModel.getValueAt(selectedRow, 2);
                
                totalRevenue += total; 
                saveRevenue();
                tableStatuses[tableId - 1] = "Available"; 
                
                for(int i = 0; i < orderData.size(); i++){
                    if(orderData.get(i).tableId == tableId){
                        orderData.remove(i);
                        saveOrders();
                        break;
                    }
                }
                refreshAllDashboards();
                JOptionPane.showMessageDialog(mainPanel, "Table " + tableId + " paid completely. Bill generated.");
            } else {
                JOptionPane.showMessageDialog(mainPanel, "Select an active ticket from the list to clear billing transaction.");
            }
        });

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        return mainPanel;
    }

    // ==========================================
    // 3. WAITER DASHBOARD
    // ==========================================
    private JComboBox<Integer> tableChooser;
    private JComboBox<String> itemChooser;
    private JSpinner quantitySpinner;
    private JTextArea notesArea, orderCartText;
    private String currentCartItems = "";
    private double currentCartTotal = 0.0;

    private JPanel createWaiterDashboard() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Navbar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(39, 174, 96));
        JLabel title = new JLabel(" Order Entry POS Terminal (Staff Handset View)", JLabel.LEFT);
        title.setForeground(Color.WHITE); title.setFont(new Font("Arial", Font.BOLD, 16));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> cardLayout.show(mainContainer, "LOGIN"));
        header.add(title, BorderLayout.WEST); header.add(logout, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        JPanel container = new JPanel(new GridLayout(1, 2, 10, 10));

        // Left Panel: Menu Item Selection & Cart Assembly Matrix
        JPanel orderFormPanel = new JPanel(new GridBagLayout());
        orderFormPanel.setBorder(BorderFactory.createTitledBorder("Ticket Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(5,5,5,5);

        gbc.gridx = 0; gbc.gridy = 0; orderFormPanel.add(new JLabel("Target Table:"), gbc);
        tableChooser = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6});
        gbc.gridx = 1; orderFormPanel.add(tableChooser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; orderFormPanel.add(new JLabel("Select Menu Item:"), gbc);
        itemChooser = new JComboBox<>();
        gbc.gridx = 1; orderFormPanel.add(itemChooser, gbc);

        gbc.gridx = 0; gbc.gridy = 2; orderFormPanel.add(new JLabel("Quantity:"), gbc);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        gbc.gridx = 1; orderFormPanel.add(quantitySpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 3; orderFormPanel.add(new JLabel("KOT Modifiers/Notes:"), gbc);
        notesArea = new JTextArea(3, 15);
        notesArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc.gridx = 1; orderFormPanel.add(new JScrollPane(notesArea), gbc);

        JButton addToCartBtn = new JButton("Add Item to Cart Layer");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        orderFormPanel.add(addToCartBtn, gbc);

        addToCartBtn.addActionListener(e -> {
            if(itemChooser.getSelectedItem() == null) return;
            String matchName = itemChooser.getSelectedItem().toString().split(" \\(")[0];
            int qty = (int) quantitySpinner.getValue();

            for(MenuItem mi : menuData) {
                if(mi.name.equals(matchName)) {
                    currentCartItems += mi.name + " x" + qty + "\n";
                    currentCartTotal += (mi.price * qty);
                    orderCartText.setText("CURRENT BASKET METRICS:\n---\n" + currentCartItems + "\nEstimated Total: $" + String.format("%.2f", currentCartTotal));
                    break;
                }
            }
        });

        // Right Panel: Cart Readout & Submission Pipeline
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Active Processing Basket Summary"));
        orderCartText = new JTextArea("No running data items in temporary buffer layout.");
        orderCartText.setEditable(false);
        cartPanel.add(new JScrollPane(orderCartText), BorderLayout.CENTER);

        JPanel submitPanel = new JPanel(new GridLayout(1,2));
        JButton clearBtn = new JButton("Reset Form Layout");
        JButton fireKotBtn = new JButton("Fire KOT Order to Kitchen");
        submitPanel.add(clearBtn); submitPanel.add(fireKotBtn);
        cartPanel.add(submitPanel, BorderLayout.SOUTH);

        clearBtn.addActionListener(e -> {
            currentCartItems = ""; currentCartTotal = 0.0;
            orderCartText.setText("Basket Cleared."); notesArea.setText("");
        });

        fireKotBtn.addActionListener(e -> {
            if(currentCartItems.isEmpty()) {
                JOptionPane.showMessageDialog(mainPanel, "Active layout card is empty!");
                return;
            }
            int targetTable = (int) tableChooser.getSelectedItem();
            tableStatuses[targetTable - 1] = "Occupied"; // Change status array index
            orderData.add(new RestaurantOrder(targetTable, currentCartItems, currentCartTotal, notesArea.getText(), "Cooking"));
            saveOrders();
            
            JOptionPane.showMessageDialog(mainPanel, "Kitchen Order Ticket (KOT) sent to kitchen display successfully.");
            currentCartItems = ""; currentCartTotal = 0.0;
            orderCartText.setText("Ticket processed."); notesArea.setText("");
            refreshAllDashboards();
        });

        container.add(orderFormPanel);
        container.add(cartPanel);
        mainPanel.add(container, BorderLayout.CENTER);

        return mainPanel;
    }

    // ==========================================
    // DATA LAYER INTEGRATION / REFRESH HOOKS
    // ==========================================
    private void refreshAllDashboards() {
        // 1. Admin Refresh Elements
        if(menuModel != null) {
            menuModel.setRowCount(0);
            for(MenuItem mi : menuData) menuModel.addRow(new Object[]{mi.name, mi.category, mi.price});
        }
        if(staffModel != null) {
            staffModel.setRowCount(0);
            for(Employee emp : employeeData) staffModel.addRow(new Object[]{emp.name, emp.role, emp.username});
        }
        if(revenueLabel != null) {
            revenueLabel.setText("Total Processed Sales Volume: $" + String.format("%.2f", totalRevenue));
        }

        // 2. Manager Refresh Elements
        if(tableMapPanel != null) {
            tableMapPanel.removeAll();
            for(int i = 0; i < tableStatuses.length; i++) {
                int num = i + 1;
                String status = tableStatuses[i];
                JButton btn = new JButton("Table " + num + " [" + status + "]");
                btn.setFont(new Font("Arial", Font.BOLD, 12));
                btn.setForeground(Color.WHITE);
                btn.setBackground(status.equals("Available") ? new Color(46, 204, 113) : new Color(231, 76, 60));
                tableMapPanel.add(btn);
            }
            tableMapPanel.revalidate(); tableMapPanel.repaint();
        }
        if(activeOrdersModel != null) {
            activeOrdersModel.setRowCount(0);
            for(RestaurantOrder ro : orderData) {
                activeOrdersModel.addRow(new Object[]{ro.tableId, ro.items.replace("\n", ", "), ro.total, ro.status});
            }
        }

        // 3. Waiter Refresh Elements
        if(itemChooser != null) {
            itemChooser.removeAllItems();
            for(MenuItem mi : menuData) itemChooser.addItem(mi.name + " ($" + mi.price + ")");
        }
    }

    // Application Launch Execution Entry Point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RestaurantManagementSystem().setVisible(true);
        });
    }
}