package financemanager.ui;

import financemanager.core.FinanceManager;
import financemanager.model.Transaction;
import financemanager.model.TransactionType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Updated GUI with a modern dashboard-style layout.
 * Focus for this change: top dashboard cards, table styling, and button
 * improvements.
 */
public class FinanceManagerGUI extends JFrame {
    private final FinanceManager manager;
    private final TransactionTableModel tableModel;

    // Dashboard value labels
    private final JLabel balanceValueLabel = new JLabel();
    private final JLabel incomeValueLabel = new JLabel();
    private final JLabel expenseValueLabel = new JLabel();

    public FinanceManagerGUI(FinanceManager manager) {
        super("Personal Finance Manager");
        this.manager = manager;
        this.tableModel = new TransactionTableModel(manager);

        // Try to set a modern look-and-feel (Nimbus) when available
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Root panel with padding and light background
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        root.setBackground(new Color(245, 247, 249));
        setContentPane(root);

        // Top dashboard cards (equal sizes)
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(0, 110));

        balanceValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        incomeValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        expenseValueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topPanel.add(createCard("Balance", balanceValueLabel, new Color(33, 150, 243)));
        topPanel.add(createCard("Income", incomeValueLabel, new Color(76, 175, 80)));
        topPanel.add(createCard("Expense", expenseValueLabel, new Color(244, 67, 54)));

        updateTotals();

        // Header area: dashboard + search
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(topPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JTextField searchField = new JTextField(28);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Search category or description");
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        header.add(searchPanel, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);

        // Transaction table with improved styling
        JTable table = new JTable(tableModel);
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(220, 235, 255));
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableHeader.setBackground(new Color(250, 250, 250));
        tableHeader.setForeground(new Color(60, 60, 60));
        tableHeader.setReorderingAllowed(false);

        // Cell renderer for alternating rows and coloring
        table.setDefaultRenderer(Object.class, new TransactionCellRenderer(tableModel));

        // column sizing
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(300);

        // Add sorting and searching abilities
        TableRowSorter<TransactionTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String text = searchField.getText();
                if (text == null || text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 3, 4));
                }
            }

            public void insertUpdate(DocumentEvent e) {
                update();
            }

            public void removeUpdate(DocumentEvent e) {
                update();
            }

            public void changedUpdate(DocumentEvent e) {
                update();
            }
        });

        // Context menu for table (delete) - needs to exist before mouse listener
        JPopupMenu popup = new JPopupMenu();
        JMenuItem miDelete = new JMenuItem("Delete");
        popup.add(miDelete);

        // Mouse interactions: right-click context menu and double-click details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && e.getClickCount() == 1) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        table.setRowSelectionInterval(row, row);
                        popup.show(table, e.getX(), e.getY());
                    }
                } else if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.getSelectedRow();
                    if (row == -1)
                        return;
                    int modelRow = table.convertRowIndexToModel(row);
                    Transaction t = tableModel.getTransactionAt(modelRow);
                    JOptionPane.showMessageDialog(FinanceManagerGUI.this,
                            String.format("Date: %s%nType: %s%nAmount: %s%nCategory: %s%nDescription: %s",
                                    t.getDate(), t.getType(), formatCurrency(t.getAmount()), t.getCategory(),
                                    t.getDescription()),
                            "Transaction Details", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 228)));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setViewportBorder(new EmptyBorder(8, 8, 8, 8));
        root.add(scroll, BorderLayout.CENTER);

        // Controls (buttons) area
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(new EmptyBorder(8, 0, 0, 0));
        GridBagConstraints cc = new GridBagConstraints();
        cc.gridx = 0;
        cc.gridy = 0;
        cc.weightx = 1;
        cc.anchor = GridBagConstraints.EAST;

        JButton addBtn = styledButton("+ Add Transaction");
        JButton deleteBtn = styledButton("Delete");
        JButton refreshBtn = styledButton("Refresh");
        JButton analyticsBtn = styledButton("Expense Analytics");
        JButton reportBtn = styledButton("Monthly Report");
        JButton exitBtn = styledButton("Exit");

        deleteBtn.setEnabled(false);

        // Add buttons with consistent spacing
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btns.setOpaque(false);
        btns.add(addBtn);
        btns.add(deleteBtn);
        btns.add(refreshBtn);
        btns.add(analyticsBtn);
        btns.add(reportBtn);
        btns.add(exitBtn);
        cc.gridx = 1;
        cc.gridy = 0;
        cc.weightx = 0;
        cc.anchor = GridBagConstraints.EAST;
        controls.add(btns, cc);

        root.add(controls, BorderLayout.SOUTH);

        // Actions
        addBtn.addActionListener(e -> {
            AddTransactionDialog dlg = new AddTransactionDialog(this);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                try {
                    if (dlg.getSelectedType() == TransactionType.INCOME) {
                        manager.addIncome(dlg.getAmount(), dlg.getCategory(), dlg.getDescription());
                    } else {
                        manager.addExpense(dlg.getAmount(), dlg.getCategory(), dlg.getDescription());
                    }
                    manager.reload();
                    tableModel.refresh();
                    updateTotals();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Failed to save transaction: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshBtn.addActionListener(e -> {
            try {
                manager.reload();
                tableModel.refresh();
                updateTotals();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to reload transactions: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Delete action
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1)
                return;
            int modelRow = table.convertRowIndexToModel(row);
            Transaction t = tableModel.getTransactionAt(modelRow);
            int ok = JOptionPane.showConfirmDialog(this, "Delete selected transaction?", "Confirm",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                try {
                    if (manager.deleteTransaction(t.getId())) {
                        manager.reload();
                        tableModel.refresh();
                        updateTotals();
                    } else {
                        JOptionPane.showMessageDialog(this, "Transaction not found.");
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Failed to delete transaction: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Popup menu hooks
        miDelete.addActionListener(ae -> deleteBtn.doClick());

        // Enable delete button when selection changes
        table.getSelectionModel().addListSelectionListener(evt -> {
            boolean sel = table.getSelectedRow() != -1;
            deleteBtn.setEnabled(sel);
        });

        reportBtn.addActionListener(e -> {
            MonthlyReportDialog dlg = new MonthlyReportDialog(this, manager);
            dlg.setVisible(true);
        });

        analyticsBtn.addActionListener(e -> {
            try {
                ExpenseAnalyticsDialog dlg = new ExpenseAnalyticsDialog(this, manager);
                dlg.setVisible(true);
            } catch (NoClassDefFoundError | Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Expense Analytics requires JFreeChart on the classpath.\n" +
                                "Download jfreechart and add the JAR(s) to your classpath.\n" +
                                "Example run (Windows): java -cp out;lib/jfreechart-1.5.4.jar;lib/jcommon-1.0.23.jar financemanager.App",
                        "Library Missing", JOptionPane.ERROR_MESSAGE);
            }
        });

        exitBtn.addActionListener(e -> dispose());

        setSize(1100, 650);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Create a simple dashboard card with a title and a big value label
    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(12, 16, 12, 16)));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(0, 100));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(80, 80, 80));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accent);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(valueLabel, BorderLayout.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    // Format totals and update dashboard labels
    private void updateTotals() {
        List<financemanager.model.Transaction> all = manager.getAllTransactions();
        double income = all.stream().filter(t -> t.getType() == TransactionType.INCOME).mapToDouble(t -> t.getAmount())
                .sum();
        double expense = all.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(t -> t.getAmount()).sum();
        double balance = income - expense;

        balanceValueLabel.setText(formatCurrency(balance));
        incomeValueLabel.setText(formatCurrency(income));
        expenseValueLabel.setText(formatCurrency(expense));
    }

    private String formatCurrency(double v) {
        return String.format(Locale.getDefault(), "₹%,.2f", v);
    }

    // Create a consistently styled button with a hover effect
    private JButton styledButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(33, 150, 243));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(b.getBackground().brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(33, 150, 243));
            }
        });
        return b;
    }

    // Renderer that applies alternating row colors and income/expense color coding
    private static class TransactionCellRenderer extends DefaultTableCellRenderer {
        private final TransactionTableModel model;

        public TransactionCellRenderer(TransactionTableModel model) {
            this.model = model;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            int modelRow = table.convertRowIndexToModel(row);

            // alternating background
            if (!isSelected) {
                if (row % 2 == 0)
                    c.setBackground(Color.WHITE);
                else
                    c.setBackground(new Color(250, 250, 250));
            }

            // color based on transaction type (apply to entire row by coloring foreground)
            Object typeObj = null;
            try {
                typeObj = model.getValueAt(modelRow, 1);
            } catch (Exception ignored) {
            }

            if (!isSelected && typeObj instanceof TransactionType) {
                TransactionType t = (TransactionType) typeObj;
                if (t == TransactionType.INCOME)
                    c.setForeground(new Color(0, 110, 55));
                else if (t == TransactionType.EXPENSE)
                    c.setForeground(new Color(180, 25, 25));
                else
                    c.setForeground(Color.DARK_GRAY);
            } else if (!isSelected) {
                c.setForeground(Color.DARK_GRAY);
            }

            // center alignment for most columns, left for description
            if (column == 4)
                setHorizontalAlignment(SwingConstants.LEFT);
            else
                setHorizontalAlignment(SwingConstants.CENTER);

            return c;
        }
    }
}
