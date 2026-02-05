package project1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Bank_management2 extends JFrame {

    // INPUT FIELDS
    private JTextField accNo, fullName, fatherName, motherName, dob, gender, mobile,
            email, address, accType, ifsc, branch, openingBal;
    private JPasswordField password;

    Connection conn;

    public Bank_management2() {
        setTitle("Bank Account Registration");
        setSize(520, 750);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        connectDB();
        createFormUI();

        setVisible(true);
    }

    // DATABASE CONNECTION
    private void connectDB() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/bank_details", "root", "123456");
            System.out.println("Database Connected!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Not Connected!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // REGISTRATION FORM UI
    private void createFormUI() {

        JLabel title = new JLabel("Create Bank Account");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(150, 20, 300, 30);
        add(title);

        String[] labels = {
                "Account No", "Full Name", "Father Name", "Mother Name", "Date of Birth (yyyy-MM-dd)",
                "Gender", "Mobile", "Email", "Password", "Address",
                "Account Type", "IFSC", "Branch", "Opening Balance"
        };

        JTextField[] fields = new JTextField[labels.length];
        int y = 70;

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setBounds(40, y, 150, 25);
            add(lbl);

            if (labels[i].equals("Password")) {
                password = new JPasswordField();
                password.setBounds(200, y, 260, 25);
                add(password);
            } else {
                fields[i] = new JTextField();
                fields[i].setBounds(200, y, 260, 25);
                add(fields[i]);
            }
            y += 35;
        }

        // Assign fields
        accNo = fields[0];fullName = fields[1];fatherName = fields[2];motherName = fields[3];
        dob = fields[4]; gender = fields[5]; mobile = fields[6]; email = fields[7];
        address = fields[9]; accType = fields[10]; ifsc = fields[11]; branch = fields[12];
        openingBal = fields[13];

        // BUTTONS
        JButton createBtn = new JButton("Create Account");
        createBtn.setBounds(110, y, 150, 40);
        createBtn.setFont(new Font("Arial", Font.BOLD, 14));
        add(createBtn);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(280, y, 150, 40);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        add(loginBtn);

        // BUTTON ACTIONS
        createBtn.addActionListener(e -> createAccount());
        loginBtn.addActionListener(e -> openLoginDialog());
    }

    // CREATE ACCOUNT
    private void createAccount() {
        try {
            if (accNo.getText().isEmpty() || fullName.getText().isEmpty() ||
                dob.getText().isEmpty() || email.getText().isEmpty() ||
                password.getPassword().length == 0 || openingBal.getText().isEmpty()) {

                JOptionPane.showMessageDialog(this, "Please fill all required fields!");
                return;
            }

            java.sql.Date dobDate;
            try { dobDate = java.sql.Date.valueOf(dob.getText()); }
            catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Date must be yyyy-MM-dd");
                return;
            }

            double balance;
            try { balance = Double.parseDouble(openingBal.getText()); }
            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Opening balance must be numeric!");
                return;
            }

            String sql = "INSERT INTO accounts(account_no, full_name, father_name, mother_name, date_of_birth, gender, mobile, email, password, address, account_type, ifsc, branch, opening_balance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, accNo.getText());
            pst.setString(2, fullName.getText());
            pst.setString(3, fatherName.getText());
            pst.setString(4, motherName.getText());
            pst.setDate(5, dobDate);
            pst.setString(6, gender.getText());
            pst.setString(7, mobile.getText());
            pst.setString(8, email.getText());
            pst.setString(9, new String(password.getPassword()));
            pst.setString(10, address.getText());
            pst.setString(11, accType.getText());
            pst.setString(12, ifsc.getText());
            pst.setString(13, branch.getText());
            pst.setDouble(14, balance);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account Created Successfully!");

            // clear form
            accNo.setText(""); fullName.setText(""); fatherName.setText(""); motherName.setText("");
            dob.setText(""); gender.setText(""); mobile.setText(""); email.setText("");
            password.setText(""); address.setText(""); accType.setText(""); ifsc.setText("");
            branch.setText(""); openingBal.setText("");

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // LOGIN POPUP
    private void openLoginDialog() {
        JDialog login = new JDialog(this, "Login", true);
        login.setSize(350, 220);
        login.setLayout(null);

        JLabel emailLbl = new JLabel("Email:");
        emailLbl.setBounds(30, 30, 100, 25);
        login.add(emailLbl);

        JTextField emailField = new JTextField();
        emailField.setBounds(120, 30, 180, 25);
        login.add(emailField);

        JLabel passLbl = new JLabel("Password:");
        passLbl.setBounds(30, 70, 100, 25);
        login.add(passLbl);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(120, 70, 180, 25);
        login.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(120, 120, 100, 30);
        login.add(loginBtn);

        loginBtn.addActionListener(e -> loginUser(emailField.getText(), new String(passField.getPassword()), login));

        login.setLocationRelativeTo(this);
        login.setVisible(true);
    }

    // LOGIN CHECK
    private void loginUser(String emailVal, String passVal, JDialog dialog) {
        try {
            String sql = "SELECT * FROM accounts WHERE email=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, emailVal);
            pst.setString(2, passVal);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                dialog.dispose();
                new Dashboard(rs.getString("full_name")); // open full dashboard
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password!");
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

 // Replace your existing Dashboard inner class with this implementation:
    class Dashboard extends JDialog {

        private JTextField searchField;
        private JButton searchBtn, depositBtn, withdrawBtn, checkBalanceBtn,
                transferBtn, deleteBtn, updateBtn;
        private JButton refreshSearchBtn, refreshHighestBtn, refreshAllBtn;
        private JTable accountTable, transactionTable, highestTable, allAccountsTable;
        private DefaultTableModel accountModel, transactionModel, highestModel, allModel;

        public Dashboard(String userName) {
            super(Bank_management2.this, "Dashboard - " + userName, true);
            setSize(980, 750);
            setLayout(null);
            setLocationRelativeTo(Bank_management2.this);

            JLabel welcome = new JLabel("Welcome, " + userName);
            welcome.setFont(new Font("Arial", Font.BOLD, 22));
            welcome.setBounds(360, 10, 400, 30);
            add(welcome);

            // SEARCH
            JLabel searchLbl = new JLabel("Search Account No:");
            searchLbl.setBounds(20, 60, 150, 25);
            add(searchLbl);

            searchField = new JTextField();
            searchField.setBounds(160, 60, 200, 25);
            add(searchField);

            searchBtn = new JButton("Search");
            searchBtn.setBounds(370, 60, 100, 25);
            add(searchBtn);
            searchBtn.addActionListener(e -> searchAccount());

            // ACTION BUTTONS
            depositBtn = new JButton("Deposit");
            withdrawBtn = new JButton("Withdraw");
            checkBalanceBtn = new JButton("Check Balance");
            transferBtn = new JButton("Transfer");
            updateBtn = new JButton("Update");
            deleteBtn = new JButton("Delete");

            JButton[] buttons = {depositBtn, withdrawBtn, checkBalanceBtn, transferBtn, updateBtn, deleteBtn};

            int bx = 20, by = 100;
            for (JButton btn : buttons) {
                btn.setBounds(bx, by, 140, 30);
                add(btn);
                bx += 150;
                if (bx > 780) { bx = 20; by += 40; }
            }

            depositBtn.addActionListener(e -> openDepositDialog());
            withdrawBtn.addActionListener(e -> openWithdrawDialog());
            checkBalanceBtn.addActionListener(e -> checkBalance());
            transferBtn.addActionListener(e -> openTransferDialog());
            deleteBtn.addActionListener(e -> openDeleteDialog());
            updateBtn.addActionListener(e -> openUpdateDialog());

            // Table 1: search results
            refreshSearchBtn = new JButton("Refresh Search Result");
            refreshSearchBtn.setBounds(20, 160, 180, 25);
            add(refreshSearchBtn);
            refreshSearchBtn.addActionListener(e -> {
                if (searchField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Enter account number first.");
                } else searchAccount();
            });

            accountModel = new DefaultTableModel();
            accountTable = new JTable(accountModel);
            accountModel.setColumnIdentifiers(new String[]{"Account No", "Full Name", "Balance", "Account Type", 
            		"IFSC", "Branch"});
            JScrollPane accountScroll = new JScrollPane(accountTable);
            accountScroll.setBounds(20, 190, 620, 150);
            add(accountScroll);

            // Table 2: transactions
            JLabel transLbl = new JLabel("Transactions (for searched account):");
            transLbl.setBounds(20, 350, 300, 20);
            add(transLbl);

            transactionModel = new DefaultTableModel();
            transactionTable = new JTable(transactionModel);
            transactionModel.setColumnIdentifiers(new String[]{"Date", "Type", "Amount", "Balance"});
            JScrollPane transScroll = new JScrollPane(transactionTable);
            transScroll.setBounds(20, 380, 620, 160);
            add(transScroll);

            // Table 3: Highest deposit
            JLabel highLbl = new JLabel("Highest Deposit");
            highLbl.setBounds(660, 140, 200, 20);
            add(highLbl);

            refreshHighestBtn = new JButton("Refresh Highest");
            refreshHighestBtn.setBounds(660, 160, 140, 25);
            add(refreshHighestBtn);
            refreshHighestBtn.addActionListener(e -> refreshHighestDeposit());

            highestModel = new DefaultTableModel();
            highestTable = new JTable(highestModel);
            highestModel.setColumnIdentifiers(new String[]{"Account No", "Full Name", "Balance"});
            JScrollPane highScroll = new JScrollPane(highestTable);
            highScroll.setBounds(660, 190, 300, 140);
            add(highScroll);

            // Table 4: all accounts
            JLabel allLbl = new JLabel("All Accounts");
            allLbl.setBounds(660, 350, 200, 20);
            add(allLbl);

            refreshAllBtn = new JButton("Refresh All Accounts");
            refreshAllBtn.setBounds(660, 370, 160, 25);
            add(refreshAllBtn);
            refreshAllBtn.addActionListener(e -> refreshAllAccounts());

            allModel = new DefaultTableModel();
            allAccountsTable = new JTable(allModel);
            allModel.setColumnIdentifiers(new String[]{"Account No", "Full Name", "Balance", "IFSC", "Branch"});
            JScrollPane allScroll = new JScrollPane(allAccountsTable);
            allScroll.setBounds(660, 400, 300, 220);
            add(allScroll);

            refreshHighestDeposit();
            refreshAllAccounts();

            setVisible(true);
        }

        // -------------------- SEARCH ACCOUNT --------------------
        private void searchAccount() {
            String accNo = searchField.getText().trim();
            if (accNo.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Account Number!"); return; }

            try {
                accountModel.setRowCount(0);
                transactionModel.setRowCount(0);

                PreparedStatement pst = conn.prepareStatement(
                        "SELECT account_no, full_name, opening_balance, account_type, ifsc, "
                        + "branch FROM accounts WHERE account_no=?");
                pst.setString(1, accNo);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    accountModel.addRow(new Object[]{
                            rs.getString("account_no"),
                            rs.getString("full_name"),
                            rs.getDouble("opening_balance"),
                            rs.getString("account_type"),
                            rs.getString("ifsc"),
                            rs.getString("branch")
                    });

                    PreparedStatement pstTrans = conn.prepareStatement(
                            "SELECT date, type, amount, balance FROM transactions WHERE account_no=? ORDER BY date DESC");
                    pstTrans.setString(1, accNo);

                    ResultSet rsTrans = pstTrans.executeQuery();
                    while (rsTrans.next()) {
                        transactionModel.addRow(new Object[]{
                                rsTrans.getTimestamp("date"),
                                rsTrans.getString("type"),
                                rsTrans.getDouble("amount"),
                                rsTrans.getDouble("balance")
                        });
                        searchField.setText("");;
                    }
                } else JOptionPane.showMessageDialog(this, "Account Not Found!");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
            }
        }

        // -------------------- DEPOSIT --------------------
        private void openDepositDialog() {
            JDialog dlg = new JDialog(this, "Deposit", true);
            dlg.setSize(360, 260);
            dlg.setLayout(null);

            JTextField accField = new JTextField();
            JTextField ifscField = new JTextField();
            JTextField branchField = new JTextField();
            JTextField amtField = new JTextField();

            JLabel accLbl = new JLabel("Account No:"); accLbl.setBounds(20,20,100,25);
            JLabel ifscLbl = new JLabel("IFSC:"); ifscLbl.setBounds(20,60,100,25);
            JLabel branchLbl = new JLabel("Branch:"); branchLbl.setBounds(20,100,100,25);
            JLabel amtLbl = new JLabel("Amount:"); amtLbl.setBounds(20,140,100,25);

            accField.setBounds(130,20,190,25);
            ifscField.setBounds(130,60,190,25);
            branchField.setBounds(130,100,190,25);
            amtField.setBounds(130,140,190,25);

            dlg.add(accLbl); dlg.add(accField);
            dlg.add(ifscLbl); dlg.add(ifscField);
            dlg.add(branchLbl); dlg.add(branchField);
            dlg.add(amtLbl); dlg.add(amtField);

            JButton ok = new JButton("Deposit");
            ok.setBounds(110, 180, 120, 30);
            dlg.add(ok);

            ok.addActionListener(ev -> {
                String acc = accField.getText().trim();
                String amtS = amtField.getText().trim();
                if (acc.isEmpty() || amtS.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Provide account and amount"); return; }

                try {
                    double amt = Double.parseDouble(amtS);
                    if (amt <= 0) { JOptionPane.showMessageDialog(dlg, "Amount must be positive"); return; }

                    PreparedStatement pst = conn.prepareStatement("UPDATE accounts SET opening_balance = opening_balance + ? WHERE account_no=?");
                    pst.setDouble(1, amt);
                    pst.setString(2, acc);

                    int updated = pst.executeUpdate();
                    if (updated == 0) { JOptionPane.showMessageDialog(dlg, "Account not found"); return; }

                    pst = conn.prepareStatement(
                            "INSERT INTO transactions(account_no, type, amount, balance) VALUES (?, 'Deposit', ?, (SELECT opening_balance FROM accounts WHERE account_no=?))");
                    pst.setString(1, acc);
                    pst.setDouble(2, amt);
                    pst.setString(3, acc);
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(dlg, "Deposit successful");
                    dlg.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
                }
            });

            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }

        // -------------------- WITHDRAW --------------------
        private void openWithdrawDialog() {
            JDialog dlg = new JDialog(this, "Withdraw", true);
            dlg.setSize(340, 220);
            dlg.setLayout(null);

            JTextField accField = new JTextField();
            JTextField amtField = new JTextField();

            JLabel accLbl = new JLabel("Account No:"); accLbl.setBounds(20,20,100,25);
            JLabel amtLbl = new JLabel("Amount:"); amtLbl.setBounds(20,60,100,25);
            accField.setBounds(130,20,170,25);
            amtField.setBounds(130,60,170,25);

            dlg.add(accLbl); dlg.add(accField);
            dlg.add(amtLbl); dlg.add(amtField);

            JButton ok = new JButton("Withdraw");
            ok.setBounds(100, 110, 120, 30);
            dlg.add(ok);

            ok.addActionListener(ev -> {
                String acc = accField.getText().trim();
                String amtS = amtField.getText().trim();
                if (acc.isEmpty() || amtS.isEmpty()) { JOptionPane.showMessageDialog(dlg, 
                		"Provide account and amount"); return; }

                try {
                    double amt = Double.parseDouble(amtS);
                    if (amt <= 0) { JOptionPane.showMessageDialog(dlg, "Amount must be positive"); return; }

                    PreparedStatement pst = conn.prepareStatement("SELECT opening_balance FROM "
                    		+ "accounts WHERE account_no=?");
                    pst.setString(1, acc);
                    ResultSet rs = pst.executeQuery();

                    if (!rs.next()) { JOptionPane.showMessageDialog(dlg, "Account not found"); return; }

                    double bal = rs.getDouble("opening_balance");
                    if (amt > bal) { JOptionPane.showMessageDialog(dlg, "Insufficient balance"); return; }

                    pst = conn.prepareStatement("UPDATE accounts SET "
                    		+ "opening_balance = opening_balance - ? WHERE account_no=?");
                    pst.setDouble(1, amt);
                    pst.setString(2, acc);
                    pst.executeUpdate();

                    pst = conn.prepareStatement(
                            "INSERT INTO transactions(account_no, type, amount, balance) "
                            + "VALUES (?, 'Withdraw', ?, (SELECT opening_balance FROM accounts WHERE account_no=?))");
                    pst.setString(1, acc);
                    pst.setDouble(2, amt);
                    pst.setString(3, acc);
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(dlg, "Withdrawal successful");
                    dlg.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
                }
            });

            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }

        // -------------------- TRANSFER --------------------
        private void openTransferDialog() {
            JDialog dlg = new JDialog(this, "Transfer", true);
            dlg.setSize(380, 260);
            dlg.setLayout(null);

            JTextField fromField = new JTextField();
            JTextField toField = new JTextField();
            JTextField amtField = new JTextField();

            JLabel fromLbl = new JLabel("From Account:");
            JLabel toLbl = new JLabel("To Account:");
            JLabel amtLbl = new JLabel("Amount:");

            fromLbl.setBounds(20,20,100,25); fromField.setBounds(140,20,200,25);
            toLbl.setBounds(20,60,100,25); toField.setBounds(140,60,200,25);
            amtLbl.setBounds(20,100,100,25); amtField.setBounds(140,100,200,25);

            dlg.add(fromLbl); dlg.add(fromField);
            dlg.add(toLbl); dlg.add(toField);
            dlg.add(amtLbl); dlg.add(amtField);

            JButton ok = new JButton("Transfer");
            ok.setBounds(120, 150, 120, 30);
            dlg.add(ok);

            ok.addActionListener(ev -> {
                String from = fromField.getText().trim();
                String to = toField.getText().trim();
                String amtS = amtField.getText().trim();

                if (from.isEmpty() || to.isEmpty() || amtS.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Fill all fields");
                    return;
                }

                try {
                    double amt = Double.parseDouble(amtS);
                    if (amt <= 0) { JOptionPane.showMessageDialog(dlg, "Amount must be positive"); return; }

                    PreparedStatement pst = conn.prepareStatement("SELECT opening_balance FROM accounts WHERE account_no=?");
                    pst.setString(1, from);
                    ResultSet rs = pst.executeQuery();

                    if (!rs.next()) { JOptionPane.showMessageDialog(dlg, "Sender not found"); return; }

                    double senderBal = rs.getDouble("opening_balance");
                    if (amt > senderBal) { JOptionPane.showMessageDialog(dlg, "Insufficient balance"); return; }

                    pst = conn.prepareStatement("SELECT account_no FROM accounts WHERE account_no=?");
                    pst.setString(1, to);
                    ResultSet rs2 = pst.executeQuery();
                    if (!rs2.next()) { JOptionPane.showMessageDialog(dlg, "Recipient not found"); return; }

                    // perform transfer
                    pst = conn.prepareStatement("UPDATE accounts SET opening_balance = opening_balance - ? WHERE account_no=?");
                    pst.setDouble(1, amt); pst.setString(2, from); pst.executeUpdate();

                    pst = conn.prepareStatement("UPDATE accounts SET opening_balance = opening_balance + ? WHERE account_no=?");
                    pst.setDouble(1, amt); pst.setString(2, to); pst.executeUpdate();

                    pst = conn.prepareStatement(
                            "INSERT INTO transactions(account_no, type, amount, balance) VALUES (?, 'Transfer Out', ?, (SELECT opening_balance FROM accounts WHERE account_no=?))");
                    pst.setString(1, from); pst.setDouble(2, amt); pst.setString(3, from);
                    pst.executeUpdate();

                    pst = conn.prepareStatement(
                            "INSERT INTO transactions(account_no, type, amount, balance) "
                            + "VALUES (?, 'Transfer In', ?, "
                            + "(SELECT opening_balance FROM accounts WHERE account_no=?))");
                    pst.setString(1, to); pst.setDouble(2, amt); pst.setString(3, to);
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(dlg, "Transfer successful");
                    dlg.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
                }
            });

            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }

        // -------------------- DELETE --------------------
        private void openDeleteDialog() {
            String acc = JOptionPane.showInputDialog(this, "Enter account no to delete:");
            if (acc == null || acc.trim().isEmpty()) return;

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete account " 
            + acc + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                PreparedStatement pst = conn.prepareStatement("DELETE FROM transactions WHERE account_no=?");
                pst.setString(1, acc);
                pst.executeUpdate();

                pst = conn.prepareStatement("DELETE FROM accounts WHERE account_no=?");
                pst.setString(1, acc);
                int deleted = pst.executeUpdate();

                if (deleted > 0) JOptionPane.showMessageDialog(this, "Account deleted");
                else JOptionPane.showMessageDialog(this, "Account not found");

                accountModel.setRowCount(0);
                transactionModel.setRowCount(0);

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        // -------------------- UPDATE --------------------
        private void openUpdateDialog() {
            String acc = JOptionPane.showInputDialog(this, "Enter account no to update name:");
            if (acc == null || acc.trim().isEmpty()) return;

            String newName = JOptionPane.showInputDialog(this, "Enter new full name:");
            if (newName == null || newName.trim().isEmpty()) return;

            try {
                PreparedStatement pst = conn.prepareStatement("UPDATE accounts SET full_name=? WHERE account_no=?");
                pst.setString(1, newName);
                pst.setString(2, acc);
                int upd = pst.executeUpdate();

                if (upd > 0) JOptionPane.showMessageDialog(this, "Account updated");
                else JOptionPane.showMessageDialog(this, "Account not found");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        // -------------------- CHECK BALANCE --------------------
        private void checkBalance() {
            String accNo = searchField.getText().trim();
            if (accNo.isEmpty()) { JOptionPane.showMessageDialog(this, "Search an account first!"); return; }

            try {
                PreparedStatement pst = conn.prepareStatement("SELECT opening_balance FROM accounts WHERE account_no=?");
                pst.setString(1, accNo);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Current Balance: " + rs.getDouble("opening_balance"));
                } else JOptionPane.showMessageDialog(this, "Account not found");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        // -------------------- REFRESH ALL ACCOUNTS --------------------
        private void refreshAllAccounts() {
            try {
                allModel.setRowCount(0);

                PreparedStatement pst = conn.prepareStatement("SELECT account_no, full_name, opening_balance, "
                		+ "ifsc, branch FROM accounts");
                ResultSet rs = pst.executeQuery();

                while (rs.next()) {
                    allModel.addRow(new Object[]{
                            rs.getString("account_no"),
                            rs.getString("full_name"),
                            rs.getDouble("opening_balance"),
                            rs.getString("ifsc"),
                            rs.getString("branch")
                    });
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error refreshing all accounts: " + e.getMessage());
            }
        }

        // -------------------- REFRESH HIGHEST DEPOSIT --------------------
        private void refreshHighestDeposit() {
            try {
                highestModel.setRowCount(0);

                PreparedStatement pst = conn.prepareStatement("SELECT account_no, full_name, opening_balance "
                		+ "FROM accounts ORDER BY opening_balance DESC LIMIT 1");
                ResultSet rs = pst.executeQuery();

                while (rs.next()) {
                    highestModel.addRow(new Object[]{
                            rs.getString("account_no"),
                            rs.getString("full_name"),
                            rs.getDouble("opening_balance")
                    });
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error refreshing highest deposit: " + e.getMessage());
            }
        }
    }





    // MAIN
    public static void main(String[] args) {
        new Bank_management2();
    }
}
