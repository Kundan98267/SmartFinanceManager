package service;

import model.Transaction;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;

public class MonthlyTracker {
    private ExpenseService expenseService;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public MonthlyTracker(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    public Map<String, double[]> monthlySummary(String username) {
        Map<String, double[]> map = new TreeMap<>(); // key: MM-YYYY -> [income, expense]
        List<Transaction> list = expenseService.getAllTransactions();
        for (Transaction t : list) {
            if (!t.getUsername().equals(username)) continue;
            try {
                LocalDate d = LocalDate.parse(t.getDate(), formatter);
                String key = String.format("%02d-%d", d.getMonthValue(), d.getYear());
                map.putIfAbsent(key, new double[]{0.0, 0.0});
                if (t.getType().equalsIgnoreCase("Income")) map.get(key)[0] += t.getAmount();
                else map.get(key)[1] += t.getAmount();
            } catch (Exception e) {
                // skip invalid date formats
            }
        }
        return map;
    }

    public void printMonthlyReport(String username) {
        Map<String, double[]> map = monthlySummary(username);
        if (map.isEmpty()) { System.out.println("No monthly data found"); return; }
        System.out.println("\n===== MONTHLY REPORT for " + username + " =====");
        System.out.printf("%-10s %-12s %-12s %-12s\n", "Month", "Income(₹)", "Expense(₹)", "Balance(₹)");
        System.out.println("----------------------------------------------------");
        for (String k : map.keySet()) {
            double inc = map.get(k)[0];
            double exp = map.get(k)[1];
            System.out.printf("%-10s %-12.2f %-12.2f %-12.2f\n", k, inc, exp, (inc - exp));
        }
    }

    public boolean exportToCSV(String username, String monthFilter, String outFilename) {
        Map<String, double[]> map = monthlySummary(username);
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFilename))) {
            pw.println("Month,Income,Expense,Balance");
            for (String k : map.keySet()) {
                if (!monthFilter.equalsIgnoreCase("all") && !k.equals(monthFilter)) continue;
                double inc = map.get(k)[0];
                double exp = map.get(k)[1];
                pw.printf("%s,%.2f,%.2f,%.2f\n", k, inc, exp, (inc - exp));
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
