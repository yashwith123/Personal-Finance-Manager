package financemanager.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Simple POJO representing a financial transaction.
 * Comments are included to help beginners follow the logic.
 */
public class Transaction {
    private final String id;
    private final LocalDate date;
    private final TransactionType type;
    private final double amount;
    private final String category;
    private final String description;

    private static final DateTimeFormatter CSV_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    public Transaction(LocalDate date, TransactionType type, double amount, String category, String description) {
        this.id = UUID.randomUUID().toString();
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.category = category == null ? "" : category;
        this.description = description == null ? "" : description;
    }

    // Constructor used when loading from CSV (preserves id)
    public Transaction(String id, LocalDate date, TransactionType type, double amount, String category,
            String description) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.category = category == null ? "" : category;
        this.description = description == null ? "" : description;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    // Convert this transaction to a CSV row (simple escaping for commas)
    public String toCSVRow() {
        return String.join(",",
                id,
                date.format(CSV_DATE),
                type.name(),
                String.valueOf(amount),
                escape(category),
                escape(description));
    }

    private String escape(String s) {
        if (s == null)
            return "";
        // Very simple escaping: wrap in quotes if contains comma or quote
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    // Parse a CSV row into a Transaction. Assumes the CSV format produced by this
    // class.
    public static Transaction fromCSV(String row) {
        // Split on commas but this is a simple parser; for real projects use a CSV
        // library.
        String[] parts = row.split(",");
        if (parts.length < 6)
            throw new IllegalArgumentException("Invalid CSV row: " + row);
        String id = parts[0];
        LocalDate date = LocalDate.parse(parts[1], CSV_DATE);
        TransactionType type = TransactionType.valueOf(parts[2]);
        double amount = Double.parseDouble(parts[3]);
        String category = unquote(parts[4]);
        String description = unquote(parts[5]);
        return new Transaction(id, date, type, amount, category, description);
    }

    private static String unquote(String s) {
        if (s == null)
            return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
