import java.io.*;
import java.util.*;

class Expense {
    private String category;
    private double amount;
    private String date; // simple string for now (dd-mm-yyyy)

    public Expense(String category, double amount, String date) {
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }

    @Override
    public String toString() {
        return date + " | " + category + " | $" + amount;
    }
}

class ExpenseManager {
    private List<Expense> expenses = new ArrayList<>();
    private final String filePath = "data/expenses.csv";

    // Add expense
    public void addExpense(String category, double amount, String date) {
        Expense expense = new Expense(category, amount, date);
        expenses.add(expense);
        saveToFile(expense);
    }

    // View all expenses
    public void viewExpenses() {
        if (expenses.isEmpty()) {
            loadFromFile(); // load saved expenses if not loaded
        }
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        System.out.println("---- All Expenses ----");
        for (Expense e : expenses) {
            System.out.println(e);
        }
    }

    // Show category-wise summary
    public void categorySummary() {
        Map<String, Double> summary = new HashMap<>();
        loadFromFile();
        for (Expense e : expenses) {
            summary.put(e.getCategory(), summary.getOrDefault(e.getCategory(), 0.0) + e.getAmount());
        }
        System.out.println("---- Category Summary ----");
        for (String category : summary.keySet()) {
            System.out.println(category + ": $" + summary.get(category));
        }
    }

    // Save expense to CSV file
    private void saveToFile(Expense expense) {
        try (FileWriter fw = new FileWriter(filePath, true)) {
            fw.write(expense.getDate() + "," + expense.getCategory() + "," + expense.getAmount() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load expenses from CSV
    private void loadFromFile() {
        expenses.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String date = parts[0];
                    String category = parts[1];
                    double amount = Double.parseDouble(parts[2]);
                    expenses.add(new Expense(category, amount, date));
                }
            }
        } catch (IOException e) {
            // file might not exist initially
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ExpenseManager manager = new ExpenseManager();
        int choice;

        do {
            System.out.println("\n==== Expense Tracker ====");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Category Summary");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter date (dd-mm-yyyy): ");
                    String date = sc.nextLine();
                    System.out.print("Enter category: ");
                    String category = sc.nextLine();
                    System.out.print("Enter amount: ");
                    double amount = sc.nextDouble();
                    manager.addExpense(category, amount, date);
                    System.out.println("Expense added!");
                    break;
                case 2:
                    manager.viewExpenses();
                    break;
                case 3:
                    manager.categorySummary();
                    break;
                case 4:
                    System.out.println("Exiting... Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 4);

        sc.close();
    }
}

