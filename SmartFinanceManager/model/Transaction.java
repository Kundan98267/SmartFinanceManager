package model;

public class Transaction {
    private String username;
    private String type; // Income or Expense
    private String category;
    private double amount;
    private String date; // dd-MM-yyyy
    private String description;

    public Transaction(String username, String type, String category, double amount, String date, String description) {
        this.username = username;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public String getUsername() { return username; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return date + " | " + type + " | " + category + " | ₹" + amount + " | " + description;
    }

    public String toDataString() {
        // used for file storage
        return username + "," + type + "," + category + "," + amount + "," + date + "," + description;
    }

    public static Transaction fromDataString(String line) {
        String[] p = line.split(",", 6);
        if (p.length < 6) return null;
        return new Transaction(p[0], p[1], p[2], Double.parseDouble(p[3]), p[4], p[5]);
    }
}
