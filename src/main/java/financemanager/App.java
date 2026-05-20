package financemanager;

import financemanager.core.FinanceManager;
import financemanager.ui.FinanceManagerGUI;

import java.nio.file.Paths;
import javax.swing.SwingUtilities;

/**
 * Small console demo to show the core logic working.
 * This is not the Swing GUI yet — just a simple starter app.
 */
public class App {
    public static void main(String[] args) {
        try {
            FinanceManager mgr = new FinanceManager(Paths.get("data/transactions.csv"));
            SwingUtilities.invokeLater(() -> new FinanceManagerGUI(mgr));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
