import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;

public class HotelManagementSystem {
    private static final String USER_FILE = "users.txt";
    private static final String ROOM_FILE = "rooms.txt";
    private static final String BOOKING_FILE = "bookings.txt";
    private static final String FEEDBACK_FILE = "feedback.txt";

    private static String currentUser = "";
    private static String currentRole = "";
    private static String selectedRecordId = "";

    // 3-Color Formula Design Tokens
    private static final Color BG_CANVAS = new Color(241, 245, 249);
    private static final Color TEXT_LIGHT = new Color(248, 250, 252);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static Color CURRENT_NAV_BG = new Color(30, 41, 59);
    private static Color CURRENT_ACCENT = new Color(14, 165, 233);

    public static void main(String[] args) {
        initializeFiles();
        ensureAdminExists();
        new FullFeatureEnterpriseContainer();
    }

    private static void initializeFiles() {
        try {
            String[] files = {USER_FILE, ROOM_FILE, BOOKING_FILE, FEEDBACK_FILE};
            for (String f : files) {
                File file = new File(f);
                if (!file.exists()) file.createNewFile();
            }
        } catch (IOException ignored) {}
    }

    private static void ensureAdminExists() {
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("admin|")) return;
            }
        } catch (IOException ignored) {}
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {
            // Format: ID|Password|Role|FullName|Phone|SecurityAnswer
            bw.write("admin|admin123|Admin|System Administrator|000000|First Car\n");
        } catch (IOException ignored) {}
    }

    static class FullFeatureEnterpriseContainer extends Frame implements ActionListener {
        Panel headerPanel, mainWorkspaceBody, footerPanel;
        Panel leftNavPanel, centerContainerView, dataDisplayGrid, actionConsoleForm, sortingActionBar;
        Label lblLogo, lblUserSession, lblFooterText, lblConsoleTitle;
        ScrollPane scrollArea;

        FullFeatureEnterpriseContainer() {
            setTitle("Grand Horizon Resort - Advanced Master Architecture Panel");
            setSize(1450, 950);
            setBackground(BG_CANVAS);
            setLayout(new BorderLayout());
            setLocationRelativeTo(null);

            // HEADER
            headerPanel = new Panel(new BorderLayout());
            headerPanel.setPreferredSize(new Dimension(1450, 65));
            lblLogo = new Label("   GRAND HORIZON ULTRA ARCHITECTURE CONTAINER v3.0", Label.LEFT);
            lblLogo.setFont(new Font("SansSerif", Font.BOLD, 16));
            headerPanel.add(lblLogo, BorderLayout.WEST);

            lblUserSession = new Label("Guest Session Terminated   ", Label.RIGHT);
            lblUserSession.setFont(new Font("SansSerif", Font.BOLD, 13));
            headerPanel.add(lblUserSession, BorderLayout.EAST);
            add(headerPanel, BorderLayout.NORTH);

            // BODY WORKSPACE
            mainWorkspaceBody = new Panel(new BorderLayout(15, 15));
            leftNavPanel = new Panel(new GridLayout(18, 1, 4, 4));
            leftNavPanel.setPreferredSize(new Dimension(295, 820));
            mainWorkspaceBody.add(leftNavPanel, BorderLayout.WEST);

            centerContainerView = new Panel(new BorderLayout(0, 10));

            sortingActionBar = new Panel(new FlowLayout(FlowLayout.LEFT, 15, 5));
            sortingActionBar.setBackground(Color.WHITE);
            sortingActionBar.setPreferredSize(new Dimension(1000, 45));
            centerContainerView.add(sortingActionBar, BorderLayout.NORTH);
            
            dataDisplayGrid = new Panel();
            scrollArea = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
            scrollArea.add(dataDisplayGrid);
            centerContainerView.add(scrollArea, BorderLayout.CENTER);

            actionConsoleForm = new Panel();
            actionConsoleForm.setPreferredSize(new Dimension(1000, 280));
            actionConsoleForm.setBackground(Color.WHITE);
            centerContainerView.add(actionConsoleForm, BorderLayout.SOUTH);

            mainWorkspaceBody.add(centerContainerView, BorderLayout.CENTER);
            add(mainWorkspaceBody, BorderLayout.CENTER);

            // FOOTER
            footerPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
            footerPanel.setPreferredSize(new Dimension(1450, 35));
            lblFooterText = new Label("Data Integrity System Secure. Expanded Customer Profiles & Audit Pipelines Enabled.");
            lblFooterText.setFont(new Font("SansSerif", Font.ITALIC, 11));
            footerPanel.add(lblFooterText);
            add(footerPanel, BorderLayout.SOUTH);

            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) { System.exit(0); }
            });

            applyTheme(new Color(30, 41, 59), new Color(14, 165, 233));
            loadGuestSidebar();
            setVisible(true);
        }

        private void applyTheme(Color primary, Color accent) {
            CURRENT_NAV_BG = primary; CURRENT_ACCENT = accent;
            headerPanel.setBackground(CURRENT_NAV_BG);
            lblLogo.setForeground(TEXT_LIGHT); lblUserSession.setForeground(CURRENT_ACCENT);
            leftNavPanel.setBackground(CURRENT_NAV_BG); footerPanel.setBackground(CURRENT_NAV_BG);
            lblFooterText.setForeground(TEXT_LIGHT);
            this.validate();
        }

        private void styleComponent(Component c, Color bg, Color fg, boolean bold, int size) {
            c.setBackground(bg); c.setForeground(fg);
            c.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        }

        private void prepWorkspace(String taskTitle, int gridRows) {
            dataDisplayGrid.removeAll();
            dataDisplayGrid.setLayout(new GridLayout(Math.max(gridRows, 12), 1, 0, 4));
            actionConsoleForm.removeAll();
            actionConsoleForm.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
            sortingActionBar.removeAll();

            Panel titlePanel = new Panel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setPreferredSize(new Dimension(1100, 32));
            titlePanel.setBackground(CURRENT_NAV_BG);
            lblConsoleTitle = new Label("ACTIVE TRACKING LAYER: " + taskTitle.toUpperCase());
            styleComponent(lblConsoleTitle, CURRENT_NAV_BG, TEXT_LIGHT, true, 11);
            titlePanel.add(lblConsoleTitle);
            actionConsoleForm.add(titlePanel);
        }

        private void loadGuestSidebar() {
            leftNavPanel.removeAll(); currentUser = ""; currentRole = "";
            lblUserSession.setText("Unassigned Client Connection   ");
            applyTheme(new Color(30, 41, 59), new Color(14, 165, 233));
            prepWorkspace("Signature Gate Access Control", 1);
            
            Label msg = new Label("Please complete signature gate clearance via the controls on the left side bar panel.", Label.CENTER);
            styleComponent(msg, BG_CANVAS, TEXT_DARK, true, 13);
            dataDisplayGrid.add(msg);

            Button bLog = new Button("Secure Account Login"); styleComponent(bLog, CURRENT_ACCENT, TEXT_LIGHT, true, 13);
            Button bReg = new Button("Register New Guest Node"); styleComponent(bReg, CURRENT_NAV_BG, TEXT_LIGHT, false, 13);
            bLog.addActionListener(e -> triggerLoginGate());
            bReg.addActionListener(e -> triggerRegisterGate());
            leftNavPanel.add(bLog); leftNavPanel.add(bReg);
            leftNavPanel.validate(); dataDisplayGrid.validate(); actionConsoleForm.validate();
        }

        private void loadAdminDashboard() {
            leftNavPanel.removeAll();
            applyTheme(new Color(153, 27, 27), new Color(239, 68, 68)); 
            String[] menus = {
                "--- ROOMS REGISTRY ---", "Manage Rooms Registry",
                "--- USER DIRECTORY ---", "Audit User Directory", "Create New Client Node",
                "--- OPERATIONS ---", "Review Active Bookings", "View Master Booking History",
                "--- AUDITS & BILLING ---", "View Master Billing History", "Generate Financial Audit",
                "--- CUSTOMER SATISFACTION ---", "Review Quality Feedback Logs",
                "--- TERMINAL ---", "Disconnect Session Node"
            };
            for (String m : menus) {
                if (m.startsWith("---")) {
                    Label l = new Label(m, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); leftNavPanel.add(l);
                } else {
                    Button b = new Button(m); styleComponent(b, m.contains("Disconnect") ? CURRENT_ACCENT : CURRENT_NAV_BG, TEXT_LIGHT, false, 12);
                    b.addActionListener(this); leftNavPanel.add(b);
                }
            }
            leftNavPanel.validate(); adminManageRooms("ID", "");
        }

        private void loadUserDashboard() {
            leftNavPanel.removeAll();
            applyTheme(new Color(6, 95, 70), new Color(16, 185, 129)); 
            String[] menus = {
                "--- VACANCY ENGINES ---", "Explore Available Rooms",
                "--- PERSONAL PORTAL ---", "My Reservation Receipts", "Submit Quality Feedback",
                "--- ACCOUNT PROFILE ---", "Account Profile Ledger", "Disconnect Session Node"
            };
            for (String m : menus) {
                if (m.startsWith("---")) {
                    Label l = new Label(m, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); leftNavPanel.add(l);
                } else {
                    Button b = new Button(m); styleComponent(b, m.contains("Disconnect") ? CURRENT_ACCENT : CURRENT_NAV_BG, TEXT_LIGHT, false, 12);
                    b.addActionListener(this); leftNavPanel.add(b);
                }
            }
            leftNavPanel.validate(); userExploreRooms("ID");
        }

        public void actionPerformed(ActionEvent ae) {
            String cmd = ae.getActionCommand();
            if (cmd.equals("Manage Rooms Registry")) adminManageRooms("ID", "");
            else if (cmd.equals("Audit User Directory")) adminAuditUsers();
            else if (cmd.equals("Create New Client Node")) adminCreateUserDirectly();
            else if (cmd.equals("Review Active Bookings")) adminReviewBookings();
            else if (cmd.equals("View Master Booking History")) adminViewMasterBookingHistory();
            else if (cmd.equals("View Master Billing History")) adminViewMasterBillingHistory();
            else if (cmd.equals("Generate Financial Audit")) adminGenerateGlobalReport();
            else if (cmd.equals("Review Quality Feedback Logs")) adminReviewFeedbackLogs();
            else if (cmd.equals("Explore Available Rooms")) userExploreRooms("ID");
            else if (cmd.equals("My Reservation Receipts")) userReservationLedger();
            else if (cmd.equals("Submit Quality Feedback")) userFeedbackCenter();
            else if (cmd.equals("Account Profile Ledger")) userProfileCenter();
            else if (cmd.equals("Disconnect Session Node")) loadGuestSidebar();
        }

        // Helper Method to retrieve profile metadata on demand
        private String[] lookupUserData(String username) {
            ArrayList<String[]> users = parseStream(USER_FILE);
            for(String[] u : users) {
                if(u[0].equals(username)) return u;
            }
            return new String[]{username, "Unknown", "User", "Deleted Profile", "000000", "None"};
        }

        // ==========================================================
        // FEATURE AREA 1: ADMIN REVIEW FEEDBACKS WITH CUSTOMER METRICS
        // ==========================================================
        private void adminReviewFeedbackLogs() {
            ArrayList<String[]> entries = parseStream(FEEDBACK_FILE);
            prepWorkspace("Master Customer Quality Feedback & Identity Logs", entries.size() + 1);

            Panel head = new Panel(new GridLayout(1, 5, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Guest User ID", "Customer Real Name", "Department Category", "Rating Matrix", "Context Remarks Summary"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);

            for(String[] d : entries) {
                // Feedback format: Username|DeptCategory|RatingStars|Remarks
                String[] userData = lookupUserData(d[0]);
                
                Panel row = new Panel(new GridLayout(1, 5, 5, 5)); row.setBackground(Color.WHITE);
                row.add(new Label(d[0], Label.CENTER));
                row.add(new Label(userData[3], Label.CENTER)); // Pulls Legal Full Name
                row.add(new Label(d[1], Label.CENTER));
                row.add(new Label(d[2] + " / 5 Stars", Label.CENTER));
                row.add(new Label(d[3], Label.CENTER));
                dataDisplayGrid.add(row);
            }
            centerContainerView.validate();
        }

        // ==========================================================
        // FEATURE AREA 2: ADMIN SHOW ENHANCED CUSTOMER DATA IN BILLING
        // ==========================================================
        private void adminViewMasterBillingHistory() {
            ArrayList<String[]> lines = parseStream(BOOKING_FILE);
            prepWorkspace("Comprehensive Master Customer Billing History & Audit Escrows", lines.size() + 1);

            Panel head = new Panel(new GridLayout(1, 6, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Invoice Ref ID", "Customer Name", "Contact Phone #", "Assigned Asset", "Total Bill Value", "Remittance Status"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);

            double sumGrossPaid = 0;
            for(String[] d : lines) {
                String[] customerProfile = lookupUserData(d[1]); // Match data mapping stream dynamically

                Panel row = new Panel(new GridLayout(1, 6, 5, 5)); row.setBackground(Color.WHITE);
                row.add(new Label("TXN-BILL-" + d[0], Label.CENTER));
                row.add(new Label(customerProfile[3], Label.CENTER)); // Customer Legal Name
                row.add(new Label(customerProfile[4], Label.CENTER)); // Customer Contact Phone Number
                row.add(new Label("Room Unit " + d[2], Label.CENTER));
                row.add(new Label("$" + d[6], Label.CENTER));
                
                Label lStatus = new Label(d[5].equalsIgnoreCase("Paid") || d[5].equalsIgnoreCase("CheckedOut") ? "REVENUE CLEARED" : "UNSETTLED ESCROW", Label.CENTER);
                if(d[5].equalsIgnoreCase("Paid") || d[5].equalsIgnoreCase("CheckedOut")) {
                    lStatus.setForeground(new Color(22, 163, 74));
                    sumGrossPaid += Double.parseDouble(d[6]);
                } else {
                    lStatus.setForeground(Color.ORANGE);
                }
                row.add(lStatus);
                dataDisplayGrid.add(row);
            }

            Label lblTotalAggregate = new Label("Gross Transacted Settled Ledger Liquidity Monitored inside Systems: $" + sumGrossPaid);
            lblTotalAggregate.setFont(new Font("SansSerif", Font.BOLD, 12));
            actionConsoleForm.add(lblTotalAggregate);
            centerContainerView.validate();
        }

        // ==========================================================
        // USER PORTAL: SYSTEM FEEDBACK SUBMISSION ENGINE WITH EXPANDED DATA
        // ==========================================================
        private void userFeedbackCenter() {
            prepWorkspace("Submit Quality Experience Matrix Metrics Form", 2);
            
            Choice chDept = new Choice(); chDept.add("Front Desk Management"); chDept.add("Room Service Operations"); chDept.add("Housekeeping Maintenance"); chDept.add("Dining Infrastructure");
            Choice chStars = new Choice(); for(int i=5; i>=1; i--) chStars.add(i + " Stars Evaluation");
            TextField tFb = new TextField(35); 
            
            Button bPush = new Button("Submit Formal Review Package"); styleComponent(bPush, CURRENT_ACCENT, TEXT_LIGHT, true, 11);
            bPush.addActionListener(e -> {
                if(!tFb.getText().trim().isEmpty()){ 
                    String starsVal = chStars.getSelectedItem().substring(0,1);
                    // Format pushed inside system stream: Username|DeptCategory|RatingStars|Remarks
                    pushLine(FEEDBACK_FILE, currentUser+"|"+chDept.getSelectedItem()+"|"+starsVal+"|"+tFb.getText().trim()); 
                    tFb.setText("");
                }
            });
            actionConsoleForm.add(new Label("Assigned Department Context:")); actionConsoleForm.add(chDept);
            actionConsoleForm.add(new Label("Rate Quality Service:")); actionConsoleForm.add(chStars);
            actionConsoleForm.add(new Label("Detailed Review Remarks:")); actionConsoleForm.add(tFb); 
            actionConsoleForm.add(bPush);
            centerContainerView.validate();
        }

        // ==========================================================
        // ACCOUNT SECURITY REGISTRATION SYSTEM VIA EXPANDED MODEL
        // ==========================================================
        private void triggerRegisterGate() {
            Dialog d = new Dialog(this, "Profile Configuration Setup Terminal", true); d.setLayout(new GridLayout(6, 2, 8, 8)); d.setSize(440, 260); d.setLocationRelativeTo(this);
            TextField u = new TextField(); TextField p = new TextField(); TextField n = new TextField();
            TextField ph = new TextField(); TextField sq = new TextField();

            d.add(new Label(" Account Username:")); d.add(u); 
            d.add(new Label(" Cipher Password:")); d.add(p); 
            d.add(new Label(" Full Legal Identity Name:")); d.add(n);
            d.add(new Label(" Mobile Contact Phone Number:")); d.add(ph);
            d.add(new Label(" First Vehicle Model (Security Answer):")); d.add(sq);

            Button b = new Button("Register Account Vector"); styleComponent(b, CURRENT_ACCENT, TEXT_LIGHT, true, 12); d.add(b);
            b.addActionListener(e -> {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {
                    // ID|Password|Role|FullName|Phone|SecurityAnswer
                    bw.write(u.getText().trim()+"|"+p.getText().trim()+"|User|"+n.getText().trim()+"|"+ph.getText().trim()+"|"+sq.getText().trim()+"\n"); 
                    d.dispose(); loadGuestSidebar();
                } catch (Exception ignored) {}
            });
            d.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){d.dispose();}}); d.setVisible(true);
        }

        // ==========================================================
        // STANDARD ROOM ENGINE CORE ARCHITECTURES
        // ==========================================================
        private void adminManageRooms(String sortBy, String searchFilter) {
            ArrayList<String[]> rawLines = parseStream(ROOM_FILE);
            ArrayList<String[]> lines = new ArrayList<>();
            for(String[] r : rawLines) { if(searchFilter.isEmpty() || r[0].contains(searchFilter)) lines.add(r); }
            if(sortBy.equals("PRICE")) Collections.sort(lines, (a,b)-> Double.compare(Double.parseDouble(a[2]), Double.parseDouble(b[2])));
            prepWorkspace("Asset Management Ledger Terminal", lines.size() + 1);

            Button sId = new Button("Sort Room #"); Button sPr = new Button("Sort Price"); TextField tSrch = new TextField(searchFilter, 8); 
            sortingActionBar.add(sId); sortingActionBar.add(sPr); sortingActionBar.add(new Label("Search Room:")); sortingActionBar.add(tSrch);
            sId.addActionListener(e -> adminManageRooms("ID", tSrch.getText().trim())); sPr.addActionListener(e -> adminManageRooms("PRICE", tSrch.getText().trim())); tSrch.addTextListener(e -> adminManageRooms(sortBy, tSrch.getText().trim()));

            Panel head = new Panel(new GridLayout(1, 4, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Room Key", "Architecture Style", "Nightly Fare", "Operational Status"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);

            TextField txtId = new TextField(6); TextField txtPrice = new TextField(8); Choice chStyle = new Choice(); chStyle.add("Standard Double"); chStyle.add("Executive Penthouse"); Choice chState = new Choice(); chState.add("Available"); chState.add("Booked"); chState.add("Maintenance");

            for(String[] d : lines) {
                Panel row = new Panel(new GridLayout(1, 4, 5, 5)); row.setBackground(Color.WHITE);
                Label l0 = new Label(d[0], Label.CENTER); Label l1 = new Label(d[1], Label.CENTER); Label l2 = new Label("$" + d[2], Label.CENTER); Label l3 = new Label(d[3], Label.CENTER);
                row.add(l0); row.add(l1); row.add(l2); row.add(l3);
                MouseAdapter rowClick = new MouseAdapter() { public void mousePressed(MouseEvent me) { selectedRecordId = d[0]; txtId.setText(d[0]); txtId.setEditable(false); txtPrice.setText(d[2]); chStyle.select(d[1]); chState.select(d[3]); } };
                row.addMouseListener(rowClick); l0.addMouseListener(rowClick); l1.addMouseListener(rowClick); l2.addMouseListener(rowClick); l3.addMouseListener(rowClick);
                dataDisplayGrid.add(row);
            }
            Button bAdd = new Button("Add Room"); Button bUp = new Button("Update Room"); Button bDel = new Button("Delete Room");
            styleComponent(bUp, CURRENT_ACCENT, TEXT_LIGHT, true, 11); styleComponent(bDel, Color.BLACK, TEXT_LIGHT, false, 11);
            bAdd.addActionListener(e -> { pushLine(ROOM_FILE, txtId.getText().trim()+"|"+chStyle.getSelectedItem()+"|"+txtPrice.getText().trim()+"|"+chState.getSelectedItem()); adminManageRooms("ID", ""); });
            bUp.addActionListener(e -> { if(!selectedRecordId.isEmpty()) { modifyStreamRecord(ROOM_FILE,0,selectedRecordId,1,chStyle.getSelectedItem()); modifyStreamRecord(ROOM_FILE,0,selectedRecordId,2,txtPrice.getText().trim()); modifyStreamRecord(ROOM_FILE,0,selectedRecordId,3,chState.getSelectedItem()); selectedRecordId=""; adminManageRooms("ID", ""); } });
            bDel.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ deleteStreamRecord(ROOM_FILE,0,selectedRecordId); selectedRecordId=""; adminManageRooms("ID", ""); } });
            actionConsoleForm.add(new Label("Room ID:")); actionConsoleForm.add(txtId); actionConsoleForm.add(new Label("Style:")); actionConsoleForm.add(chStyle); actionConsoleForm.add(new Label("Price:")); actionConsoleForm.add(txtPrice); actionConsoleForm.add(new Label("State:")); actionConsoleForm.add(chState); actionConsoleForm.add(bAdd); actionConsoleForm.add(bUp); actionConsoleForm.add(bDel);
            centerContainerView.validate();
        }

        private void adminAuditUsers() {
            ArrayList<String[]> lines = parseStream(USER_FILE); prepWorkspace("Identity Access List Matrix Control Base", lines.size()+1);
            Panel head = new Panel(new GridLayout(1, 3, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"User ID Key", "Legal Identity String Name", "Clearance Permissions Level"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);
            TextField tId = new TextField(8); TextField tName = new TextField(15); Choice cRole = new Choice(); cRole.add("User"); cRole.add("Admin");
            for(String[] d : lines) {
                Panel row = new Panel(new GridLayout(1, 3, 5, 5)); row.setBackground(Color.WHITE);
                Label l0 = new Label(d[0], Label.CENTER); Label l1 = new Label(d[3], Label.CENTER); Label l2 = new Label(d[2], Label.CENTER);
                row.add(l0); row.add(l1); row.add(l2);
                MouseAdapter userClick = new MouseAdapter() { public void mousePressed(MouseEvent me) { selectedRecordId = d[0]; tId.setText(d[0]); tId.setEditable(false); tName.setText(d[3]); cRole.select(d[2]); } };
                row.addMouseListener(userClick); l0.addMouseListener(userClick); l1.addMouseListener(userClick); l2.addMouseListener(userClick);
                dataDisplayGrid.add(row);
            }
            Button bUp = new Button("Commit Edit User Changes"); Button bDel = new Button("Delete Users Node");
            styleComponent(bUp, CURRENT_ACCENT, TEXT_LIGHT, true, 11); styleComponent(bDel, Color.BLACK, TEXT_LIGHT, false, 11);
            bUp.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ modifyStreamRecord(USER_FILE, 0, selectedRecordId, 3, tName.getText().trim()); modifyStreamRecord(USER_FILE, 0, selectedRecordId, 2, cRole.getSelectedItem()); selectedRecordId=""; adminAuditUsers(); } });
            bDel.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ deleteStreamRecord(USER_FILE,0,selectedRecordId); selectedRecordId=""; adminAuditUsers(); } });
            actionConsoleForm.add(new Label("User Handle ID:")); actionConsoleForm.add(tId); actionConsoleForm.add(new Label("Full Name:")); actionConsoleForm.add(tName); actionConsoleForm.add(new Label("System Role:")); actionConsoleForm.add(cRole); actionConsoleForm.add(bUp); actionConsoleForm.add(bDel);
            centerContainerView.validate();
        }

        private void adminCreateUserDirectly() {
            prepWorkspace("Admin Override Manual Add Customer Utility", 2); TextField u = new TextField(10); TextField p = new TextField(10); TextField n = new TextField(15); Button b = new Button("Provision Custom Account Entry Node"); styleComponent(b, CURRENT_ACCENT, TEXT_LIGHT, true, 12);
            b.addActionListener(e -> { if(!u.getText().trim().isEmpty()) { pushLine(USER_FILE, u.getText().trim()+"|"+p.getText().trim()+"|User|"+n.getText().trim()+"|999999|None"); adminAuditUsers(); } });
            actionConsoleForm.add(new Label("Set Handle ID:")); actionConsoleForm.add(u); actionConsoleForm.add(new Label("Set Password:")); actionConsoleForm.add(p); actionConsoleForm.add(new Label("Set Legal Name:")); actionConsoleForm.add(n); actionConsoleForm.add(b);
            centerContainerView.validate();
        }

        private void adminReviewBookings() {
            ArrayList<String[]> lines = parseStream(BOOKING_FILE); prepWorkspace("Global Operations Execution Pipeline Desk", lines.size() + 1);
            Panel head = new Panel(new GridLayout(1, 5, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Voucher ID", "User Handle", "Room Assigned", "Aggregate Bill", "Processing State"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);
            TextField tBId = new TextField(6); TextField tBillAmt = new TextField(8); tBillAmt.setEditable(false);
            for(String[] d : lines) {
                Panel row = new Panel(new GridLayout(1, 5, 5, 5)); if(d[5].equalsIgnoreCase("Paid")) row.setBackground(new Color(220, 252, 231)); else row.setBackground(Color.WHITE);
                Label l0 = new Label("#" + d[0], Label.CENTER); Label l1 = new Label(d[1], Label.CENTER); Label l2 = new Label("Room " + d[2], Label.CENTER); Label l3 = new Label("$" + d[6], Label.CENTER); Label l4 = new Label(d[5].toUpperCase(), Label.CENTER);
                if(d[5].equalsIgnoreCase("Paid")) l4.setForeground(new Color(21, 128, 61));
                row.add(l0); row.add(l1); row.add(l2); row.add(l3); row.add(l4);
                MouseAdapter bookingClick = new MouseAdapter() { public void mousePressed(MouseEvent me) { selectedRecordId = d[0]; tBId.setText(d[0]); tBillAmt.setText(d[6]); } };
                row.addMouseListener(bookingClick); l0.addMouseListener(bookingClick); l1.addMouseListener(bookingClick); l2.addMouseListener(bookingClick); l3.addMouseListener(bookingClick); l4.addMouseListener(bookingClick);
                dataDisplayGrid.add(row);
            }
            Button bApprove = new Button("Approve Booking"); Button bIn = new Button("Check-In Customer"); Button bOut = new Button("Check-Out Customer");
            styleComponent(bApprove, CURRENT_ACCENT, TEXT_LIGHT, true, 11); styleComponent(bIn, Color.DARK_GRAY, TEXT_LIGHT, false, 11); styleComponent(bOut, Color.BLACK, TEXT_LIGHT, false, 11);
            bApprove.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ modifyStreamRecord(BOOKING_FILE,0,selectedRecordId,5,"Approved"); adminReviewBookings(); } });
            bIn.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ modifyStreamRecord(BOOKING_FILE,0,selectedRecordId,5,"CheckedIn"); adminReviewBookings(); } });
            bOut.addActionListener(e -> { if(!selectedRecordId.isEmpty()){ modifyStreamRecord(BOOKING_FILE,0,selectedRecordId,5,"CheckedOut"); adminReviewBookings(); } });
            actionConsoleForm.add(new Label("Target Voucher ID:")); actionConsoleForm.add(tBId); actionConsoleForm.add(new Label("Invoice Value:")); actionConsoleForm.add(tBillAmt); actionConsoleForm.add(bApprove); actionConsoleForm.add(bIn); actionConsoleForm.add(bOut);
            centerContainerView.validate();
        }

        private void adminViewMasterBookingHistory() {
            ArrayList<String[]> lines = parseStream(BOOKING_FILE); prepWorkspace("Master Corporate Reservation History Log Archives", lines.size() + 1);
            Panel head = new Panel(new GridLayout(1, 5, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Voucher ID Ref", "Guest Profile Handle", "Asset Room Code", "Date Threshold Window", "Historical Lifespan Status"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);
            for(String[] d : lines) {
                Panel row = new Panel(new GridLayout(1, 5, 5, 5)); row.setBackground(Color.WHITE);
                row.add(new Label("#" + d[0], Label.CENTER)); row.add(new Label(d[1], Label.CENTER)); row.add(new Label("Room Unit " + d[2], Label.CENTER)); row.add(new Label(d[3] + " to " + d[4], Label.CENTER));
                Label lState = new Label(d[5].toUpperCase(), Label.CENTER); if(d[5].equalsIgnoreCase("Cancelled")) lState.setForeground(Color.RED); else if (d[5].equalsIgnoreCase("Paid") || d[5].equalsIgnoreCase("CheckedOut")) lState.setForeground(new Color(22, 163, 74));
                row.add(lState); dataDisplayGrid.add(row);
            }
            centerContainerView.validate();
        }

        private void adminGenerateGlobalReport() {
            prepWorkspace("Financial Performance Intelligence Reports Summary", 5); ArrayList<String[]> bills = parseStream(BOOKING_FILE); double settledRevenue = 0; double pendingEscrow = 0; int activeStays = 0;
            for(String[] b : bills) {
                double val = Double.parseDouble(b[6]); if(b[5].equalsIgnoreCase("Paid") || b[5].equalsIgnoreCase("CheckedOut")) settledRevenue += val; else if (!b[5].equalsIgnoreCase("Cancelled")) pendingEscrow += val; if(b[5].equalsIgnoreCase("CheckedIn")) activeStays++;
            }
            dataDisplayGrid.add(new Label("   ========== CORPORATE REVENUE & AUDITING LEDGER ==========")); dataDisplayGrid.add(new Label("   Confirmed Settled Revenue (Paid Invoices): $" + settledRevenue)); dataDisplayGrid.add(new Label("   Pending Unsettled Receivables (Awaiting Payment): $" + pendingEscrow)); dataDisplayGrid.add(new Label("   Active Occupied Rooms Inside Complex: " + activeStays)); dataDisplayGrid.add(new Label("   Total Logged History Invoices Scanned: " + bills.size()));
            centerContainerView.validate();
        }

        private void userExploreRooms(String sortBy) {
            ArrayList<String[]> lines = parseStream(ROOM_FILE); prepWorkspace("Live Inventory Query Booking Engine Module", lines.size() + 1);
            Panel head = new Panel(new GridLayout(1, 3, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Unit Reference Code", "Architectural Layout Spec", "Base Price Standard Cost / Day"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);
            TextField tRoom = new TextField(6); TextField tBase = new TextField(8); tBase.setEditable(false); Choice cNights = new Choice(); for(int i=1; i<=7; i++) cNights.add(i + " Days Allocation Stay"); Choice cAddon = new Choice(); cAddon.add("No Addons"); cAddon.add("Premium Gym Pack (+$50)"); cAddon.add("All-Inclusive Catering (+$150)");
            for(String[] d : lines) {
                if(!d[3].equalsIgnoreCase("Available")) continue;
                Panel row = new Panel(new GridLayout(1, 3, 5, 5)); row.setBackground(Color.WHITE);
                Label l0 = new Label(d[0], Label.CENTER); Label l1 = new Label(d[1], Label.CENTER); Label l2 = new Label(d[2], Label.CENTER); row.add(l0); row.add(l1); row.add(l2);
                MouseAdapter browseClick = new MouseAdapter() { public void mousePressed(MouseEvent me) { selectedRecordId = d[0]; tRoom.setText(d[0]); tBase.setText(d[2]); } };
                row.addMouseListener(browseClick); l0.addMouseListener(browseClick); l1.addMouseListener(browseClick); l2.addMouseListener(browseClick); dataDisplayGrid.add(row);
            }
            Button bBook = new Button("Book Room Vouchers"); styleComponent(bBook, CURRENT_ACCENT, TEXT_LIGHT, true, 11);
            bBook.addActionListener(e -> {
                if(!selectedRecordId.isEmpty()) {
                    double calculatedCost = Double.parseDouble(tBase.getText()) * (cNights.getSelectedIndex()+1); if(cAddon.getSelectedIndex() == 1) calculatedCost += 50; if(cAddon.getSelectedIndex() == 2) calculatedCost += 150;
                    pushLine(BOOKING_FILE, ((int)(Math.random()*100000)) + "|" + currentUser + "|" + selectedRecordId + "|2026-10-01|2026-10-05|Pending|" + calculatedCost); selectedRecordId = ""; userReservationLedger();
                }
            });
            actionConsoleForm.add(new Label("Target Code:")); actionConsoleForm.add(tRoom); actionConsoleForm.add(tBase); actionConsoleForm.add(new Label("Duration:")); actionConsoleForm.add(cNights); actionConsoleForm.add(new Label("Add Extra Service Form:")); actionConsoleForm.add(cAddon); actionConsoleForm.add(bBook);
            centerContainerView.validate();
        }

        private void userReservationLedger() {
            ArrayList<String[]> lines = parseStream(BOOKING_FILE); prepWorkspace("Personal Voucher Receipt Historical Ledger Matrix Desk", lines.size()+1);
            Panel head = new Panel(new GridLayout(1, 4, 5, 5)); head.setBackground(CURRENT_NAV_BG);
            String[] cells = {"Voucher ID Code", "Target Room Code", "Total Invoiced Bill Due", "Current System Status"};
            for(String c: cells) { Label l = new Label(c, Label.CENTER); styleComponent(l, CURRENT_NAV_BG, TEXT_LIGHT, true, 11); head.add(l); }
            dataDisplayGrid.add(head);
            TextField tB = new TextField(8); tB.setEditable(false); TextField tS = new TextField(10); tS.setEditable(false); TextField tAmt = new TextField(8); tAmt.setEditable(false);
            for(String[] d : lines) {
                if(!d[1].equals(currentUser)) continue;
                Panel row = new Panel(new GridLayout(1, 4, 5, 5)); row.setBackground(Color.WHITE);
                Label l0 = new Label("#"+d[0], Label.CENTER); Label l1 = new Label("Unit "+d[2], Label.CENTER); Label l2 = new Label("$"+d[6], Label.CENTER); Label l3 = new Label(d[5].toUpperCase(), Label.CENTER); row.add(l0); row.add(l1); row.add(l2); row.add(l3);
                MouseAdapter ledgerClick = new MouseAdapter() { public void mousePressed(MouseEvent me) { selectedRecordId = d[0]; tB.setText(d[0]); tS.setText(d[5]); tAmt.setText(d[6]); } };
                row.addMouseListener(ledgerClick); l0.addMouseListener(ledgerClick); l1.addMouseListener(ledgerClick); l2.addMouseListener(ledgerClick); l3.addMouseListener(ledgerClick); dataDisplayGrid.add(row);
            }
            Button bCancel = new Button("Cancel Booking Order"); styleComponent(bCancel, Color.BLACK, TEXT_LIGHT, false, 11); Button bPayNow = new Button("Pay Invoice Balance Now"); styleComponent(bPayNow, new Color(22, 163, 74), TEXT_LIGHT, true, 11); Button bViewBill = new Button("View Bill Statement Details"); styleComponent(bViewBill, CURRENT_NAV_BG, TEXT_LIGHT, false, 11);
            bCancel.addActionListener(e -> { if(!selectedRecordId.isEmpty() && tS.getText().equalsIgnoreCase("Pending")) { modifyStreamRecord(BOOKING_FILE, 0, selectedRecordId, 5, "Cancelled"); selectedRecordId=""; userReservationLedger(); } });
            bPayNow.addActionListener(e -> { if(!selectedRecordId.isEmpty() && tS.getText().equalsIgnoreCase("Approved")) triggerPaymentGatewayModal(selectedRecordId, tAmt.getText()); });
            bViewBill.addActionListener(e -> { if(!selectedRecordId.isEmpty()) triggerViewBillDialogModal(selectedRecordId, tAmt.getText(), tS.getText()); });
            actionConsoleForm.add(new Label("Selected Voucher:")); actionConsoleForm.add(tB); actionConsoleForm.add(new Label("Cost:")); actionConsoleForm.add(tAmt); actionConsoleForm.add(new Label("State:")); actionConsoleForm.add(tS); actionConsoleForm.add(bCancel); actionConsoleForm.add(bPayNow); actionConsoleForm.add(bViewBill);
            centerContainerView.validate();
        }

        private void triggerViewBillDialogModal(String bId, String cost, String status) {
            Dialog d = new Dialog(this, "Invoice Breakdown Bill Statement", true); d.setLayout(new GridLayout(5, 1, 10, 10)); d.setSize(450, 250); d.setLocationRelativeTo(this);
            d.add(new Label("   ================ GRAND HORIZON RESORT INVOICE ================"));
            d.add(new Label("   Booking Reference Transaction ID Block: #" + bId));
            d.add(new Label("   Gross Final Value Valuation Calculated: $" + cost));
            d.add(new Label("   Escrow Clearing Status: [" + status.toUpperCase() + "]"));
            Button bClose = new Button("Dismiss Bill Receipt Viewer"); bClose.addActionListener(e -> d.dispose()); d.add(bClose);
            d.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){d.dispose();}}); d.setVisible(true);
        }

        private void triggerPaymentGatewayModal(String bookingId, String invoiceValue) {
            Dialog d = new Dialog(this, "Secure Gateway Check-Out Node Terminal", true); d.setLayout(new GridLayout(4, 2, 10, 10)); d.setSize(400, 200); d.setLocationRelativeTo(this);
            TextField cardNum = new TextField("4111 2222 3333 4444"); d.add(new Label(" Settling Booking Voucher:")); d.add(new Label("#" + bookingId)); d.add(new Label(" Amount Due Clearances:")); d.add(new Label("$" + invoiceValue)); d.add(new Label(" Dummy Card Allocation:")); d.add(cardNum);
            Button processBtn = new Button("Authorize Electronic Remittance"); styleComponent(processBtn, new Color(22, 163, 74), TEXT_LIGHT, true, 11); d.add(processBtn);
            processBtn.addActionListener(e -> { modifyStreamRecord(BOOKING_FILE, 0, bookingId, 5, "Paid"); selectedRecordId = ""; d.dispose(); userReservationLedger(); });
            d.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){d.dispose();}}); d.setVisible(true);
        }

        private void userProfileCenter() {
            prepWorkspace("Identity Bio Dossier Vault", 5); ArrayList<String[]> lines = parseStream(USER_FILE); TextField tN = new TextField(15); TextField tP = new TextField(15); tP.setEchoChar('*');
            for(String[] s : lines) {
                if(s[0].equals(currentUser)) {
                    dataDisplayGrid.add(new Label("   View Profile Token Access Handle ID: " + s[0])); dataDisplayGrid.add(new Label("   Operational Structural Role Hierarchy: [" + s[2] + "]")); tN.setText(s[3]);
                }
            }
            Button bSave = new Button("Update Profile Info"); Button bPass = new Button("Change Password"); styleComponent(bSave, CURRENT_ACCENT, TEXT_LIGHT, true, 11); styleComponent(bPass, Color.DARK_GRAY, TEXT_LIGHT, false, 11);
            bSave.addActionListener(e -> { modifyStreamRecord(USER_FILE, 0, currentUser, 3, tN.getText().trim()); userProfileCenter(); });
            bPass.addActionListener(e -> { modifyStreamRecord(USER_FILE, 0, currentUser, 1, tP.getText().trim()); userProfileCenter(); });
            actionConsoleForm.add(new Label("Edit Real Name String:")); actionConsoleForm.add(tN); actionConsoleForm.add(bSave); actionConsoleForm.add(new Label("Set New Passphrase:")); actionConsoleForm.add(tP); actionConsoleForm.add(bPass);
            centerContainerView.validate();
        }

        private void triggerLoginGate() {
            Dialog d = new Dialog(this, "Verification Terminal", true); d.setLayout(new GridLayout(3, 2, 10, 10)); d.setSize(360, 150); d.setLocationRelativeTo(this);
            TextField u = new TextField(); TextField p = new TextField(); p.setEchoChar('*');
            d.add(new Label(" Username/ID:")); d.add(u); d.add(new Label(" Password:")); d.add(p);
            Button b = new Button("Login Profile Node"); styleComponent(b, CURRENT_ACCENT, TEXT_LIGHT, true, 12); d.add(b);
            b.addActionListener(e -> {
                try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
                    String s; boolean matched = false;
                    while ((s = br.readLine()) != null) {
                        String[] arr = s.split("\\|"); if (arr[0].equals(u.getText().trim()) && arr[1].equals(p.getText().trim())) { currentUser = arr[0]; currentRole = arr[2]; matched = true; break; }
                    }
                    if (matched) {
                        lblUserSession.setText("Operator Connection Active: " + currentUser.toUpperCase() + " [" + currentRole + "]   "); d.dispose();
                        if (currentRole.equalsIgnoreCase("Admin")) loadAdminDashboard(); else loadUserDashboard();
                    }
                } catch (Exception ignored) {}
            });
            d.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){d.dispose();}}); d.setVisible(true);
        }
    }

    // ==========================================================
    // BACKEND STREAM IO WORKERS
    // ==========================================================
    private static synchronized ArrayList<String[]> parseStream(String path) {
        ArrayList<String[]> collection = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) { if (!line.trim().isEmpty()) collection.add(line.split("\\|")); }
        } catch (IOException ignored) {}
        return collection;
    }

    private static synchronized void pushLine(String path, String content) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) { bw.write(content + "\n"); } catch (IOException ignored) {}
    }

    private static synchronized void modifyStreamRecord(String filepath, int sIdx, String sVal, int tIdx, String newVal) {
        File fOriginal = new File(filepath); File fTemp = new File("temp.txt");
        try (BufferedReader br = new BufferedReader(new FileReader(fOriginal)); BufferedWriter bw = new BufferedWriter(new FileWriter(fTemp))) {
            String s;
            while ((s = br.readLine()) != null) {
                String[] split = s.split("\\|");
                if (split.length > sIdx && split[sIdx].equals(sVal)) {
                    split[tIdx] = newVal; StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < split.length; i++) sb.append(split[i]).append(i == split.length - 1 ? "" : "|");
                    s = sb.toString();
                }
                bw.write(s + "\n");
            }
        } catch (IOException ignored) {}
        fOriginal.delete(); fTemp.renameTo(fOriginal);
    }

    private static synchronized void deleteStreamRecord(String filepath, int sIdx, String sVal) {
        File fOriginal = new File(filepath); File fTemp = new File("temp.txt");
        try (BufferedReader br = new BufferedReader(new FileReader(fOriginal)); BufferedWriter bw = new BufferedWriter(new FileWriter(fTemp))) {
            String s;
            while ((s = br.readLine()) != null) {
                String[] split = s.split("\\|"); if (split.length > sIdx && split[sIdx].equals(sVal)) continue;
                bw.write(s + "\n");
            }
        } catch (IOException ignored) {}
        fOriginal.delete(); fTemp.renameTo(fOriginal);
    }
}