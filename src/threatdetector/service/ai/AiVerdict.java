package threatdetector.service.ai;

/** Risk opinion given by the AI model. UNAVAILABLE means "no opinion" (never "safe"). */
public enum AiVerdict {
    LOW, MEDIUM, HIGH, UNAVAILABLE
}
