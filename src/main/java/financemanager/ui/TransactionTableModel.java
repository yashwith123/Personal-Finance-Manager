package financemanager.ui;

import financemanager.core.FinanceManager;
import financemanager.model.Transaction;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class TransactionTableModel extends AbstractTableModel {
    private final FinanceManager manager;
    private List<Transaction> transactions;
    private final String[] columns = { "Date", "Type", "Amount", "Category", "Description" };

    public TransactionTableModel(FinanceManager manager) {
        this.manager = manager;
        refresh();
    }

    public void refresh() {
        this.transactions = manager.getAllTransactions();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return transactions == null ? 0 : transactions.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Transaction t = transactions.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return t.getDate();
            case 1:
                return t.getType();
            case 2:
                return t.getAmount();
            case 3:
                return t.getCategory();
            case 4:
                return t.getDescription();
            default:
                return null;
        }
    }

    // Helper to access the underlying Transaction for a model row
    public Transaction getTransactionAt(int rowIndex) {
        return transactions.get(rowIndex);
    }
}
