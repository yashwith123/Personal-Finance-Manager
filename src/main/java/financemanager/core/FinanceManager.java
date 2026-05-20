package financemanager.core;

import financemanager.model.Transaction;
import financemanager.model.TransactionType;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FinanceManager holds the core business logic: add income/expense and compute
 * balances.
 * It stores transactions in a CSV file and also keeps an in-memory list for
 * quick queries.
 */
public class FinanceManager {
    private final Path csvPath;
    private final List<Transaction> transactions = new ArrayList<>();

    public FinanceManager(Path csvPath) throws IOException {
        this.csvPath = csvPath;
        ensureCsvExists();
        loadTransactions();
    }

    private void ensureCsvExists() throws IOException {
        Path parent = csvPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(csvPath)) {
            // write header
            Files.write(csvPath, "id,date,type,amount,category,description\n".getBytes(), StandardOpenOption.CREATE);
        }
    }

    private void loadTransactions() throws IOException {
        List<String> lines = Files.readAllLines(csvPath);
        transactions.clear();
        for (int i = 1; i < lines.size(); i++) { // skip header
            String line = lines.get(i).trim();
            if (line.isEmpty())
                continue;
            try {
                transactions.add(Transaction.fromCSV(line));
            } catch (Exception e) {
                // skip malformed lines but print to console for debugging
                System.err.println("Skipping bad CSV row: " + line);
            }
        }
    }

    // Reload transactions from disk (useful for external edits or refresh)
    public synchronized void reload() throws IOException {
        loadTransactions();
    }

    private synchronized void appendTransaction(Transaction t) throws IOException {
        // append to file
        try (BufferedWriter w = Files.newBufferedWriter(csvPath, StandardOpenOption.APPEND)) {
            w.write(t.toCSVRow());
            w.newLine();
        }
        transactions.add(t);
    }

    // Public API: add income
    public void addIncome(double amount, String category, String description) throws IOException {
        Transaction t = new Transaction(LocalDate.now(), TransactionType.INCOME, amount, category, description);
        appendTransaction(t);
    }

    // Public API: add expense
    public void addExpense(double amount, String category, String description) throws IOException {
        Transaction t = new Transaction(LocalDate.now(), TransactionType.EXPENSE, amount, category, description);
        appendTransaction(t);
    }

    // Delete a transaction by id and rewrite the CSV
    public synchronized boolean deleteTransaction(String id) throws IOException {
        boolean removed = transactions.removeIf(t -> t.getId().equals(id));
        if (removed) {
            // rewrite file with header then all transactions
            try (BufferedWriter w = Files.newBufferedWriter(csvPath, StandardOpenOption.TRUNCATE_EXISTING)) {
                w.write("id,date,type,amount,category,description\n");
                for (Transaction t : transactions) {
                    w.write(t.toCSVRow());
                    w.newLine();
                }
            }
        }
        return removed;
    }

    // Compute current balance = sum(income) - sum(expense)
    public double getBalance() {
        double income = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount).sum();
        double expense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount).sum();
        return income - expense;
    }

    // Get all transactions
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // Monthly report: simple list of transactions for year/month
    public List<Transaction> getMonthlyTransactions(int year, int month) {
        return transactions.stream()
                .filter(t -> t.getDate().getYear() == year && t.getDate().getMonthValue() == month)
                .collect(Collectors.toList());
    }
}
