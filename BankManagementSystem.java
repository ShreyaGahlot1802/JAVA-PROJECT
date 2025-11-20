import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class BankManagementSystem extends JFrame {
    private JTextField nameField, balanceField, accNoField, amountField;
    private JTable table;
    private DefaultTableModel model;
    private HashMap<Integer, Account> accounts = new HashMap<>();
    private int nextAccount = 1001;
    private final String DATA_FILE = "bankdata.txt";

    public BankManagementSystem() {
        setTitle("Bank Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("BANK MANAGEMENT SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JPanel header = new JPanel();
        header.setBackground(new Color(52, 73, 94));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"Account No", "Name", "Balance (₹)"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Input Fields
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Initial Balance:"));
        balanceField = new JTextField();
        inputPanel.add(balanceField);

        inputPanel.add(new JLabel("Account No (for deposit/withdraw):"));
        accNoField = new JTextField();
        inputPanel.add(accNoField);

        inputPanel.add(new JLabel("Amount (₹):"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton createBtn = new JButton("Create");
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton displayBtn = new JButton("Display All");
        JButton saveBtn = new JButton("💾 Save Data");

        styleButton(createBtn, new Color(46, 204, 113));
        styleButton(depositBtn, new Color(52, 152, 219));
        styleButton(withdrawBtn, new Color(230, 126, 34));
        styleButton(displayBtn, new Color(155, 89, 182));
        styleButton(saveBtn, new Color(241, 196, 15));

        btnPanel.add(createBtn);
        btnPanel.add(depositBtn);
        btnPanel.add(withdrawBtn);
        btnPanel.add(displayBtn);
        btnPanel.add(saveBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load existing data
        loadData();

        // Button actions
        createBtn.addActionListener(e -> createAccount());
        depositBtn.addActionListener(e -> depositMoney());
        withdrawBtn.addActionListener(e -> withdrawMoney());
        displayBtn.addActionListener(e -> displayAllAccounts());
        saveBtn.addActionListener(e -> saveData());
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
    }

    // Create Account
    private void createAccount() {
        try {
            String name = nameField.getText().trim();
            double bal = Double.parseDouble(balanceField.getText().trim());

            if (name.isEmpty() || bal < 0) {
                JOptionPane.showMessageDialog(this, "Enter valid name and balance!");
                return;
            }

            Account acc = new Account(nextAccount, name, bal);
            accounts.put(nextAccount, acc);
            model.addRow(new Object[]{nextAccount, name, bal});

            JOptionPane.showMessageDialog(this, "Account Created! Account No: " + nextAccount);
            nextAccount++;

            //nameField.setText("");
            //balanceField.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    // Deposit
    private void depositMoney() {
        try {
            int accNo = Integer.parseInt(accNoField.getText().trim());
            double amt = Double.parseDouble(amountField.getText().trim());

            if (!accounts.containsKey(accNo)) {
                JOptionPane.showMessageDialog(this, "Account not found!");
                return;
            }

            Account acc = accounts.get(accNo);
            acc.balance += amt;
            updateTable(accNo);
            JOptionPane.showMessageDialog(this, "₹" + amt + " deposited!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    // Withdraw
    private void withdrawMoney() {
        try {
            int accNo = Integer.parseInt(accNoField.getText().trim());
            double amt = Double.parseDouble(amountField.getText().trim());

            if (!accounts.containsKey(accNo)) {
                JOptionPane.showMessageDialog(this, "Account not found!");
                return;
            }

            Account acc = accounts.get(accNo);
            if (acc.balance < amt) {
                JOptionPane.showMessageDialog(this, "Insufficient balance!");
                return;
            }

            acc.balance -= amt;
            updateTable(accNo);
            JOptionPane.showMessageDialog(this, "₹" + amt + " withdrawn!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    // Display All
    private void displayAllAccounts() {
        model.setRowCount(0);
        for (Account acc : accounts.values()) {
            model.addRow(new Object[]{acc.accNo, acc.name, acc.balance});
        }
    }

    // Update Table
    private void updateTable(int accNo) {
        for (int i = 0; i < model.getRowCount(); i++) {
            int tableAccNo = Integer.parseInt(model.getValueAt(i, 0).toString());
            if (tableAccNo == accNo) {
                model.setValueAt(accounts.get(accNo).balance, i, 2);
                break;
            }
        }
    }

    // Save Data to File
    private void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Account acc : accounts.values()) {
                pw.println(acc.accNo + "," + acc.name + "," + acc.balance);
            }
            JOptionPane.showMessageDialog(this, "Data saved successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving data!");
        }
    }

    // Load Data from File
    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                int accNo = Integer.parseInt(p[0]);
                String name = p[1];
                double bal = Double.parseDouble(p[2]);
                accounts.put(accNo, new Account(accNo, name, bal));
                model.addRow(new Object[]{accNo, name, bal});
                nextAccount = Math.max(nextAccount, accNo + 1);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data!");
        }
    }

    // Account Class
    static class Account {
        int accNo;
        String name;
        double balance;
        Account(int accNo, String name, double balance) {
            this.accNo = accNo;
            this.name = name;
            this.balance = balance;
        }
    }

    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankManagementSystem().setVisible(true));
    }
}
