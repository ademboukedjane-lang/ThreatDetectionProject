package threatdetector;

import javax.swing.SwingUtilities;
import threatdetector.ui.MainWindow;
import threatdetector.service.ScanCoordinator;
import threatdetector.service.ThreatAnalyze;
import threatdetector.service.RuleBasedAnalyzer;

public class main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            
            int workerCount = 4;
            ThreatAnalyze analyzer = new RuleBasedAnalyzer();
            
            // Coordinator
            ScanCoordinator coordinator = new ScanCoordinator(analyzer,workerCount);
            
            
            MainWindow window = new MainWindow(coordinator, workerCount);
            window.setVisible(true);
            
        });
    }
}