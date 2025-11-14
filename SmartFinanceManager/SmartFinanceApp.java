import service.ExpenseService;
import service.MonthlyTracker;
import util.FileUtil;
import model.Transaction;
import model.User;
import java.util.Scanner;

public class SmartFinanceApp {
    private static Scanner sc = new Scanner(System.in);
    private static ExpenseService expenseService = new ExpenseService();
    private static MonthlyTracker monthlyTracker = new MonthlyTracker(expenseService);
    private static String currentUser = null;

    public static void main(String[] args) {
        System.out.println("===== Smart Finance Manager =====");
        FileUtil.ensureDataFiles();
        mainMenu();
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("\n1. Register\n2. Login\n3. Exit");
            System.out.print("Choose: ");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1 -> register();
                case 2 -> { if (login()) userMenu(); }
                case 3 -> { expenseService.saveAll(); System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice"); 
            }
        }
    }

    private static void register() {
        System.out.print("Enter username: ");
        String u = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String p = sc.nextLine().trim();
        if (expenseService.registerUser(u, p)) System.out.println("✅ Registered"); 
        else System.out.println("❌ Username exists");
    }

    private static boolean login() {
        System.out.print("Enter username: ");
        String u = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String p = sc.nextLine().trim();
        if (expenseService.login(u, p)) { currentUser = u; System.out.println("✅ Login success"); return true; }
        System.out.println("❌ Invalid credentials"); return false;
    }

    private static void userMenu() {
        while (true) {
            System.out.println("\n===== Menu (user: " + currentUser + ") =====");
            System.out.println("1. Add Expense\n2. Add Income\n3. View Transactions\n4. View Summary\n5. Search by Category\n6. Monthly Report\n7. Export Monthly Report (CSV)\n8. Logout");
            System.out.print("Choose: ");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1 -> addTransaction("Expense");
                case 2 -> addTransaction("Income");
                case 3 -> expenseService.viewTransactions(currentUser);
                case 4 -> expenseService.viewSummary(currentUser);
                case 5 -> { System.out.print("Category: "); String c = sc.nextLine(); expenseService.searchByCategory(currentUser, c); }
                case 6 -> monthlyTracker.printMonthlyReport(currentUser);
                case 7 -> {
                    System.out.print("Enter month-year to export (e.g. 11-2025) or 'all' for all months: ");
                    String m = sc.nextLine().trim();
                    System.out.print("Output filename (e.g. report.csv): ");
                    String fname = sc.nextLine().trim();
                    boolean ok = monthlyTracker.exportToCSV(currentUser, m, fname);
                    if (ok) System.out.println("✅ Exported to " + fname);
                    else System.out.println("❌ Export failed or no data");
                }
                case 8 -> { expenseService.saveAll(); currentUser = null; System.out.println("Logged out"); return; }
                default -> System.out.println("Invalid choice"); 
            }
        }
    }

    private static void addTransaction(String type) {
        System.out.print("Category: "); String cat = sc.nextLine().trim();
        System.out.print("Amount: "); double amt = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Date (dd-MM-yyyy): "); String date = sc.nextLine().trim();
        System.out.print("Description: "); String desc = sc.nextLine().trim();
        Transaction t = new Transaction(currentUser, type, cat, amt, date, desc);
        expenseService.addTransaction(t);
    }
}
