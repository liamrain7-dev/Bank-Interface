
import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;

/**
 * BankAccountWindow.java
 * Combined frontend (Swing GUI) and backend (BankAccount + file I/O)
 * - Uses accounts.txt (CSV: name,accountNumber,balance,address,phone)
 * - Supports: Deposit, Withdraw, Check Balance, Add/Update account, Show All, Clear
 *
 * Compile: javac BankAccountWindow.java
 * Run:     java BankAccountWindow
 */
class BankAccount {
    private String ownerName;
    private int accountNumber;
    private double balance;
    private String address;
    private String phoneNumber;

    public BankAccount() {
        this("", 0, 0.0, "", "");
    }

    public BankAccount(String initName, int initAccNum, double initBal, String add, String phone) {
        ownerName = initName;
        accountNumber = initAccNum;
        balance = initBal;
        address = add;
        phoneNumber = phone;
    }

    public String getOwnerName() { return ownerName; }
    public int getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress() { return address; }

    public void setOwnerName(String newName) { ownerName = newName; }
    public void setAccountNumber(int newNum) { accountNumber = newNum; }
    public void setBalance(double newBalance) { balance = newBalance; }

    public String toString() {
        return "Acc Owner's Name : " + ownerName + "\\n" +
               "Account Number   : " + accountNumber + "\\n" +
               String.format("Account Balance  : %.2f\\n", balance) +
               "Owner's Address  : " + address + "\\n" +
               "Owner's Phone #  : " + phoneNumber;
    }

    public String toCSV() {
        // simple CSV, do not include commas in fields for simplicity
        return ownerName + "," + accountNumber + "," + balance + "," + address + "," + phoneNumber;
    }

    public static BankAccount fromCSV(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 5) return null;
        try {
            String name = parts[0];
            int accNum = Integer.parseInt(parts[1]);
            double bal = Double.parseDouble(parts[2]);
            String addr = parts[3];
            String phone = parts[4];
            return new BankAccount(name, accNum, bal, addr, phone);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

public class BankAccountWindow extends JFrame implements ItemListener, ActionListener {
    private JButton submitButton;
    private JButton clearButton;
    private JButton showAllButton;

    private JTextField ownerNameField, accountNumberField, accBalanceField;
    private JRadioButton aDeposit, aWithdraw, aCheckBalance;

    private JLabel aName, anAccountNumber, aBalance, anAccountInfo;
    private JTextArea displayTable;
    private String operationSign = "";

    private ArrayList<BankAccount> accountList = new ArrayList<>();
    private final String FILE_NAME = "accounts.txt";

    public BankAccountWindow() {
        super("Bank Account Manager (Combined Frontend & Backend)");
        setLayout(null);

        // Buttons
        submitButton = new JButton("Submit");
        submitButton.setBounds(300, 12, 100, 30);
        submitButton.addActionListener(this);
        add(submitButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(300, 52, 100, 30);
        clearButton.addActionListener(this);
        add(clearButton);

        showAllButton = new JButton("Show All Accounts");
        showAllButton.setBounds(420, 12, 150, 70);
        showAllButton.addActionListener(this);
        add(showAllButton);

        // Labels
        aName  = new JLabel("Acc Owner's Name");
        aName.setBounds(10,12,150,30);
        add(aName);

        anAccountNumber  = new JLabel("Account Number");
        anAccountNumber.setBounds(10,42,150,30);
        add(anAccountNumber);

        aBalance  = new JLabel("Account Balance");
        aBalance.setBounds(10,72,150,30);
        add(aBalance);

        // Text fields
        ownerNameField = new JTextField();
        ownerNameField.setBounds(150,12,120,30);
        add(ownerNameField);

        accountNumberField = new JTextField();
        accountNumberField.setBounds(150,42,120,30);
        add(accountNumberField);

        accBalanceField = new JTextField();
        accBalanceField.setBounds(150,72,120,30);
        add(accBalanceField);

        // Radio buttons
        ButtonGroup basicOperations = new ButtonGroup();
        aDeposit = new JRadioButton("Deposit");
        aDeposit.setBounds(12,112,160,20);
        aDeposit.addItemListener(this);
        basicOperations.add(aDeposit);
        add(aDeposit);

        aWithdraw = new JRadioButton("Withdraw");
        aWithdraw.setBounds(12,132,160,20);
        aWithdraw.addItemListener(this);
        basicOperations.add(aWithdraw);
        add(aWithdraw);

        aCheckBalance = new JRadioButton("Check Balance");
        aCheckBalance.setBounds(12,152,160,20);
        aCheckBalance.addItemListener(this);
        basicOperations.add(aCheckBalance);
        add(aCheckBalance);

        // Account Info label
        anAccountInfo  = new JLabel("Account Information");
        anAccountInfo.setBounds(10,222,200,30);
        add(anAccountInfo);

        // Display area with scroll
        displayTable = new JTextArea("Account information will appear here...");
        displayTable.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayTable);
        scrollPane.setBounds(12,262,560,260);
        add(scrollPane);

        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Load accounts from file at startup
        loadAccountsFromFile();
    }

    private BankAccount findAccount(int accountNumber) {
        for (BankAccount acc : accountList) {
            if (acc.getAccountNumber() == accountNumber) return acc;
        }
        return null;
    }

    private void saveAccountsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (BankAccount acc : accountList) {
                writer.write(acc.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving accounts to file: " + e.getMessage());
        }
    }

    private void loadAccountsFromFile() {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                BankAccount acc = BankAccount.fromCSV(line);
                if (acc != null) accountList.add(acc);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading accounts from file: " + e.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object obj = e.getSource();

        if (obj == submitButton) {
            String accOwnerName;
            int accNumber;
            double accBalance;

            try {
                accOwnerName = ownerNameField.getText().trim();
                accNumber = Integer.parseInt(accountNumberField.getText().trim());
                accBalance = Double.parseDouble(accBalanceField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for Account Number and Balance.");
                return;
            }

            BankAccount existing = findAccount(accNumber);

            if (existing != null) {
                // Update owner name (address & phone are fixed in this app)
                existing.setOwnerName(accOwnerName);

                if (operationSign.equals("deposit")) {
                    existing.setBalance(existing.getBalance() + accBalance);
                } else if (operationSign.equals("withdraw")) {
                    existing.setBalance(existing.getBalance() - accBalance);
                } else if (operationSign.equals("checkbalance")) {
                    // do nothing to balance
                } else {
                    // If no radio selected, treat as overwrite/create with provided balance
                    existing.setBalance(accBalance);
                }

                displayTable.setText("Account Updated:\\n" + existing.toString());
            } else {
                // Create new account with fixed address/phone placeholders
                BankAccount newAcc = new BankAccount(accOwnerName, accNumber, accBalance,
                                                     "Fixed Address", "Fixed Phone");
                accountList.add(newAcc);
                displayTable.setText("New Account Created:\\n" + newAcc.toString());
            }

            // Save changes
            saveAccountsToFile();

        } else if (obj == clearButton) {
            ownerNameField.setText("");
            accountNumberField.setText("");
            accBalanceField.setText("");
            displayTable.setText("");
        } else if (obj == showAllButton) {
            if (accountList.isEmpty()) {
                displayTable.setText("No accounts available.");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("All Accounts:\\n\\n");
                for (BankAccount acc : accountList) {
                    sb.append(acc.toString()).append("\\n-----------------------\\n");
                }
                displayTable.setText(sb.toString());
            }
        }
    }

    public void itemStateChanged(ItemEvent e) {
        Object src = e.getSource();
        if (src == aDeposit) operationSign = "deposit";
        else if (src == aWithdraw) operationSign = "withdraw";
        else if (src == aCheckBalance) operationSign = "checkbalance";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankAccountWindow w = new BankAccountWindow();
            w.setVisible(true);
        });
    }
}
