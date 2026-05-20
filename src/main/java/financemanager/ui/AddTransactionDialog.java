package financemanager.ui;

import financemanager.model.TransactionType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AddTransactionDialog extends JDialog {
    private final JComboBox<TransactionType> typeBox = new JComboBox<>(TransactionType.values());
    private final JTextField amountField = new JTextField(12);
    private final JComboBox<String> categoryBox;
    private final JTextField descriptionField = new JTextField(18);
    private boolean confirmed = false;

    public AddTransactionDialog(Frame owner) {
        super(owner, "Add Transaction", true);
        setLayout(new BorderLayout());

        // Categories (editable combo to allow custom categories)
        String[] categories = { "Food", "Travel", "Shopping", "Bills", "Salary", "Investment", "Entertainment",
                "Health", "Education", "Other" };
        categoryBox = new JComboBox<>(categories);
        categoryBox.setEditable(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(14, 14, 14, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Type:"), c);
        c.gridx = 1;
        c.gridy = 0;
        form.add(typeBox, c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Amount:"), c);
        c.gridx = 1;
        c.gridy = 1;
        form.add(amountField, c);

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("Category:"), c);
        c.gridx = 1;
        c.gridy = 2;
        form.add(categoryBox, c);

        c.gridx = 0;
        c.gridy = 3;
        form.add(new JLabel("Description:"), c);
        c.gridx = 1;
        c.gridy = 3;
        form.add(descriptionField, c);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.setBackground(new Color(33, 150, 243));
        ok.setForeground(Color.WHITE);
        ok.setFocusPainted(false);
        cancel.setFocusPainted(false);
        ok.setPreferredSize(new Dimension(90, 30));
        cancel.setPreferredSize(new Dimension(90, 30));
        buttons.add(ok);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(ok);

        ok.addActionListener(e -> {
            String amt = amountField.getText().trim();
            String category = getCategory();

            if (amt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter amount.", "Input error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double val;
            try {
                val = Double.parseDouble(amt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Amount must be a number.", "Input error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (val <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive.", "Input error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (category == null || category.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Category cannot be empty.", "Input error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            confirmed = true;
            setVisible(false);
        });

        cancel.addActionListener(e -> {
            confirmed = false;
            setVisible(false);
        });

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public TransactionType getSelectedType() {
        return (TransactionType) typeBox.getSelectedItem();
    }

    public double getAmount() {
        return Double.parseDouble(amountField.getText().trim());
    }

    public String getCategory() {
        Object sel = categoryBox.getEditor().getItem();
        if (sel != null)
            return sel.toString().trim();
        return "";
    }

    public String getDescription() {
        return descriptionField.getText().trim();
    }
}
