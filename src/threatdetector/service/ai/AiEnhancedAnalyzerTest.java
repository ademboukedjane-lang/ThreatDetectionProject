package threatdetector.service.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import threatdetector.model.InputType;
import threatdetector.model.RiskLevel;
import threatdetector.model.ScanItem;
import threatdetector.model.ScanResult;
import threatdetector.model.ScanStatus;
import threatdetector.service.RuleBasedAnalyzer;

class AiEnhancedAnalyzerTest {

    private static final ScanItem PHISH =
            new ScanItem(1, InputType.URL, "http://192.168.0.1/login@paypal.com");

    @Test
    void aiIsOnlyASecondOpinion_levelComesFromRules() {
        RiskLevel rules = new RuleBasedAnalyzer().analyze(PHISH).getLevel();

        AiClassifier saysLow = item -> new AiAssessment(AiVerdict.LOW, "looks fine");
        ScanResult r = new AiEnhancedAnalyzer(new RuleBasedAnalyzer(), saysLow).analyze(PHISH);

        assertEquals(rules, r.getLevel());                       // unchanged by AI
        assertEquals(AiVerdict.LOW, r.getAi().getVerdict());
        assertTrue(r.getReasons().stream().anyMatch(s -> s.startsWith("AI second opinion: LOW")));
    }

    @Test
    void aiFailureDoesNotBreakTheScan() {
        AiClassifier broken = item -> { throw new IllegalStateException("boom"); };
        ScanResult r = new AiEnhancedAnalyzer(new RuleBasedAnalyzer(), broken).analyze(PHISH);

        assertEquals(ScanStatus.DONE, r.getStatus());
        assertFalse(r.getAi().isAvailable());
    }

    @Test
    void unreachableServerGivesUnavailable_neverSafe() {
        AiConfig cfg = new AiConfig(true, "http://127.0.0.1:1/v1/chat/completions", "m", "", 1000);
        AiAssessment a = new LlmClassifier(cfg).assess(PHISH);

        assertEquals(AiVerdict.UNAVAILABLE, a.getVerdict());
    }

    @Test
    void parsesModelAnswer() {
        AiAssessment a = LlmClassifier.parse("VERDICT: HIGH\nEXPLANATION: IP host and fake login.");
        assertEquals(AiVerdict.HIGH, a.getVerdict());
        assertEquals("IP host and fake login.", a.getExplanation());

        assertEquals(AiVerdict.UNAVAILABLE, LlmClassifier.parse("I think it is bad").getVerdict());
    }
}
