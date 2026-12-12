package threatdetector.service.ai;

import java.util.ArrayList;
import java.util.List;

import threatdetector.model.ScanItem;
import threatdetector.model.ScanResult;
import threatdetector.model.ScanStatus;
import threatdetector.service.ThreatAnalyze;

public class AiEnhancedAnalyzer implements ThreatAnalyze {

    private final ThreatAnalyze primary;
    private final AiClassifier ai;

    public AiEnhancedAnalyzer(ThreatAnalyze primary, AiClassifier ai) {
        if (primary == null) throw new IllegalArgumentException("primary analyzer is null");
        this.primary = primary;
        this.ai = ai;
    }

    @Override
    public ScanResult analyze(ScanItem item) {
        ScanResult base = primary.analyze(item);

        if (ai == null || base.getStatus() != ScanStatus.DONE) {
            return base;  
        }

        AiAssessment second;
        try {
            second = ai.assess(item);
        } catch (RuntimeException e) {          
            second = AiAssessment.unavailable("error");
        }

        List<String> reasons = new ArrayList<>(base.getReasons());
        reasons.add(second.toReasonLine());

        if (second.isAvailable() && second.getVerdict().name().equals(base.getLevel().name()) == false) {
            reasons.add("(AI and rules disagree: rules say " + base.getLevel() + ")");
        }
        return new ScanResult(base.getItem(), base.getLevel(), base.getScore(), reasons,
                base.getStatus(), second);
    }
}
