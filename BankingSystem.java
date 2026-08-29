import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ==========================================
// 1. MAIN DRIVER CLASS
// ==========================================
public class BankingSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankService();

        // Sample accounts
        bankService.addAccount(new SavingsAccount("SB101", "Aman Sharma", 1234, 5000));
        bankService.addAccount(new CurrentAccount("CA202", "Tech Corp", 9999, 15000));

        while (true) {
            System.out.println("\n===== SMART BANKING & TRANSACTION SYSTEM =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Funds");
            System.out.println("5. Check Account Details & Balance");
            System.out.println("6. View Transaction History");
            System.out.println("7. Exit");
            System.out.print("Select an option (1-7): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.nextLine();
                continue;
            }

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter Account Number (e.g. SB102): ");
                    String accNo = scanner.nextLine().trim();
                    System.out.print("Enter Account Holder Name: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Set 4-digit PIN: ");
                    int pin = scanner.nextInt();
                    System.out.print("Initial Deposit Amount: INR ");
                    double initBalance = scanner.nextDouble();
                    System.out.print("Account Type (1 for Savings, 2 for Current): ");
                    int type = scanner.nextInt();
                    scanner.nextLine();

                    if (type == 1) {
                        bankService.addAccount(new SavingsAccount(accNo, name, pin, initBalance));
                    } else if (type == 2) {
                        bankService.addAccount(new CurrentAccount(accNo, name, pin, initBalance));
                    } else {
                        System.out.println("Invalid account type selected.");
                    }
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    String depAccNo = scanner.nextLine().trim();
                    Account depAcc = bankService.getAccount(depAccNo);
                    if (depAcc != null) {
                        System.out.print("Enter Deposit Amount: INR ");
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        depAcc.deposit(amount);
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    String withAccNo = scanner.nextLine().trim();
                    Account withAcc = bankService.getAccount(withAccNo);
                    if (withAcc != null) {
                        System.out.print("Enter Withdrawal Amount: INR ");
                        double amount = scanner.nextDouble();
                        System.out.print("Enter PIN: ");
                        int enteredPin = scanner.nextInt();
                        scanner.nextLine();

                        try {
                            withAcc.withdraw(amount, enteredPin);
                        } catch (InsufficientFundsException | InvalidPinException e) {
                            System.out.println(e.getMessage());
                        }
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 4:
                    System.out.print("Enter Sender Account Number: ");
                    String senderAcc = scanner.nextLine().trim();
                    System.out.print("Enter Receiver Account Number: ");
                    String receiverAcc = scanner.nextLine().trim();
                    System.out.print("Enter Transfer Amount: INR ");
                    double transferAmt = scanner.nextDouble();
                    System.out.print("Enter Sender PIN: ");
                    int senderPin = scanner.nextInt();
                    scanner.nextLine();

                    bankService.transferFunds(senderAcc, receiverAcc, transferAmt, senderPin);
                    break;

                case 5:
                    System.out.print("Enter Account Number: ");
                    String viewAccNo = scanner.nextLine().trim();
                    Account viewAcc = bankService.getAccount(viewAccNo);
                    if (viewAcc != null) {
                        viewAcc.displayAccountDetails();
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 6:
                    System.out.print("Enter Account Number: ");
                    String histAccNo = scanner.nextLine().trim();
                    Account histAcc = bankService.getAccount(histAccNo);
                    if (histAcc != null) {
                        System.out.println("\n--- Transaction History for " + histAccNo + " ---");
                        for (String entry : histAcc.getTransactionHistory()) {
                            System.out.println(entry);
                        }
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 7:
                    System.out.println("Thank you for using Smart Banking System. Goodbye!");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid choice! Please select between 1 and 7.");
            }
        }
    }
}

// ==========================================
// 2. CUSTOM EXCEPTIONS
// ==========================================
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

class InvalidPinException extends Exception {
    public InvalidPinException(String message) {
        super(message);
    }
}

// ==========================================
// 3. ABSTRACTION INTERFACE
// ==========================================
interface IAccountOperations {
    void deposit(double amount);
    void withdraw(double amount, int enteredPin) throws InsufficientFundsException, InvalidPinException;
    double calculateInterest();
    void displayAccountDetails();
}

// ==========================================
// 4. BASE ABSTRACT CLASS
// ==========================================
abstract class Account implements IAccountOperations {
    private String accountNumber;
    private String accountHolderName;
    private int pin;
    protected double balance;
    private List<String> transactionHistory;

    public Account(String accountNumber, String accountHolderName, int pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.pin = pin;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        addTransaction("Account opened with initial balance: INR " + initialBalance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean validatePin(int enteredPin) {
        return this.pin == enteredPin;
    }

    public List<String> getTransactionHistory() {
        return transactionHistory;
    }

    public void addTransaction(String detail) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = "[" + timestamp + "] " + detail;
        transactionHistory.add(entry);
        logTransactionToFile(entry);
    }

    private void logTransactionToFile(String logEntry) {
        try (FileWriter fw = new FileWriter("bank_audit_log.txt", true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("Acc: " + accountNumber + " | " + logEntry);
        } catch (IOException e) {
            System.err.println("File logging failed: " + e.getMessage());
        }
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount!");
            return;
        }
        balance += amount;
        addTransaction("Deposited: INR " + amount + " | Current Balance: INR " + balance);
        System.out.println("Successfully deposited INR " + amount);
    }

    @Override
    public abstract void withdraw(double amount, int enteredPin) throws InsufficientFundsException, InvalidPinException;

    @Override
    public void displayAccountDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Holder Name    : " + accountHolderName);
        System.out.println("Current Balance: INR " + balance);
    }
}

// ==========================================
// 5. CHILD CLASSES
// ==========================================
class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 1000.0;
    private static final double INTEREST_RATE = 4.5;

    public SavingsAccount(String accountNumber, String accountHolderName, int pin, double initialBalance) {
        super(accountNumber, accountHolderName, pin, initialBalance);
    }

    @Override
    public void withdraw(double amount, int enteredPin) throws InsufficientFundsException, InvalidPinException {
        if (!validatePin(enteredPin)) {
            throw new InvalidPinException("Error: Invalid PIN entered!");
        }
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return;
        }
        if (balance - amount < MIN_BALANCE) {
            throw new InsufficientFundsException("Error: Minimum balance of INR " + MIN_BALANCE + " must be maintained.");
        }

        balance -= amount;
        addTransaction("Withdrawn: INR " + amount + " | Current Balance: INR " + balance);
        System.out.println("INR " + amount + " withdrawn successfully from Savings Account.");
    }

    @Override
    public double calculateInterest() {
        return (balance * INTEREST_RATE) / 100;
    }

    @Override
    public void displayAccountDetails() {
        super.displayAccountDetails();
        System.out.println("Account Type   : Savings Account");
        System.out.println("Interest Rate  : " + INTEREST_RATE + "%");
        System.out.println("Est. Interest  : INR " + calculateInterest());
        System.out.println("----------------------------------------");
    }
}

class CurrentAccount extends Account {
    private static final double OVERDRAFT_LIMIT = 20000.0;

    public CurrentAccount(String accountNumber, String accountHolderName, int pin, double initialBalance) {
        super(accountNumber, accountHolderName, pin, initialBalance);
    }

    @Override
    public void withdraw(double amount, int enteredPin) throws InsufficientFundsException, InvalidPinException {
        if (!validatePin(enteredPin)) {
            throw new InvalidPinException("Error: Invalid PIN entered!");
        }
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return;
        }
        if (balance + OVERDRAFT_LIMIT < amount) {
            throw new InsufficientFundsException("Error: Overdraft limit of INR " + OVERDRAFT_LIMIT + " exceeded.");
        }

        balance -= amount;
        addTransaction("Withdrawn: INR " + amount + " | Current Balance: INR " + balance);
        System.out.println("INR " + amount + " withdrawn successfully from Current Account.");
    }

    @Override
    public double calculateInterest() {
        return 0.0;
    }

    @Override
    public void displayAccountDetails() {
        super.displayAccountDetails();
        System.out.println("Account Type   : Current Account");
        System.out.println("Overdraft Limit: INR " + OVERDRAFT_LIMIT);
        System.out.println("----------------------------------------");
    }
}

// ==========================================
// 6. SERVICE LAYER
// ==========================================
class BankService {
    private Map<String, Account> accounts = new HashMap<>();

    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
        System.out.println("Account registered successfully for " + account.getAccountHolderName());
    }

    public Account getAccount(String accNum) {
        return accounts.get(accNum);
    }

    public void transferFunds(String senderAccNum, String receiverAccNum, double amount, int pin) {
        Account sender = accounts.get(senderAccNum);
        Account receiver = accounts.get(receiverAccNum);

        if (sender == null || receiver == null) {
            System.out.println("Transfer Failed: One or both account numbers are invalid.");
            return;
        }

        try {
            sender.withdraw(amount, pin);
            receiver.deposit(amount);

            sender.addTransaction("Transferred INR " + amount + " to Account [" + receiverAccNum + "]");
            receiver.addTransaction("Received INR " + amount + " from Account [" + senderAccNum + "]");

            System.out.println("INR " + amount + " transferred successfully to " + receiver.getAccountHolderName());
        } catch (InsufficientFundsException | InvalidPinException e) {
            System.out.println(e.getMessage());
        }
    }
}
