package financemanager.ui;

import financemanager.core.FinanceManager;
import financemanager.model.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Year;
import java.util.List;

public class MonthlyReportDialog extends JDialog {
    private final FinanceManager manager;

    public MonthlyReportDialog(Frame owner, FinanceManager manager) {
        super(owner, "Monthly Report", true);
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(new EmptyBorder(8, 8, 0, 8));

        Integer[] months = new Integer[12];
        for (int i = 0; i < 12; i++)
            months[i] = i + 1;
        JComboBox<Integer> monthBox = new JComboBox<>(months);

        int currentYear = Year.now().getValue();
        Integer[] years = new Integer[6];
        for (int i = 0; i < years.length; i++)
            years[i] = currentYear - (years.length - 1) + i;
        JComboBox<Integer> yearBox = new JComboBox<>(years);

        JButton show = new JButton("Show");
        JLabel monthLabel = new JLabel("Month:");
        JLabel yearLabel = new JLabel("Year:");
        monthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        yearLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        monthBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        yearBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        show.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(monthLabel);
        top.add(monthBox);
        top.add(yearLabel);
        top.add(yearBox);
        top.add(show);

        add(top, BorderLayout.NORTH);

        String[] cols = { "Date", "Type", "Amount", "Category", "Description" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tm);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 228)));
        sp.setViewportBorder(new EmptyBorder(8, 8, 8, 8));
        add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel totals = new JLabel(" ");
        totals.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton close = new JButton("Close");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(close);
        bottom.add(totals, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        show.addActionListener(e -> {
            int month = (Integer) monthBox.getSelectedItem();
            int year = (Integer) yearBox.getSelectedItem();
            List<Transaction> list = manager.getMonthlyTransactions(year, month);
            tm.setRowCount(0);
            double income = 0, expense = 0;
            for (Transaction t : list) {
                tm.addRow(
                        new Object[] { t.getDate(), t.getType(), t.getAmount(), t.getCategory(), t.getDescription() });
                if (t.getType().name().equals("INCOME"))
                    income += t.getAmount();
                else
                    expense += t.getAmount();
            }
            totals.setText(String.format("Income: ₹%,.2f   Expense: ₹%,.2f   Balance: ₹%,.2f", income, expense,
                    income - expense));
        });

        close.addActionListener(e -> setVisible(false));

        setSize(820, 520);
        setLocationRelativeTo(owner);
    }
}
