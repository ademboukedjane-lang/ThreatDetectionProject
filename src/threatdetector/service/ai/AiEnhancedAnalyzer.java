package threatdetector.service.ai;

import java.util.ArrayList;
import java.util.List;

import threatdetector.model.ScanItem;
import threatdetector.model.ScanResult;
import threatdetector.model.ScanStatus;
import threatdetector.service.ThreatAnalyze;

/**
 * Decorator: runs the primary analyzer (rules), then asks the AI for a SECONDARY opinion.
 * The primary risk level is never changed by the AI; the AI only adds an explanation line.
 * If the AI fails, the result is returned exactly as the primary analyzer produced it
 * (plus a note saying the AI was unavailable).
 */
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
            return base;   // nothing to second-guess
        }

        AiAssessment second;
        try {
            second = ai.assess(item);
        } catch (RuntimeException e) {          // defensive: classifier must not throw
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
