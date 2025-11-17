import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDateTime;

// ----------------- Base Account -----------------
class BankAcc {
    private double balance;
    private int pin;
    private long accNo;
    private static long nextAcc = 1001;
    private String accHolder;
    private ArrayList<String> transactionHistory;

    public BankAcc(double balance, int pin, String accHolder) {
        this.pin = pin;
        this.balance = balance;
        this.accNo = nextAcc++;
        this.accHolder = accHolder;
        this.transactionHistory = new ArrayList<>();
        addToHistory("Account created with balance " + balance);
        System.out.println("Account created successfully! Account No: " + this.accNo);
    }

    public long getAccNo() {
        return accNo;
    }

    public boolean verifyPin(int inputPin) {
        return this.pin == inputPin;
    }

    public void changePin(int oldPin, int newPin) {
        if (verifyPin(oldPin)) {
            this.pin = newPin;
            System.out.println("PIN changed successfully!");
            addToHistory("PIN changed");
        } else {
            System.out.println("Incorrect old PIN. Cannot change.");
        }
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            addToHistory("Deposited " + amount);
            System.out.println("Deposited Successfully: " + amount);
        } else {
            System.out.println("Invalid amount!");
        }
    }

    public void withdraw(double amount) {
        if (amount <= balance && amount > 0) {
            balance -= amount;
            addToHistory("Withdrawn " + amount);
            System.out.println("Withdrawn Successfully: " + amount);
        } else if (amount <= 0) {
            System.out.println("Invalid Amount!");
        } else {
            System.out.println("Insufficient Balance!");
        }
    }

    public double getBalanceValue() {
        return balance;
    }

    public void getBalance() {
        System.out.println("Available Balance: " + balance);
    }

    public void getAccDetail() {
        System.out.println("\n--- Account Details ---");
        System.out.println("Account Number : " + accNo);
        System.out.println("Account Holder : " + accHolder);
        System.out.println("Available Balance : " + balance);
    }

    public void showHistory() {
        System.out.println("\nTransaction History for Account " + accNo + ":");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (String record : transactionHistory) {
                System.out.println(record);
            }
        }
    }

    protected void addToHistory(String msg) {
        transactionHistory.add(msg + " on " + LocalDateTime.now());
    }

    protected void setBalance(double newBalance) {
        this.balance = newBalance;
    }
}

// ----------------- Savings Account -----------------
class SavingAcc extends BankAcc {
    private double interestRate;

    public SavingAcc(double balance, int pin, String accHolder, double interestRate) {
        super(balance, pin, accHolder);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void addInterest() {
        double interest = getBalanceValue() * interestRate / 100;
        setBalance(getBalanceValue() + interest);
        addToHistory("Interest Added " + interest);
        System.out.println("Interest Added: " + interest);
    }

    @Override
    public void getAccDetail() {
        super.getAccDetail();
        System.out.println("Account Type: Savings");
        System.out.println("Interest Rate: " + interestRate + "%");
    }
}

// ----------------- Current Account -----------------
class CurrentAcc extends BankAcc {
    private double overdraftLimit;

    public CurrentAcc(double balance, int pin, String accHolder, double overdraftLimit) {
        super(balance, pin, accHolder);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(double amount) {
        double currentBal = getBalanceValue();
        if (amount > 0 && amount <= currentBal + overdraftLimit) {
            double newBal = currentBal - amount;
            setBalance(newBal);
            addToHistory("Withdrawn " + amount + (newBal < 0 ? " (used overdraft)" : ""));
            System.out.println("Withdrawn Successfully: " + amount +
                    (newBal < 0 ? " (overdraft used: " + (-newBal) + ")" : ""));
        } else {
            System.out.println("Exceeds overdraft limit or invalid amount!");
        }
    }

    @Override
    public void getAccDetail() {
        super.getAccDetail();
        System.out.println("Account Type: Current");
        System.out.println("Overdraft Limit: " + overdraftLimit);
    }
}

// ----------------- CLI Banking System -----------------
public class BankSystem {
    private static ArrayList<BankAcc> accounts = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        printWelcome();
        while (true) {
            showMenu();
            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Please enter a valid number.");
                continue;
            }
            sc.nextLine();

            switch (choice) {
                case 1: createAccount(); break;
                case 2: deposit(); break;
                case 3: withdraw(); break;
                case 4: checkBalance(); break;
                case 5: accountDetails(); break;
                case 6: transactionHistory(); break;
                case 7: addInterestIfSavings(); break;
                case 8: changePin(); break;
                case 9:
                    System.out.println("Thank you! Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void printWelcome() {
        System.out.println("==================================");
        System.out.println("   Welcome to CLI Bank System  ");
        System.out.println("==================================");
    }

    private static void showMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Check Balance");
        System.out.println("5. View Account Details");
        System.out.println("6. Transaction History");
        System.out.println("7. Add Interest (Savings)");
        System.out.println("8. Change PIN");
        System.out.println("9. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void createAccount() {
        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Initial Deposit: ");
        double balance = readDoubleSafely();
        System.out.print("Set 4-digit PIN: ");
        int pin = readIntSafely();
        System.out.print("Select Account Type (1. Savings 2. Current): ");
        int type = readIntSafely();

        if (type == 1) {
            System.out.print("Enter Interest Rate (%): ");
            double rate = readDoubleSafely();
            accounts.add(new SavingAcc(balance, pin, name, rate));
        } else {
            System.out.print("Enter Overdraft Limit: ");
            double limit = readDoubleSafely();
            accounts.add(new CurrentAcc(balance, pin, name, limit));
        }
    }

    private static double readDoubleSafely() {
        while (true) {
            try {
                double v = sc.nextDouble();
                sc.nextLine();
                return v;
            } catch (Exception e) {
                sc.nextLine();
                System.out.print("Invalid number. Try again: ");
            }
        }
    }

    private static int readIntSafely() {
        while (true) {
            try {
                int v = sc.nextInt();
                sc.nextLine();
                return v;
            } catch (Exception e) {
                sc.nextLine();
                System.out.print("Invalid integer. Try again: ");
            }
        }
    }

    private static BankAcc findAccount() {
        System.out.print("Enter Account Number: ");
        long accNo;

        try {
            accNo = sc.nextLong();
        } catch (Exception e) {
            sc.nextLine();
            System.out.println("Invalid account number format.");
            return null;
        }
        sc.nextLine();

        for (BankAcc acc : accounts) {
            if (acc.getAccNo() == accNo) {
                System.out.print("Enter PIN: ");
                int pin = readIntSafely();
                if (acc.verifyPin(pin)) {
                    return acc;
                } else {
                    System.out.println("Incorrect PIN!");
                    return null;
                }
            }
        }
        System.out.println("Account not found!");
        return null;
    }

    private static void deposit() {
        BankAcc acc = findAccount();
        if (acc != null) {
            System.out.print("Enter amount to deposit: ");
            double amount = readDoubleSafely();
            acc.deposit(amount);
        }
    }

    private static void withdraw() {
        BankAcc acc = findAccount();
        if (acc != null) {
            System.out.print("Enter amount to withdraw: ");
            double amount = readDoubleSafely();
            acc.withdraw(amount);
        }
    }

    private static void checkBalance() {
        BankAcc acc = findAccount();
        if (acc != null) acc.getBalance();
    }

    private static void accountDetails() {
        BankAcc acc = findAccount();
        if (acc != null) acc.getAccDetail();
    }

    private static void transactionHistory() {
        BankAcc acc = findAccount();
        if (acc != null) acc.showHistory();
    }

    private static void addInterestIfSavings() {
        BankAcc acc = findAccount();
        if (acc != null) {
            if (acc instanceof SavingAcc) {
                ((SavingAcc) acc).addInterest();
            } else {
                System.out.println("Not a Savings Account!");
            }
        }
    }

    private static void changePin() {
        BankAcc acc = findAccount();
        if (acc != null) {
            System.out.print("Enter old PIN: ");
            int oldPin = readIntSafely();
            System.out.print("Enter new PIN: ");
            int newPin = readIntSafely();
            acc.changePin(oldPin, newPin);
        }
    }
}
