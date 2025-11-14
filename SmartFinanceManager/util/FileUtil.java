package util;

import model.Transaction;
import java.io.*;
import java.util.*;

public class FileUtil {
    private static final String DATA_DIR = "data";
    private static final String TRANS_FILE = DATA_DIR + File.separator + "expenses.txt";
    private static final String USER_FILE = DATA_DIR + File.separator + "users.txt";

    public static void ensureDataFiles() {
        try {
            File d = new File(DATA_DIR);
            if (!d.exists()) d.mkdirs();
            File tf = new File(TRANS_FILE);
            if (!tf.exists()) tf.createNewFile();
            File uf = new File(USER_FILE);
            if (!uf.exists()) uf.createNewFile();
        } catch (IOException e) {
            System.out.println("Error creating data files: " + e.getMessage());
        }
    }

    public static List<Transaction> loadTransactions() {
        List<Transaction> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(TRANS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Transaction t = Transaction.fromDataString(line);
                if (t != null) list.add(t);
            }
        } catch (IOException e) { /* ignore */ }
        return list;
    }

    public static void saveTransactions(List<Transaction> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TRANS_FILE))) {
            for (Transaction t : list) pw.println(t.toDataString());
        } catch (IOException e) { System.out.println("Error saving transactions: " + e.getMessage()); }
    }

    public static Map<String,String> loadUsers() {
        Map<String,String> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",",2);
                if (p.length==2) map.put(p[0], p[1]);
            }
        } catch (IOException e) { /* ignore */ }
        return map;
    }

    public static void saveUsers(Map<String,String> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE))) {
            for (Map.Entry<String,String> e : users.entrySet()) pw.println(e.getKey() + "," + e.getValue());
        } catch (IOException e) { System.out.println("Error saving users: " + e.getMessage()); }
    }
}
