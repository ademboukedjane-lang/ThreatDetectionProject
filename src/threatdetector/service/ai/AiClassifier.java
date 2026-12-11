package threatdetector.service.ai;

import threatdetector.model.ScanItem;

/**
 * Secondary assessment using an AI model. Implementations must NEVER throw:
 * on any problem they return {@link AiAssessment#unavailable(String)}.
 */
public interface AiClassifier {
    AiAssessment assess(ScanItem item);
}
