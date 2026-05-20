package financemanager.ui;

import financemanager.core.FinanceManager;
import financemanager.model.Transaction;
import financemanager.model.TransactionType;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// JFreeChart imports
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

/**
 * ExpenseAnalyticsDialog shows a pie chart of expense categories using
 * JFreeChart.
 *
 * Behavior:
 * - Reads transactions via FinanceManager
 * - Ignores income transactions
 * - Groups expenses by category into a predefined set
 * - Shows percentages and category labels
 * - Shows a friendly message when no expense data exists
 */
public class ExpenseAnalyticsDialog extends JDialog {
    private final FinanceManager manager;

    public ExpenseAnalyticsDialog(Frame owner, FinanceManager manager) {
        super(owner, "Expense Analytics", true);
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(Color.WHITE);

        // Build dataset from real transactions
        DefaultPieDataset dataset = buildDataset();

        // If no expense data, show message and return
        if (dataset.getItemCount() == 0) {
            JOptionPane.showMessageDialog(owner, "No expense data available", "Expense Analytics",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }

        // Create and style chart
        JFreeChart chart = createChart(dataset);

        ChartPanel cp = new ChartPanel(chart);
        cp.setPreferredSize(new Dimension(720, 460));
        cp.setBackground(Color.WHITE);
        add(cp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton close = new JButton("Close");
        close.addActionListener(e -> setVisible(false));
        bottom.add(close);
        add(bottom, BorderLayout.SOUTH);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // Create a pie chart and apply clean styling
    private JFreeChart createChart(DefaultPieDataset dataset) {
        JFreeChart chart = ChartFactory.createPieChart("Expense Analytics", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {2}", new DecimalFormat("#,##0.00"),
                new DecimalFormat("0.00%")));

        // Clean color palette for categories
        applySectionColors(plot);

        return chart;
    }

    // Build dataset by grouping expense transactions into categories
    private DefaultPieDataset buildDataset() {
        String[] categories = { "Food", "Travel", "Shopping", "Bills", "Entertainment", "Health",
                "Education", "Investment", "Other" };

        Map<String, Double> map = new HashMap<>();
        for (String c : categories)
            map.put(c, 0.0);

        List<Transaction> all = manager.getAllTransactions();
        for (Transaction t : all) {
            if (t.getType() != TransactionType.EXPENSE)
                continue;
            String cat = t.getCategory();
            if (cat == null || cat.trim().isEmpty())
                cat = "Other";
            boolean matched = false;
            for (String k : categories) {
                if (k.equalsIgnoreCase(cat.trim())) {
                    map.put(k, map.get(k) + t.getAmount());
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                map.put("Other", map.get("Other") + t.getAmount());
            }
        }

        DefaultPieDataset ds = new DefaultPieDataset();
        for (String k : categories) {
            double v = map.getOrDefault(k, 0.0);
            if (v > 0.0)
                ds.setValue(k, v);
        }
        return ds;
    }

    // Apply a pleasant color for each common category; fall back to a gray for
    // others
    private void applySectionColors(PiePlot plot) {
        Color[] palette = { new Color(66, 133, 244), // Food - blue
                new Color(219, 68, 55), // Travel - red
                new Color(244, 180, 0), // Shopping - amber
                new Color(52, 168, 83), // Bills - green
                new Color(153, 102, 204), // Entertainment - purple
                new Color(255, 123, 0), // Health - orange
                new Color(0, 150, 136), // Education - teal
                new Color(124, 77, 255), // Investment - indigo
                new Color(189, 189, 189) // Other - gray
        };

        String[] categories = { "Food", "Travel", "Shopping", "Bills", "Entertainment", "Health", "Education",
                "Investment", "Other" };

        for (int i = 0; i < categories.length; i++) {
            try {
                plot.setSectionPaint(categories[i], palette[i]);
            } catch (Exception ignored) {
            }
        }
    }
}
