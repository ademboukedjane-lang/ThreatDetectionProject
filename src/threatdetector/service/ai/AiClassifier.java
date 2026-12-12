package threatdetector.service.ai;

import threatdetector.model.ScanItem;


public interface AiClassifier {
    AiAssessment assess(ScanItem item);
}
