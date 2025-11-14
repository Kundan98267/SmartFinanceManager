package service;

import model.Transaction;
import model.User;
import util.FileUtil;
import java.util.*;

public class ExpenseService {
    private List<Transaction> transactions;
    private Map<String, String> users; // username -> password

    public ExpenseService() {
        this.transactions = FileUtil.loadTransactions();
        this.users = FileUtil.loadUsers();
    }

    public boolean registerUser(String username, String password) {
        if (users.containsKey(username)) return false;
        users.put(username, password);
        FileUtil.saveUsers(users);
        return true;
    }

    public boolean login(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
        System.out.println("✅ Transaction added");
    }

    public void viewTransactions(String username) {
        System.out.println("\n--- Transactions for " + username + " ---");
        boolean found = false;
        for (Transaction t : transactions) {
            if (t.getUsername().equals(username)) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found) System.out.println("No transactions found");
    }

    public void viewSummary(String username) {
        double income = 0, expense = 0;
        for (Transaction t : transactions) {
            if (t.getUsername().equals(username)) {
                if (t.getType().equalsIgnoreCase("Income")) income += t.getAmount();
                else expense += t.getAmount();
            }
        }
        System.out.println("\n===== SUMMARY for " + username + " =====");
        System.out.println("Total Income: ₹" + income);
        System.out.println("Total Expense: ₹" + expense);
        System.out.println("Net Balance: ₹" + (income - expense));
    }

    public void searchByCategory(String username, String category) {
        System.out.println("\n--- Category: " + category + " ---");
        boolean found = false;
        for (Transaction t : transactions) {
            if (t.getUsername().equals(username) && t.getCategory().equalsIgnoreCase(category)) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found) System.out.println("No transactions found in this category");
    }

    public List<Transaction> getAllTransactions() { return transactions; }

    public void saveAll() {
        FileUtil.saveTransactions(transactions);
        FileUtil.saveUsers(users);
    }
}
