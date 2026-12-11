package threatdetector.service.ai;

/** Secondary (second-opinion) result produced by the AI model. */
public final class AiAssessment {

    private final AiVerdict verdict;
    private final String explanation;

    public AiAssessment(AiVerdict verdict, String explanation) {
        this.verdict = verdict == null ? AiVerdict.UNAVAILABLE : verdict;
        this.explanation = explanation == null ? "" : explanation.trim();
    }

    public static AiAssessment unavailable(String why) {
        return new AiAssessment(AiVerdict.UNAVAILABLE, why);
    }

    public boolean isAvailable() { return verdict != AiVerdict.UNAVAILABLE; }
    public AiVerdict getVerdict() { return verdict; }
    public String getExplanation() { return explanation; }

    /** One line shown in the "Reasons" column. */
    public String toReasonLine() {
        if (!isAvailable()) {
            return "AI second opinion: unavailable (" + explanation + ")";
        }
        return "AI second opinion: " + verdict + (explanation.isEmpty() ? "" : " - " + explanation);
    }

    @Override
    public String toString() {
        return "AiAssessment{" + verdict + ", " + explanation + "}";
    }
}
