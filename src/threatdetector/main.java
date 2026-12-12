package threatdetector;

import javax.swing.SwingUtilities;

import threatdetector.ui.MainWindow;
import threatdetector.service.ScanCoordinator;
import threatdetector.service.ThreatAnalyze;
import threatdetector.service.RuleBasedAnalyzer;
import threatdetector.service.ai.AiConfig;
import threatdetector.service.ai.AiEnhancedAnalyzer;
import threatdetector.service.ai.LlmClassifier;

public class main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            int workerCount = 4;

            ThreatAnalyze rules = new RuleBasedAnalyzer();

            ThreatAnalyze analyzer = new AiEnhancedAnalyzer(
                rules,
                new LlmClassifier(AiConfig.fromEnvironment())
            );

            ScanCoordinator coordinator =
                new ScanCoordinator(analyzer, workerCount);

            MainWindow window =
                new MainWindow(coordinator, workerCount);

            window.setVisible(true);
        });
    }
}