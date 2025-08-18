import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.DecimalFormat; // For formatting currency
import java.text.SimpleDateFormat;

// Transaction class to store details of each transaction
class Transaction {
    private String type; // e.g., "Deposit", "Withdrawal", "Transfer Out", "Transfer In"
    private double amount;
    private Date timestamp;
    private String description; // e.g., "Transfer to Account 12345"

    public Transaction(String type, double amount, String description) {
        this.type = type;
        this.amount = amount;
        this.timestamp = new Date(); // Current date and time
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return String.format("[%s] %s: $ %s - %s", sdf.format(timestamp), type, df.format(amount), description);
    }
}

// Account class to represent a bank account
class Account {
    private String accountType; // e.g., "Checking", "Savings"
    private double balance;
    public static final double MIN_CHECKING_BALANCE = 100.0; // Example minimum balance for checking
    private List<Transaction> transactionHistory; // List to store transaction history

    public Account(String accountType, double initialBalance) {
        this.accountType = accountType;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        // Record initial balance as a deposit for history purposes
        addTransaction("Initial Deposit", initialBalance, "Account creation");
    }

    public String getAccountType() {
        return accountType;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    // Adds a transaction to the history
    public void addTransaction(String type, double amount, String description) {
        transactionHistory.add(new Transaction(type, amount, description));
    }

    // Deposits money into the account
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            addTransaction("Deposit", amount, "Cash deposit");
            // System.out.println("Deposited: $" + amount + " into " + accountType + " account. New balance: $" + balance); // Console output removed for GUI
        } else {
            // System.out.println("Deposit amount must be positive."); // Console output removed for GUI
        }
    }

    // Withdraws money from the account
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            // System.out.println("Withdrawal amount must be positive."); // Console output removed for GUI
            return false;
        }
        if (balance < amount) {
            // System.out.println("Insufficient funds in " + accountType + " account."); // Console output removed for GUI
            return false;
        }
        // Check for minimum balance if it's a checking account
        if (accountType.equals("Checking") && (balance - amount < MIN_CHECKING_BALANCE)) {
            // System.out.println("Withdrawal would take Checking account below minimum balance of $" + MIN_CHECKING_BALANCE); // Console output removed for GUI
            return false;
        }
        balance -= amount;
        addTransaction("Withdrawal", amount, "Cash withdrawal");
        // System.out.println("Withdrew: $" + amount + " from " + accountType + " account. New balance: $" + balance); // Console output removed for GUI
        return true;
    }
}

// Customer class to represent a bank customer (now identified by account number)
class Customer {
    private String accountNumber; // Renamed from customerId
    private String pin;
    private Map<String, Account> accounts; // Map to hold different account types (e.g., "Checking", "Savings")

    public Customer(String accountNumber, String pin, double initialCheckingBalance, double initialSavingsBalance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.accounts = new HashMap<>();
        this.accounts.put("Checking", new Account("Checking", initialCheckingBalance));
        this.accounts.put("Savings", new Account("Savings", initialSavingsBalance));
    }

    public String getAccountNumber() { // Renamed getter
        return accountNumber;
    }

    public boolean validatePin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }

    public Account getAccount(String type) {
        return accounts.get(type);
    }

    public void setPin(String newPin) {
        this.pin = newPin;
    }
}

// Custom Message Dialog for Fabulous feedback
class FabulousMessageDialog extends JDialog {
    public FabulousMessageDialog(JFrame parent, String title, String message, MessageType type) {
        super(parent, title, true); // Modal dialog
        setUndecorated(true); // Remove window decorations for custom look
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(20, 20, 40)); // Dark background

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(20, 20, 40));
        contentPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 223, 0), 3)); // Gold border

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel iconLabel = new JLabel();
        Icon icon = null;
        Color messageColor = Color.WHITE;

        switch (type) {
            case SUCCESS:
                icon = UIManager.getIcon("OptionPane.informationIcon"); // Default info icon, or custom green checkmark
                messageColor = new Color(150, 255, 150); // Light green
                try { // Attempt to load a custom success icon
                    ImageIcon successIcon = new ImageIcon(new ImageIcon("success_icon.png").getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH));
                    icon = successIcon;
                } catch (Exception e) { /* Fallback to default */ }
                break;
            case ERROR:
                icon = UIManager.getIcon("OptionPane.errorIcon"); // Default error icon, or custom red X
                messageColor = new Color(255, 100, 100); // Light red
                try { // Attempt to load a custom error icon
                    ImageIcon errorIcon = new ImageIcon(new ImageIcon("error_icon.png").getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH));
                    icon = errorIcon;
                } catch (Exception e) { /* Fallback to default */ }
                break;
            case INFO:
            case BALANCE:
                icon = UIManager.getIcon("OptionPane.informationIcon");
                messageColor = new Color(200, 200, 250); // Light blue
                try { // Attempt to load a custom info icon
                    ImageIcon infoIcon = new ImageIcon(new ImageIcon("info_icon.png").getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH));
                    icon = infoIcon;
                } catch (Exception e) { /* Fallback to default */ }
                break;
        }

        if (icon != null) {
            iconLabel.setIcon(icon);
            gbc.gridwidth = 1;
            gbc.insets = new Insets(20, 20, 20, 10);
            contentPanel.add(iconLabel, gbc);
            gbc.gridx = 1;
            gbc.insets = new Insets(20, 10, 20, 20);
        } else {
            gbc.gridwidth = 2; // If no icon, message takes full width
            gbc.insets = new Insets(20, 20, 20, 20);
        }


        JLabel messageLabel = new JLabel("<html><div style='text-align: center;'>" + message + "</div></html>");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 22));
        messageLabel.setForeground(messageColor);
        contentPanel.add(messageLabel, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 20, 20, 20);

        JButton okButton = new JButton("OK");
        okButton.setBackground(new Color(0, 128, 255));
        okButton.setForeground(Color.WHITE);
        okButton.setFont(new Font("Arial", Font.BOLD, 18));
        okButton.setFocusPainted(false);
        okButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 100, 200), 2),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)));
        okButton.addActionListener(e -> dispose());
        contentPanel.add(okButton, gbc);

        add(contentPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(parent); // Center relative to the main frame
    }

    public enum MessageType {
        SUCCESS, ERROR, INFO, BALANCE
    }
}

// Custom DocumentFilter to limit input length and accept only digits for PIN
class PinDocument extends DocumentFilter {
    private int maxLength;

    public PinDocument(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string == null) return;
        if ((fb.getDocument().getLength() + string.length()) <= maxLength) {
            if (string.matches("\\d+")) { // Only allow digits
                super.insertString(fb, offset, string, attr);
            }
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) return;
        if ((fb.getDocument().getLength() + text.length() - length) <= maxLength) {
            if (text.matches("\\d+")) { // Only allow digits
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }
}


// ATM class containing the core logic and GUI
public class ATM extends JFrame implements ActionListener {

    // Constants for Account Number and PIN length
    private static final int ACCOUNT_NUMBER_LENGTH = 8;
    private static final int PIN_LENGTH = 4;

    private Map<String, Customer> customers; // Stores all registered customers
    private Customer currentCustomer; // The currently logged-in customer

    // GUI Components
    private JPanel cardPanel; // Uses CardLayout to switch between different screens
    private CardLayout cardLayout;

    // Login Panel components
    private JPanel loginPanel;
    private JTextField accountNumberField;
    private JLabel loginMessageLabel;
    private JLabel atmCardImageLabel;

    // PIN Entry Panel components (NEW)
    private JPanel pinEntryPanel;
    private JPasswordField pinField;
    private JLabel pinMessageLabel;
    // Buttons for numpad are initialized in the constructor
    private JButton pinClear, pinEnter;
    private String pendingAction; // To store action after PIN verification (e.g., "Withdraw", "Deposit")
    private String pendingActionAmount; // To store amount if it's a deposit/withdrawal
    private String pendingRecipientAccount; // For transfers
    private String pendingFromAccountType; // For transfers

    // Registration Panel components
    private JPanel registrationPanel;
    private JTextField regAccountNumberField;
    private JPasswordField regPinField;
    private JPasswordField regConfirmPinField;
    private JTextField regCheckingBalanceField;
    private JTextField regSavingsBalanceField;
    private JLabel registrationMessageLabel;

    // Main Menu Panel components
    private JPanel mainMenuPanel;
    private JLabel welcomeLabel;

    // Transaction Panel components (reused for Deposit, Withdraw, Transfer)
    private JPanel transactionPanel;
    private JLabel transactionMessageLabel;
    private JTextField amountField;
    private JButton confirmButton;
    private JButton backButton;
    private JComboBox<String> accountTypeComboBox; // For selecting Checking/Savings
    private JComboBox<String> transferFromComboBox; // For transfer source
    private JComboBox<String> transferToComboBox;// For transfer destination

    // Transfer to Other Customer Panel components
    private JPanel transferOtherPanel;
    private JTextField recipientAccountNumberField;
    private JComboBox<String> transferOtherFromComboBox;
    private JTextField transferOtherAmountField;
    private JLabel transferOtherMessageLabel;
    private JButton confirmTransferOtherButton;
    private JButton backTransferOtherButton;

    // Transaction History Panel components
    private JPanel historyPanel;
    private JTextArea historyTextArea;
    private JButton historyBackButton;
    private JComboBox<String> historyAccountTypeComboBox;

    // PIN Change Panel components (NEW)
    private JPanel pinChangePanel;
    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JPasswordField confirmNewPinField;
    private JLabel pinChangeMessageLabel;
    private JButton confirmPinChangeButton;
    private JButton cancelPinChangeButton;

    // Exit Panel (NEW)
    private JPanel exitPanel;


    // Current transaction state
    private String currentTransactionType = ""; // "Deposit", "Withdraw", "Transfer", "TransferOther", "PinChange"

    public ATM() {
        setTitle("The Premier ATM Service");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set a custom font for the entire application (e.g., "Segoe UI", "Open Sans", "Inter")
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Font customFont = new Font("Arial", Font.PLAIN, 12); // Base font size
            ge.registerFont(customFont);
            UIManager.put("Label.font", new Font("Arial", Font.PLAIN, 18));
            UIManager.put("Button.font", new Font("Arial", Font.BOLD, 18));
            UIManager.put("TextField.font", new Font("Arial", Font.PLAIN, 20));
            UIManager.put("PasswordField.font", new Font("Arial", Font.PLAIN, 20));
            UIManager.put("TextArea.font", new Font("Monospaced", Font.PLAIN, 16));
            UIManager.put("ComboBox.font", new Font("Arial", Font.PLAIN, 18));
            UIManager.put("OptionPane.messageFont", new Font("Arial", Font.PLAIN, 18));
            UIManager.put("OptionPane.buttonFont", new Font("Arial", Font.BOLD, 16));
            UIManager.put("OptionPane.background", new Color(240, 240, 240));
            UIManager.put("Panel.background", new Color(240, 240, 240));
        } catch (Exception e) {
            System.err.println("Error loading custom font: " + e.getMessage());
        }

        // Initialize customers (dummy data)
        customers = new HashMap<>();
        customers.put("12345678", new Customer("12345678", "1111", 5000.0, 10000.0));
        customers.put("87654321", new Customer("87654321", "2222", 15000.0, 2000.0));
        customers.put("12121212", new Customer("12121212", "3333", 2500.0, 5000.0));


        // Setup CardLayout for switching panels
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        add(cardPanel);

        // --- Create Login Panel ---
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(20, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel atmTitle = new JLabel("Welcome to The Premier ATM");
        atmTitle.setFont(new Font("Arial", Font.BOLD, 36));
        atmTitle.setForeground(new Color(255, 223, 0));

        atmCardImageLabel = new JLabel();
        try {
            // For a "fabulous" look, ensure you have these image files:
            // atm_card_icon.png, success_icon.png, error_icon.png, info_icon.png
            ImageIcon atmCardIcon = new ImageIcon(new ImageIcon("atm_card_icon.png").getImage().getScaledInstance(150, 100, Image.SCALE_SMOOTH));
            atmCardImageLabel.setIcon(atmCardIcon);
        } catch (Exception ex) {
            System.err.println("Could not load atm_card_icon.png. Error: " + ex.getMessage());
            atmCardImageLabel.setText(" 💳 Insert Card Here ");
            atmCardImageLabel.setForeground(new Color(180, 180, 200));
            atmCardImageLabel.setFont(new Font("Arial", Font.ITALIC, 18));
            atmCardImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }

        JLabel accNoLabel = new JLabel("Please insert your 8-digit Card Number:");
        accNoLabel.setForeground(new Color(200, 200, 250));
        accNoLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        accountNumberField = new JTextField(15);
        accountNumberField.setBackground(new Color(40, 40, 70));
        accountNumberField.setForeground(new Color(255, 255, 255));
        accountNumberField.setCaretColor(Color.WHITE);
        accountNumberField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 90), 3),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        accountNumberField.setFont(new Font("Arial", Font.PLAIN, 20));

        JButton loginButton = createStyledButton("Proceed", "Login", new Color(0, 128, 255));
        JButton registerButton = createStyledButton("New Account Registration", "ShowRegister", new Color(40, 150, 200));

        loginMessageLabel = new JLabel("");
        loginMessageLabel.setForeground(new Color(255, 99, 71));
        loginMessageLabel.setFont(new Font("Arial", Font.BOLD, 16));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(atmTitle, gbc);

        gbc.gridy++; gbc.insets = new Insets(30, 20, 15, 20);
        loginPanel.add(atmCardImageLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 5, 20);
        loginPanel.add(accNoLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 25, 20);
        loginPanel.add(accountNumberField, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 10, 20);
        loginPanel.add(loginButton, gbc);
        gbc.gridy++;
        loginPanel.add(registerButton, gbc);
        gbc.gridy++; gbc.insets = new Insets(15, 20, 0, 20);
        loginPanel.add(loginMessageLabel, gbc);

        cardPanel.add(loginPanel, "Login");

        // --- Create PIN Entry Panel (NEW) ---
        pinEntryPanel = new JPanel(new GridBagLayout());
        pinEntryPanel.setBackground(new Color(20, 20, 40));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel pinTitleLabel = new JLabel("Enter Your 4-digit PIN");
        pinTitleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        pinTitleLabel.setForeground(new Color(255, 223, 0));

        pinField = createStyledPasswordField();
        pinField.setColumns(4); // Limit PIN field to 4 characters
        pinField.setHorizontalAlignment(JTextField.CENTER); // Center text
        ((AbstractDocument)pinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH)); // Custom document to limit input and allow only digits

        // KeyListener for PIN field to automatically trigger verification
        pinField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (pinField.getPassword().length == PIN_LENGTH) {
                    handlePinVerification();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) { // Allow Enter key to trigger, even if not full
                     handlePinVerification();
                }
            }
        });


        pinMessageLabel = new JLabel("");
        pinMessageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        pinMessageLabel.setForeground(new Color(255, 99, 71));

        JPanel numPadPanel = new JPanel(new GridLayout(4, 3, 10, 10)); // Grid for numpad
        numPadPanel.setBackground(new Color(20, 20, 40));
        numPadPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create numpad buttons using a loop
        for (int i = 1; i <= 9; i++) {
            JButton numButton = createNumPadButton(String.valueOf(i));
            numButton.addActionListener(e -> {
                if (pinField.getPassword().length < PIN_LENGTH) { // Only append if not max length
                    pinField.setText(new String(pinField.getPassword()) + e.getActionCommand());
                    if (pinField.getPassword().length == PIN_LENGTH) { // Auto-verify if 4 digits entered
                        handlePinVerification();
                    }
                }
            });
            numPadPanel.add(numButton);
        }
        
        pinClear = createNumPadButton("Clear");
        pinClear.setBackground(new Color(200, 0, 0)); // Red for clear
        pinClear.addActionListener(e -> pinField.setText(""));

        JButton num0 = createNumPadButton("0");
        num0.addActionListener(e -> {
            if (pinField.getPassword().length < PIN_LENGTH) { // Only append if not max length
                pinField.setText(new String(pinField.getPassword()) + e.getActionCommand());
                 if (pinField.getPassword().length == PIN_LENGTH) { // Auto-verify if 4 digits entered
                    handlePinVerification();
                }
            }
        });
        
        pinEnter = createNumPadButton("Enter");
        pinEnter.setBackground(new Color(0, 170, 0)); // Green for enter
        pinEnter.addActionListener(e -> handlePinVerification());

        numPadPanel.add(pinClear);
        numPadPanel.add(num0);
        numPadPanel.add(pinEnter);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(30, 20, 20, 20);
        pinEntryPanel.add(pinTitleLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 10, 20);
        pinEntryPanel.add(pinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 20, 20);
        pinEntryPanel.add(pinMessageLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 30, 20);
        pinEntryPanel.add(numPadPanel, gbc);

        JButton backFromPinButton = createStyledButton("Back to Card Number", "BackToLoginFromPin", new Color(0, 128, 255));
        gbc.gridy++; gbc.insets = new Insets(10, 20, 20, 20);
        pinEntryPanel.add(backFromPinButton, gbc);

        cardPanel.add(pinEntryPanel, "PinEntry");


        // --- Create Registration Panel ---
        registrationPanel = new JPanel(new GridBagLayout());
        registrationPanel.setBackground(new Color(20, 20, 40));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel regTitleLabel = new JLabel("New Account Registration");
        regTitleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        regTitleLabel.setForeground(new Color(255, 223, 0));

        JLabel regAccNoLabel = new JLabel("New 8-digit Card Number:");
        regAccNoLabel.setForeground(new Color(200, 200, 250));
        regAccNoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        regAccountNumberField = createStyledTextField();
        ((AbstractDocument)regAccountNumberField.getDocument()).setDocumentFilter(new PinDocument(ACCOUNT_NUMBER_LENGTH));


        JLabel regPinLabel = new JLabel("New 4-digit PIN:");
        regPinLabel.setForeground(new Color(200, 200, 250));
        regPinLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        regPinField = createStyledPasswordField();
        ((AbstractDocument)regPinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH)); // Limit PIN field to 4 characters

        JLabel regConfirmPinLabel = new JLabel("Confirm New PIN:");
        regConfirmPinLabel.setForeground(new Color(200, 200, 250));
        regConfirmPinLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        regConfirmPinField = createStyledPasswordField();
        ((AbstractDocument)regConfirmPinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH)); // Limit PIN field to 4 characters


        JLabel regCheckingLabel = new JLabel("Initial Checking Balance:");
        regCheckingLabel.setForeground(new Color(200, 200, 250));
        regCheckingLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        regCheckingBalanceField = createStyledTextField();

        JLabel regSavingsLabel = new JLabel("Initial Savings Balance:");
        regSavingsLabel.setForeground(new Color(200, 200, 250));
        regSavingsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        regSavingsBalanceField = createStyledTextField();

        JButton createAccountButton = createStyledButton("Create Account", "CreateAccount", new Color(0, 170, 0));
        JButton backToLoginButton = createStyledButton("Back to Main Screen", "BackToLogin", new Color(0, 128, 255));

        registrationMessageLabel = new JLabel("");
        registrationMessageLabel.setForeground(new Color(255, 99, 71));
        registrationMessageLabel.setFont(new Font("Arial", Font.BOLD, 16));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        registrationPanel.add(regTitleLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(20, 20, 5, 20);
        registrationPanel.add(regAccNoLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 10, 20);
        registrationPanel.add(regAccountNumberField, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 5, 20);
        registrationPanel.add(regPinLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 10, 20);
        registrationPanel.add(regPinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 5, 20);
        registrationPanel.add(regConfirmPinLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 10, 20);
        registrationPanel.add(regConfirmPinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 5, 20);
        registrationPanel.add(regCheckingLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 10, 20);
        registrationPanel.add(regCheckingBalanceField, gbc);

        gbc.gridy++; gbc.insets = new Insets(10, 20, 5, 20);
        registrationPanel.add(regSavingsLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 25, 20);
        registrationPanel.add(regSavingsBalanceField, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 10, 20);
        registrationPanel.add(createAccountButton, gbc);
        gbc.gridy++;
        registrationPanel.add(backToLoginButton, gbc);
        gbc.gridy++; gbc.insets = new Insets(10, 20, 0, 20);
        registrationPanel.add(registrationMessageLabel, gbc);

        cardPanel.add(registrationPanel, "Registration");


        // --- Create Main Menu Panel ---
        mainMenuPanel = new JPanel(new GridBagLayout());
        mainMenuPanel.setBackground(new Color(20, 20, 40));
        welcomeLabel = new JLabel("Welcome, Customer!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(255, 223, 0));

        JButton checkBalanceButton = createStyledButton("Check Balance 💰", "CheckBalance", new Color(0, 128, 255));
        JButton depositButton = createStyledButton("Deposit Funds ⬆️", "Deposit", new Color(0, 170, 0));
        JButton withdrawButton = createStyledButton("Withdraw Cash ⬇️", "Withdraw", new Color(255, 140, 0));
        JButton transferButton = createStyledButton("Transfer (My Accounts) 🔄", "Transfer", new Color(150, 0, 200));
        JButton transferOtherButton = createStyledButton("Transfer (Other Account) ➡️", "TransferOther", new Color(255, 200, 0));
        JButton viewHistoryButton = createStyledButton("View Transaction History 📜", "ViewHistory", new Color(100, 100, 100));
        JButton changePinButton = createStyledButton("Change PIN 🔑", "ChangePin", new Color(255, 100, 0)); // New button
        JButton exitButton = createStyledButton("Exit Session 🚪", "Exit", new Color(200, 0, 0));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;

        gbc.gridx = 0; gbc.gridy = 0;
        mainMenuPanel.add(welcomeLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(25, 20, 10, 20);
        mainMenuPanel.add(new JPanel() {{ setOpaque(false); setPreferredSize(new Dimension(1, 15)); }}, gbc);

        gbc.gridy++; gbc.insets = new Insets(8, 20, 8, 20);
        mainMenuPanel.add(checkBalanceButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(depositButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(withdrawButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(transferButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(transferOtherButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(viewHistoryButton, gbc);
        gbc.gridy++;
        mainMenuPanel.add(changePinButton, gbc); // Add new button
        gbc.gridy++; gbc.insets = new Insets(20, 20, 20, 20);
        mainMenuPanel.add(exitButton, gbc);

        cardPanel.add(mainMenuPanel, "MainMenu");

        // --- Create Transaction Panel (reused for Deposit, Withdraw, Transfer) ---
        transactionPanel = new JPanel(new GridBagLayout());
        transactionPanel.setBackground(new Color(20, 20, 40));
        transactionMessageLabel = new JLabel("Enter amount:");
        transactionMessageLabel.setFont(new Font("Arial", Font.BOLD, 22));
        transactionMessageLabel.setForeground(new Color(255, 255, 255));

        amountField = createStyledTextField();

        accountTypeComboBox = createStyledComboBox(new String[]{"Checking", "Savings"});
        transferFromComboBox = createStyledComboBox(new String[]{"Checking", "Savings"});
        transferToComboBox = createStyledComboBox(new String[]{"Savings", "Checking"}); // Default order for simplicity

        confirmButton = createStyledButton("Confirm", "ConfirmTransaction", new Color(0, 170, 0));
        backButton = createStyledButton("Back to Main Menu", "BackToMainMenu", new Color(0, 128, 255));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        transactionPanel.add(transactionMessageLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(10, 20, 20, 20);
        transactionPanel.add(amountField, gbc);
        gbc.gridy++; gbc.insets = new Insets(0, 20, 20, 20);
        transactionPanel.add(accountTypeComboBox, gbc); // Initially visible for deposit/withdraw

        // Add transfer-specific combo boxes, initially hidden
        gbc.gridy++; gbc.insets = new Insets(0, 20, 10, 20);
        transactionPanel.add(transferFromComboBox, gbc);
        gbc.gridy++; gbc.insets = new Insets(0, 20, 20, 20);
        transactionPanel.add(transferToComboBox, gbc);

        transferFromComboBox.setVisible(false);
        transferToComboBox.setVisible(false);


        gbc.gridy++; gbc.insets = new Insets(20, 20, 10, 20);
        transactionPanel.add(confirmButton, gbc);
        gbc.gridy++;
        transactionPanel.add(backButton, gbc);

        cardPanel.add(transactionPanel, "Transaction");

        // --- Create Transfer to Other Customer Panel ---
        transferOtherPanel = new JPanel(new GridBagLayout());
        transferOtherPanel.setBackground(new Color(20, 20, 40));
        transferOtherMessageLabel = new JLabel("Enter recipient Card Number and amount:");
        transferOtherMessageLabel.setFont(new Font("Arial", Font.BOLD, 22));
        transferOtherMessageLabel.setForeground(new Color(255, 255, 255));

        recipientAccountNumberField = createStyledTextField();
        ((AbstractDocument)recipientAccountNumberField.getDocument()).setDocumentFilter(new PinDocument(ACCOUNT_NUMBER_LENGTH)); // Limit length
        transferOtherFromComboBox = createStyledComboBox(new String[]{"Checking", "Savings"});
        transferOtherAmountField = createStyledTextField();

        confirmTransferOtherButton = createStyledButton("Confirm Transfer", "ConfirmTransferOther", new Color(0, 170, 0));
        backTransferOtherButton = createStyledButton("Back to Main Menu", "BackToMainMenu", new Color(0, 128, 255));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        transferOtherPanel.add(transferOtherMessageLabel, gbc);
        gbc.gridy++;
        JLabel recipientLabel = new JLabel("Recipient Card Number:");
        recipientLabel.setForeground(new Color(200, 200, 250));
        recipientLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        transferOtherPanel.add(recipientLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 15, 20);
        transferOtherPanel.add(recipientAccountNumberField, gbc);
        gbc.gridy++;
        JLabel fromAccLabel = new JLabel("Transfer From Account:");
        fromAccLabel.setForeground(new Color(200, 200, 250));
        fromAccLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        transferOtherPanel.add(fromAccLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 15, 20);
        transferOtherPanel.add(transferOtherFromComboBox, gbc);
        gbc.gridy++;
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setForeground(new Color(200, 200, 250));
        amountLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        transferOtherPanel.add(amountLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 25, 20);
        transferOtherPanel.add(transferOtherAmountField, gbc);
        gbc.gridy++; gbc.insets = new Insets(20, 20, 10, 20);
        transferOtherPanel.add(confirmTransferOtherButton, gbc);
        gbc.gridy++;
        transferOtherPanel.add(backTransferOtherButton, gbc);

        cardPanel.add(transferOtherPanel, "TransferOther");

        // --- Create Transaction History Panel ---
        historyPanel = new JPanel(new GridBagLayout());
        historyPanel.setBackground(new Color(20, 20, 40));
        JLabel historyTitleLabel = new JLabel("Transaction History");
        historyTitleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        historyTitleLabel.setForeground(new Color(255, 223, 0));

        historyAccountTypeComboBox = createStyledComboBox(new String[]{"Checking", "Savings"});
        historyAccountTypeComboBox.addActionListener(e -> displayTransactionHistory());

        historyTextArea = new JTextArea(15, 40); // Initial size, will adjust with JScrollPane
        historyTextArea.setEditable(false);
        historyTextArea.setBackground(new Color(40, 40, 70));
        historyTextArea.setForeground(new Color(255, 255, 255));
        historyTextArea.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 90), 2));
        historyTextArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); // Monospaced for better alignment

        JScrollPane scrollPane = new JScrollPane(historyTextArea);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove scroll pane border

        historyBackButton = createStyledButton("Back to Main Menu", "BackToMainMenu", new Color(0, 128, 255));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        historyPanel.add(historyTitleLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 10, 20);
        JLabel selectAccLabel = new JLabel("Select Account:");
        selectAccLabel.setForeground(new Color(200, 200, 250));
        selectAccLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        historyPanel.add(selectAccLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(5, 20, 20, 20);
        historyPanel.add(historyAccountTypeComboBox, gbc);

        gbc.gridy++; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.insets = new Insets(10, 20, 20, 20);
        historyPanel.add(scrollPane, gbc);

        gbc.gridy++; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;
        gbc.insets = new Insets(20, 20, 20, 20);
        historyPanel.add(historyBackButton, gbc);

        cardPanel.add(historyPanel, "History");

        // --- Create PIN Change Panel (NEW) ---
        pinChangePanel = new JPanel(new GridBagLayout());
        pinChangePanel.setBackground(new Color(20, 20, 40));
        JLabel pinChangeTitleLabel = new JLabel("Change Your PIN");
        pinChangeTitleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        pinChangeTitleLabel.setForeground(new Color(255, 223, 0));

        JLabel oldPinLabel = new JLabel("Current PIN:");
        oldPinLabel.setForeground(new Color(200, 200, 250));
        oldPinLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        oldPinField = createStyledPasswordField();
        ((AbstractDocument)oldPinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH));

        JLabel newPinLabel = new JLabel("New 4-digit PIN:");
        newPinLabel.setForeground(new Color(200, 200, 250));
        newPinLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        newPinField = createStyledPasswordField();
        ((AbstractDocument)newPinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH));

        JLabel confirmNewPinLabel = new JLabel("Confirm New PIN:");
        confirmNewPinLabel.setForeground(new Color(200, 200, 250));
        confirmNewPinLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        confirmNewPinField = createStyledPasswordField();
        ((AbstractDocument)confirmNewPinField.getDocument()).setDocumentFilter(new PinDocument(PIN_LENGTH));

        confirmPinChangeButton = createStyledButton("Confirm PIN Change", "ConfirmPinChange", new Color(0, 170, 0));
        cancelPinChangeButton = createStyledButton("Cancel", "BackToMainMenu", new Color(200, 0, 0));

        pinChangeMessageLabel = new JLabel("");
        pinChangeMessageLabel.setForeground(new Color(255, 99, 71));
        pinChangeMessageLabel.setFont(new Font("Arial", Font.BOLD, 16));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        pinChangePanel.add(pinChangeTitleLabel, gbc);

        gbc.gridy++; gbc.insets = new Insets(25, 20, 5, 20);
        pinChangePanel.add(oldPinLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 15, 20);
        pinChangePanel.add(oldPinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 5, 20);
        pinChangePanel.add(newPinLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 15, 20);
        pinChangePanel.add(newPinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 20, 5, 20);
        pinChangePanel.add(confirmNewPinLabel, gbc);
        gbc.gridy++; gbc.insets = new Insets(5, 20, 25, 20);
        pinChangePanel.add(confirmNewPinField, gbc);

        gbc.gridy++; gbc.insets = new Insets(20, 20, 10, 20);
        pinChangePanel.add(confirmPinChangeButton, gbc);
        gbc.gridy++;
        pinChangePanel.add(cancelPinChangeButton, gbc);
        gbc.gridy++; gbc.insets = new Insets(15, 20, 0, 20);
        pinChangePanel.add(pinChangeMessageLabel, gbc);

        cardPanel.add(pinChangePanel, "PinChange");

        // --- Create Exit Panel ---
        exitPanel = new JPanel(new GridBagLayout());
        exitPanel.setBackground(new Color(20, 20, 40));
        JLabel exitMessage = new JLabel("<html><div style='text-align: center;'>Thank you for using The Premier ATM!<br>Please remember to take your card.</div></html>");
        exitMessage.setFont(new Font("Arial", Font.BOLD, 30));
        exitMessage.setForeground(new Color(255, 223, 0));
        exitMessage.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel exitIcon = new JLabel();
        try {
            ImageIcon thankyouIcon = new ImageIcon(new ImageIcon("thankyou_icon.png").getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH));
            exitIcon.setIcon(thankyouIcon);
        } catch (Exception ex) {
            System.err.println("Could not load thankyou_icon.png. Error: " + ex.getMessage());
            exitIcon.setText("👋");
            exitIcon.setFont(new Font("Arial", Font.PLAIN, 100));
            exitIcon.setForeground(new Color(180, 180, 200));
        }

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(50, 20, 20, 20);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
        exitPanel.add(exitIcon, gbc);

        gbc.gridy++; gbc.insets = new Insets(20, 20, 50, 20);
        exitPanel.add(exitMessage, gbc);

        cardPanel.add(exitPanel, "Exit");

        // Show the login panel initially
        cardLayout.show(cardPanel, "Login");
        setVisible(true);
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text, String actionCommand, Color bgColor) {
        JButton button = new JButton(text);
        button.setActionCommand(actionCommand);
        button.addActionListener(this);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 2),
                BorderFactory.createEmptyBorder(12, 25, 12, 25)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Helper method to create styled text fields
    private JTextField createStyledTextField() {
        JTextField textField = new JTextField(15);
        textField.setBackground(new Color(40, 40, 70));
        textField.setForeground(new Color(255, 255, 255));
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 90), 3),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        textField.setFont(new Font("Arial", Font.PLAIN, 20));
        return textField;
    }

    // Helper method to create styled password fields
    private JPasswordField createStyledPasswordField() {
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setBackground(new Color(40, 40, 70));
        passwordField.setForeground(new Color(255, 255, 255));
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 90), 3),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 20));
        return passwordField;
    }

    // Helper method to create styled comboboxes
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(new Color(40, 40, 70));
        comboBox.setForeground(new Color(255, 255, 255));
        comboBox.setFont(new Font("Arial", Font.PLAIN, 18));
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 90), 3),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return comboBox;
    }

    // Helper method to create numpad buttons
    private JButton createNumPadButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 28));
        button.setBackground(new Color(60, 60, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 110), 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }


    // --- Core Logic ---
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "Login":
                handleLogin();
                break;
            case "ShowRegister":
                regAccountNumberField.setText("");
                regPinField.setText("");
                regConfirmPinField.setText("");
                regCheckingBalanceField.setText("");
                regSavingsBalanceField.setText("");
                registrationMessageLabel.setText("");
                cardLayout.show(cardPanel, "Registration");
                break;
            case "CreateAccount":
                handleCreateAccount();
                break;
            case "BackToLogin":
            case "BackToLoginFromPin": // Combined action
                currentCustomer = null; // Log out
                accountNumberField.setText("");
                pinField.setText("");
                loginMessageLabel.setText("");
                pinMessageLabel.setText("");
                cardLayout.show(cardPanel, "Login");
                break;
            case "CheckBalance":
                displayBalance();
                break;
            case "Deposit":
                setupTransactionScreen("Deposit");
                break;
            case "Withdraw":
                setupTransactionScreen("Withdraw");
                break;
            case "Transfer":
                setupTransactionScreen("Transfer");
                break;
            case "TransferOther":
                setupTransferOtherScreen();
                break;
            case "ViewHistory":
                displayTransactionHistoryScreen();
                break;
            case "ChangePin": // New case for PIN change
                setupPinChangeScreen();
                break;
            case "ConfirmTransaction":
                handleTransaction();
                break;
            case "ConfirmTransferOther":
                handleTransferOther();
                break;
            case "ConfirmPinChange": // New case for PIN change confirmation
                handleChangePin();
                break;
            case "BackToMainMenu":
                cardLayout.show(cardPanel, "MainMenu");
                amountField.setText("");
                transactionMessageLabel.setText("");
                recipientAccountNumberField.setText("");
                transferOtherAmountField.setText("");
                transferOtherMessageLabel.setText("");
                break;
            case "Exit":
                cardLayout.show(cardPanel, "Exit");
                // In a real ATM, you'd eject the card and perform a logout sequence.
                // For this simulation, we'll exit the application after a delay.
                Timer timer = new Timer(3000, new ActionListener() { // 3 second delay
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        System.exit(0);
                    }
                });
                timer.setRepeats(false); // Only run once
                timer.start();
                break;
        }
    }

    private void handleLogin() {
        String accNum = accountNumberField.getText();
        if (accNum.length() != ACCOUNT_NUMBER_LENGTH) {
            loginMessageLabel.setText("Card number must be " + ACCOUNT_NUMBER_LENGTH + " digits.");
            return;
        }
        currentCustomer = customers.get(accNum);
        if (currentCustomer != null) {
            pinField.setText(""); // Clear previous PIN
            pinMessageLabel.setText("Enter PIN for " + accNum);
            pendingAction = "Login"; // Indicate PIN is for login
            cardLayout.show(cardPanel, "PinEntry");
        } else {
            loginMessageLabel.setText("Card Number not found. Please register or try again.");
        }
    }

    private void handlePinVerification() {
        String enteredPin = new String(pinField.getPassword());
        if (enteredPin.length() != PIN_LENGTH) {
            pinMessageLabel.setText("PIN must be " + PIN_LENGTH + " digits.");
            return;
        }

        if (currentCustomer != null && currentCustomer.validatePin(enteredPin)) {
            pinMessageLabel.setText(""); // Clear message
            if (pendingAction.equals("Login")) {
                welcomeLabel.setText("Welcome, " + currentCustomer.getAccountNumber() + "!");
                cardLayout.show(cardPanel, "MainMenu");
            } else {
                // This branch would handle PIN verification for transactions,
                // but for simplicity in this example, we directly handle transaction logic.
                // In a real ATM, you'd typically re-authenticate PIN for high-value transactions.
            }
        } else {
            pinMessageLabel.setText("Invalid PIN. Please try again.");
            pinField.setText(""); // Clear PIN field on incorrect entry
        }
    }


    private void handleCreateAccount() {
        String accNum = regAccountNumberField.getText();
        String pin = new String(regPinField.getPassword());
        String confirmPin = new String(regConfirmPinField.getPassword());
        double checkingBalance, savingsBalance;

        if (accNum.length() != ACCOUNT_NUMBER_LENGTH || !accNum.matches("\\d+")) {
            registrationMessageLabel.setText("Card number must be " + ACCOUNT_NUMBER_LENGTH + " digits.");
            return;
        }
        if (customers.containsKey(accNum)) {
            registrationMessageLabel.setText("Card Number already exists.");
            return;
        }
        if (pin.length() != PIN_LENGTH || !pin.matches("\\d+")) {
            registrationMessageLabel.setText("PIN must be " + PIN_LENGTH + " digits.");
            return;
        }
        if (!pin.equals(confirmPin)) {
            registrationMessageLabel.setText("PINs do not match.");
            return;
        }

        try {
            checkingBalance = Double.parseDouble(regCheckingBalanceField.getText());
            savingsBalance = Double.parseDouble(regSavingsBalanceField.getText());
            if (checkingBalance < 0 || savingsBalance < 0) {
                registrationMessageLabel.setText("Initial balances cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            registrationMessageLabel.setText("Invalid balance amount. Please enter numbers only.");
            return;
        }

        customers.put(accNum, new Customer(accNum, pin, checkingBalance, savingsBalance));
        new FabulousMessageDialog(this, "Registration Success",
                "<html>Account " + accNum + " created successfully!<br>You can now log in.</html>",
                FabulousMessageDialog.MessageType.SUCCESS).setVisible(true);

        cardLayout.show(cardPanel, "Login");
        accountNumberField.setText(accNum); // Pre-fill for easy login
        regAccountNumberField.setText("");
        regPinField.setText("");
        regConfirmPinField.setText("");
        regCheckingBalanceField.setText("");
        regSavingsBalanceField.setText("");
        registrationMessageLabel.setText("");
    }

    private void displayBalance() {
        if (currentCustomer == null) return; // Should not happen if flow is correct

        DecimalFormat df = new DecimalFormat("₹ #,##0.00");
        String message = "<html>";
        message += "<b>Current Balances:</b><br>";
        message += "Checking Account: " + df.format(currentCustomer.getAccount("Checking").getBalance()) + "<br>";
        message += "Savings Account: " + df.format(currentCustomer.getAccount("Savings").getBalance()) + "</html>";

        new FabulousMessageDialog(this, "Account Balance", message, FabulousMessageDialog.MessageType.BALANCE).setVisible(true);
    }

    private void setupTransactionScreen(String type) {
        currentTransactionType = type;
        transactionMessageLabel.setText("Enter amount for " + type + ":");
        amountField.setText("");

        // Hide/Show appropriate fields for different transaction types
        accountTypeComboBox.setVisible(true); // For Deposit/Withdraw
        transferFromComboBox.setVisible(false);
        transferToComboBox.setVisible(false);

        if (type.equals("Transfer")) {
            transactionMessageLabel.setText("Transfer funds between your accounts:");
            accountTypeComboBox.setVisible(false); // Hide single account selection
            transferFromComboBox.setVisible(true);
            transferToComboBox.setVisible(true);
        } else if (type.equals("Deposit")) {
            accountTypeComboBox.setSelectedItem("Checking"); // Default for deposit
        } else if (type.equals("Withdraw")) {
            accountTypeComboBox.setSelectedItem("Checking"); // Default for withdrawal
        }

        cardLayout.show(cardPanel, "Transaction");
    }

    private void handleTransaction() {
        if (currentCustomer == null) return;

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) {
                new FabulousMessageDialog(this, "Input Error", "Amount must be positive.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
                return;
            }
        } catch (NumberFormatException ex) {
            new FabulousMessageDialog(this, "Input Error", "Invalid amount. Please enter a number.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            return;
        }

        boolean transactionSuccess = false;
        String successMessage = "";
        String errorMessage = "";
        DecimalFormat df = new DecimalFormat("₹ #,##0.00");

        switch (currentTransactionType) {
            case "Deposit":
                String depositAccountType = (String) accountTypeComboBox.getSelectedItem();
                Account depositAccount = currentCustomer.getAccount(depositAccountType);
                depositAccount.deposit(amount);
                transactionSuccess = true;
                successMessage = "<html>Deposit of " + df.format(amount) + " to " + depositAccountType + " account successful!<br>New balance: " + df.format(depositAccount.getBalance()) + "</html>";
                break;
            case "Withdraw":
                String withdrawAccountType = (String) accountTypeComboBox.getSelectedItem();
                Account withdrawAccount = currentCustomer.getAccount(withdrawAccountType);
                if (withdrawAccount.withdraw(amount)) {
                    transactionSuccess = true;
                    successMessage = "<html>Withdrawal of " + df.format(amount) + " from " + withdrawAccountType + " account successful!<br>Please collect your cash and card.<br>New balance: " + df.format(withdrawAccount.getBalance()) + "</html>";
                } else {
                    errorMessage = "<html>Withdrawal failed.<br>Possible reasons: Insufficient funds or<br>minimum balance not met for Checking account.</html>";
                }
                break;
            case "Transfer":
                String fromAccountType = (String) transferFromComboBox.getSelectedItem();
                String toAccountType = (String) transferToComboBox.getSelectedItem();

                if (fromAccountType.equals(toAccountType)) {
                    new FabulousMessageDialog(this, "Transfer Error", "Cannot transfer to the same account type.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
                    return;
                }

                Account fromAccount = currentCustomer.getAccount(fromAccountType);
                Account toAccount = currentCustomer.getAccount(toAccountType);

                if (fromAccount.withdraw(amount)) {
                    toAccount.deposit(amount);
                    fromAccount.addTransaction("Transfer Out", amount, "Transfer to " + toAccountType + " account");
                    toAccount.addTransaction("Transfer In", amount, "Transfer from " + fromAccountType + " account");
                    transactionSuccess = true;
                    successMessage = "<html>Transfer of " + df.format(amount) + " from " + fromAccountType + " to " + toAccountType + " successful!<br>"
                            + fromAccountType + " balance: " + df.format(fromAccount.getBalance()) + "<br>"
                            + toAccountType + " balance: " + df.format(toAccount.getBalance()) + "</html>";
                } else {
                    errorMessage = "<html>Transfer failed.<br>Possible reasons: Insufficient funds in " + fromAccountType + " or<br>minimum balance not met.</html>";
                }
                break;
        }

        if (transactionSuccess) {
            new FabulousMessageDialog(this, "Transaction Successful", successMessage, FabulousMessageDialog.MessageType.SUCCESS).setVisible(true);
        } else {
            new FabulousMessageDialog(this, "Transaction Failed", errorMessage, FabulousMessageDialog.MessageType.ERROR).setVisible(true);
        }

        cardLayout.show(cardPanel, "MainMenu"); // Go back to main menu after transaction
        amountField.setText("");
    }

    private void setupTransferOtherScreen() {
        transferOtherMessageLabel.setText("Enter recipient Card Number and amount:");
        recipientAccountNumberField.setText("");
        transferOtherAmountField.setText("");
        transferOtherFromComboBox.setSelectedItem("Checking"); // Default source account
        cardLayout.show(cardPanel, "TransferOther");
    }

    private void handleTransferOther() {
        if (currentCustomer == null) return;

        String recipientAccNum = recipientAccountNumberField.getText();
        String fromAccountType = (String) transferOtherFromComboBox.getSelectedItem();
        double amount;

        if (recipientAccNum.length() != ACCOUNT_NUMBER_LENGTH || !recipientAccNum.matches("\\d+")) {
            new FabulousMessageDialog(this, "Input Error", "Recipient Card Number must be " + ACCOUNT_NUMBER_LENGTH + " digits.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            return;
        }

        if (recipientAccNum.equals(currentCustomer.getAccountNumber())) {
            new FabulousMessageDialog(this, "Transfer Error", "Cannot transfer to your own account using 'Transfer Other'. Use 'Transfer (My Accounts)'.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            return;
        }

        Customer recipientCustomer = customers.get(recipientAccNum);
        if (recipientCustomer == null) {
            new FabulousMessageDialog(this, "Transfer Error", "Recipient Card Number not found.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            return;
        }

        try {
            amount = Double.parseDouble(transferOtherAmountField.getText());
            if (amount <= 0) {
                new FabulousMessageDialog(this, "Input Error", "Amount must be positive.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
                return;
            }
        } catch (NumberFormatException ex) {
            new FabulousMessageDialog(this, "Input Error", "Invalid amount. Please enter a number.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            return;
        }

        Account fromAccount = currentCustomer.getAccount(fromAccountType);
        Account recipientCheckingAccount = recipientCustomer.getAccount("Checking"); // Assume transfers to other customers go to their checking

        DecimalFormat df = new DecimalFormat("₹ #,##0.00");

        if (fromAccount.withdraw(amount)) {
            recipientCheckingAccount.deposit(amount); // Deposit to recipient's checking
            fromAccount.addTransaction("Transfer Out", amount, "Transfer to " + recipientAccNum + " (" + recipientCustomer.getAccount("Checking").getAccountType() + ")");
            recipientCheckingAccount.addTransaction("Transfer In", amount, "Transfer from " + currentCustomer.getAccountNumber());

            new FabulousMessageDialog(this, "Transfer Successful",
                    "<html>Transfer of " + df.format(amount) + " from your " + fromAccountType + " account to " + recipientAccNum + " successful!<br>"
                    + "Your new " + fromAccountType + " balance: " + df.format(fromAccount.getBalance()) + "</html>",
                    FabulousMessageDialog.MessageType.SUCCESS).setVisible(true);
        } else {
            new FabulousMessageDialog(this, "Transfer Failed",
                    "<html>Transfer failed.<br>Possible reasons: Insufficient funds in your " + fromAccountType + " account or<br>minimum balance not met.</html>",
                    FabulousMessageDialog.MessageType.ERROR).setVisible(true);
        }
        cardLayout.show(cardPanel, "MainMenu"); // Go back to main menu after transaction
    }

    private void displayTransactionHistoryScreen() {
        historyAccountTypeComboBox.setSelectedItem("Checking"); // Default to checking
        displayTransactionHistory(); // Populate the text area
        cardLayout.show(cardPanel, "History");
    }

    private void displayTransactionHistory() {
        if (currentCustomer == null) {
            historyTextArea.setText("No customer logged in.");
            return;
        }

        String selectedAccountType = (String) historyAccountTypeComboBox.getSelectedItem();
        Account selectedAccount = currentCustomer.getAccount(selectedAccountType);

        if (selectedAccount == null) {
            historyTextArea.setText("Account not found for history.");
            return;
        }

        List<Transaction> history = selectedAccount.getTransactionHistory();
        if (history.isEmpty()) {
            historyTextArea.setText("No transactions found for " + selectedAccountType + " account.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("--- Transaction History for %s Account (%s) ---\n\n",
                selectedAccountType, currentCustomer.getAccountNumber()));

        DecimalFormat df = new DecimalFormat("#,##0.00");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (int i = history.size() - 1; i >= 0; i--) { // Display most recent first
            Transaction t = history.get(i);
            String sign = "";
            Color textColor = Color.WHITE; // Default color

            // Determine sign and color based on transaction type
            if (t.getType().contains("Deposit") || t.getType().contains("In")) {
                sign = "+";
                textColor = new Color(150, 255, 150); // Green for deposits
            } else if (t.getType().contains("Withdrawal") || t.getType().contains("Out")) {
                sign = "-";
                textColor = new Color(255, 100, 100); // Red for withdrawals
            }

            String transactionEntry = String.format("[%s] %-15s %s%-12s - %s\n",
                    sdf.format(t.getTimestamp()),
                    t.getType(),
                    sign,
                    df.format(t.getAmount()),
                    t.getDescription());
            sb.append(transactionEntry);

            // You can't set individual line colors directly in JTextArea,
            // but the FabulousMessageDialog now handles color by type.
            // For JTextArea, we keep it simple for now or use a JTextPane for rich text.
        }
        historyTextArea.setText(sb.toString());
        historyTextArea.setCaretPosition(0); // Scroll to top
    }

    private void setupPinChangeScreen() {
        oldPinField.setText("");
        newPinField.setText("");
        confirmNewPinField.setText("");
        pinChangeMessageLabel.setText("");
        cardLayout.show(cardPanel, "PinChange");
    }

    private void handleChangePin() {
        if (currentCustomer == null) return;

        String oldPin = new String(oldPinField.getPassword());
        String newPin = new String(newPinField.getPassword());
        String confirmNewPin = new String(confirmNewPinField.getPassword());

        if (!currentCustomer.validatePin(oldPin)) {
            pinChangeMessageLabel.setText("Incorrect Current PIN.");
            new FabulousMessageDialog(this, "PIN Change Failed", "Incorrect Current PIN.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            oldPinField.setText("");
            return;
        }

        if (newPin.length() != PIN_LENGTH || !newPin.matches("\\d+")) {
            pinChangeMessageLabel.setText("New PIN must be " + PIN_LENGTH + " digits.");
            new FabulousMessageDialog(this, "PIN Change Failed", "New PIN must be " + PIN_LENGTH + " digits and contain only numbers.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            newPinField.setText("");
            confirmNewPinField.setText("");
            return;
        }

        if (oldPin.equals(newPin)) {
            pinChangeMessageLabel.setText("New PIN cannot be the same as old PIN.");
            new FabulousMessageDialog(this, "PIN Change Failed", "New PIN cannot be the same as your old PIN.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            newPinField.setText("");
            confirmNewPinField.setText("");
            return;
        }

        if (!newPin.equals(confirmNewPin)) {
            pinChangeMessageLabel.setText("New PINs do not match.");
            new FabulousMessageDialog(this, "PIN Change Failed", "New PIN and Confirm PIN do not match.", FabulousMessageDialog.MessageType.ERROR).setVisible(true);
            confirmNewPinField.setText("");
            return;
        }

        currentCustomer.setPin(newPin);
        new FabulousMessageDialog(this, "PIN Change Successful", "Your PIN has been successfully changed!", FabulousMessageDialog.MessageType.SUCCESS).setVisible(true);
        cardLayout.show(cardPanel, "MainMenu");
        oldPinField.setText("");
        newPinField.setText("");
        confirmNewPinField.setText("");
        pinChangeMessageLabel.setText("");
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(ATM::new);
    }
}