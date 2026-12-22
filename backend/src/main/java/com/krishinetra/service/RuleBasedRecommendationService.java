package com.krishinetra.service;

import com.krishinetra.model.Detection;
import com.krishinetra.model.Recommendation;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule-based recommendation generator.
 * Uses model output (label/confidence) but does NOT fabricate AI predictions.
 */
@Service
public class RuleBasedRecommendationService implements RecommendationService {

    @Override
    public List<Recommendation> generateRecommendations(Detection detection) {
        List<Recommendation> list = new ArrayList<>();
        String disease = safeLower(detection.getDiseaseName());
        String label = safeLower(detection.getPredictedLabel());
        double conf = detection.getConfidence();

        // Generic confidence note
        if (conf > 0 && conf < 0.7) {
            list.add(new Recommendation(
                    "Low confidence result",
                    "ಕಡಿಮೆ ವಿಶ್ವಾಸದ ಫಲಿತಾಂಶ",
                    "The model confidence is below 70%. Consider taking a clearer photo in good light and consulting a local agriculture expert.",
                    "ಮಾದರಿ ವಿಶ್ವಾಸ 70% ಕ್ಕಿಂತ ಕಡಿಮೆ ಇದೆ. ಉತ್ತಮ ಬೆಳಕಿನಲ್ಲಿ ಸ್ಪಷ್ಟ ಫೋಟೋ ತೆಗೆದು ಸ್ಥಳೀಯ ಕೃಷಿ ತಜ್ಞರನ್ನು ಸಂಪರ್ಕಿಸಿ.",
                    "MEDIUM"
            ));
        }

        if (disease.contains("healthy")) {
            list.add(new Recommendation(
                    "Plant appears healthy",
                    "ಸಸ್ಯ ಆರೋಗ್ಯವಾಗಿರುವಂತೆ ಕಾಣಿಸುತ್ತದೆ",
                    "No disease signs were detected by the model. Continue regular watering, balanced nutrition, and field monitoring.",
                    "ಮಾದರಿಯು ಯಾವುದೇ ರೋಗ ಚಿಹ್ನೆಗಳನ್ನು ಪತ್ತೆ ಮಾಡಿಲ್ಲ. ನಿಯಮಿತ ನೀರುಹಾಕುವುದು, ಸಮತೋಲಿತ ಪೋಷಣೆ ಮತ್ತು ಕ್ಷೇತ್ರ ಮೇಲ್ವಿಚಾರಣೆಯನ್ನು ಮುಂದುವರಿಸಿ.",
                    "INFO"
            ));
            list.add(new Recommendation(
                    "Preventive care",
                    "ತಡೆಗಟ್ಟುವ ಆರೈಕೆ",
                    "Remove weeds, maintain spacing for airflow, and inspect leaves weekly to catch issues early.",
                    "ಕಳೆಗಳನ್ನು ತೆಗೆದುಹಾಕಿ, ಗಾಳಿಯ ಸಂಚಾರಕ್ಕೆ ಅಂತರ ಕಾಯ್ದುಕೊಳ್ಳಿ, ಮತ್ತು ಸಮಸ್ಯೆಗಳನ್ನು ಬೇಗ ಕಂಡುಹಿಡಿಯಲು ವಾರಕ್ಕೊಮ್ಮೆ ಎಲೆಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.",
                    "LOW"
            ));
            return list;
        }

        // Disease-specific / general guidance
        if (disease.contains("blight")) {
            list.add(new Recommendation(
                    "Blight management",
                    "ಬ್ಲೈಟ್ ನಿರ್ವಹಣೆ",
                    "Remove and destroy infected leaves, avoid overhead irrigation, and improve air circulation. Use fungicides only as per local agri extension guidance.",
                    "ಸೋಂಕಿತ ಎಲೆಗಳನ್ನು ತೆಗೆದು ನಾಶಮಾಡಿ, ಮೇಲಿನಿಂದ ನೀರುಹಾಕುವುದನ್ನು ತಪ್ಪಿಸಿ, ಮತ್ತು ಗಾಳಿಯ ಸಂಚಾರ ಸುಧಾರಿಸಿ. ಸ್ಥಳೀಯ ಕೃಷಿ ಮಾರ್ಗದರ್ಶನದ ಪ್ರಕಾರ ಮಾತ್ರ ಶಿಲೀಂಧ್ರನಾಶಕ ಬಳಸಿ.",
                    "HIGH"
            ));
        } else if (disease.contains("rust")) {
            list.add(new Recommendation(
                    "Rust disease action",
                    "ರಸ್ಟ್ ರೋಗ ಕ್ರಮ",
                    "Remove affected leaves, avoid wetting foliage late in the day, and monitor nearby plants. Seek local advice for approved treatment.",
                    "ಬಾಧಿತ ಎಲೆಗಳನ್ನು ತೆಗೆದುಹಾಕಿ, ದಿನದ ಕೊನೆಯಲ್ಲಿ ಎಲೆಗಳಿಗೆ ನೀರು ತಾಗದಂತೆ ನೋಡಿ, ಮತ್ತು ಹತ್ತಿರದ ಸಸ್ಯಗಳನ್ನು ಗಮನಿಸಿ. ಅನುಮೋದಿತ ಚಿಕಿತ್ಸೆಗೆ ಸ್ಥಳೀಯ ಸಲಹೆ ಪಡೆಯಿರಿ.",
                    "HIGH"
            ));
        } else if (disease.contains("bacterial") || disease.contains("spot")) {
            list.add(new Recommendation(
                    "Bacterial spot management",
                    "ಬ್ಯಾಕ್ಟೀರಿಯಾ ಕಲೆ ನಿರ್ವಹಣೆ",
                    "Avoid working with wet plants, remove severely infected parts, and use clean seeds/seedlings. Follow local extension recommendations for copper-based sprays if appropriate.",
                    "ಒದ್ದೆ ಸಸ್ಯಗಳೊಂದಿಗೆ ಕೆಲಸ ಮಾಡುವುದನ್ನು ತಪ್ಪಿಸಿ, ತೀವ್ರವಾಗಿ ಸೋಂಕಿತ ಭಾಗಗಳನ್ನು ತೆಗೆದುಹಾಕಿ, ಮತ್ತು ಶುದ್ಧ ಬೀಜ/ಸಸಿ ಬಳಸಿ. ಸೂಕ್ತವಾದರೆ ತಾಮ್ರ ಆಧಾರಿತ ಸಿಂಪಡಣೆಗಾಗಿ ಸ್ಥಳೀಯ ಸಲಹೆ ಅನುಸರಿಸಿ.",
                    "HIGH"
            ));
        } else if (disease.contains("mildew")) {
            list.add(new Recommendation(
                    "Powdery mildew control",
                    "ಪೌಡರಿ ಮಿಲ್ಡ್ಯೂ ನಿಯಂತ್ರಣ",
                    "Improve sunlight and airflow, avoid excess nitrogen, and remove infected leaves. Consider recommended fungicides if spread continues.",
                    "ಸೂರ್ಯನ ಬೆಳಕು ಮತ್ತು ಗಾಳಿ ಸಂಚಾರ ಹೆಚ್ಚಿಸಿ, ಅಧಿಕ ಸಾರಜನಕ ತಪ್ಪಿಸಿ, ಸೋಂಕಿತ ಎಲೆಗಳನ್ನು ತೆಗೆದುಹಾಕಿ. ಹರಡುವಿಕೆ ಮುಂದುವರಿದರೆ ಶಿಫಾರಸು ಮಾಡಿದ ಶಿಲೀಂಧ್ರನಾಶಕವನ್ನು ಪರಿಗಣಿಸಿ.",
                    "MEDIUM"
            ));
        } else if (disease.contains("virus") || disease.contains("mosaic") || disease.contains("curl")) {
            list.add(new Recommendation(
                    "Viral disease caution",
                    "ವೈರಲ್ ರೋಗ ಎಚ್ಚರಿಕೆ",
                    "Viral diseases cannot be cured chemically. Remove infected plants to reduce spread, control insect vectors (whiteflies/aphids), and use resistant varieties next season.",
                    "ವೈರಲ್ ರೋಗಗಳನ್ನು ರಾಸಾಯನಿಕವಾಗಿ ಗುಣಪಡಿಸಲಾಗುವುದಿಲ್ಲ. ಹರಡುವಿಕೆಯನ್ನು ಕಡಿಮೆ ಮಾಡಲು ಸೋಂಕಿತ ಸಸ್ಯಗಳನ್ನು ತೆಗೆದುಹಾಕಿ, ಕೀಟ ವಾಹಕಗಳನ್ನು ನಿಯಂತ್ರಿಸಿ, ಮುಂದಿನ ಋತುವಿನಲ್ಲಿ ಪ್ರತಿರೋಧಕ ತಳಿಗಳನ್ನು ಬಳಸಿ.",
                    "HIGH"
            ));
        } else {
            list.add(new Recommendation(
                    "General disease management",
                    "ಸಾಮಾನ್ಯ ರೋಗ ನಿರ್ವಹಣೆ",
                    "Isolate affected plants, remove damaged leaves, and keep the field clean. Consult a local agriculture officer for an exact diagnosis and treatment plan.",
                    "ಬಾಧಿತ ಸಸ್ಯಗಳನ್ನು ಪ್ರತ್ಯೇಕಿಸಿ, ಹಾನಿಗೊಳಗಾದ ಎಲೆಗಳನ್ನು ತೆಗೆದುಹಾಕಿ, ಮತ್ತು ಕ್ಷೇತ್ರವನ್ನು ಸ್ವಚ್ಛವಾಗಿರಿಸಿ. ನಿಖರ ರೋಗನಿರ್ಣಯ ಮತ್ತು ಚಿಕಿತ್ಸಾ ಯೋಜನೆಗಾಗಿ ಸ್ಥಳೀಯ ಕೃಷಿ ಅಧಿಕಾರಿಯನ್ನು ಸಂಪರ್ಕಿಸಿ.",
                    "MEDIUM"
            ));
        }

        list.add(new Recommendation(
                    "Photo and record keeping",
                    "ಫೋಟೋ ಮತ್ತು ದಾಖಲೆ ಇಡುವಿಕೆ",
                    "Save this report and monitor the same plant over the next few days. If symptoms worsen, seek expert help.",
                    "ಈ ವರದಿಯನ್ನು ಉಳಿಸಿ ಮತ್ತು ಮುಂದಿನ ಕೆಲವು ದಿನಗಳಲ್ಲಿ ಅದೇ ಸಸ್ಯವನ್ನು ಗಮನಿಸಿ. ಲಕ್ಷಣಗಳು ಹೆಚ್ಚಾದರೆ ತಜ್ಞರ ಸಹಾಯ ಪಡೆಯಿರಿ.",
                    "INFO"
            ));

        // Add model label note for transparency
        list.add(new Recommendation(
                "AI result transparency",
                "AI ಫಲಿತಾಂಶ ಪಾರದರ್ಶಕತೆ",
                "Predicted label: " + (label.isEmpty() ? "N/A" : label) + ". This is an AI screening result, not a laboratory diagnosis.",
                "ಅಂದಾಜು ಲೇಬಲ್: " + (label.isEmpty() ? "ಲಭ್ಯವಿಲ್ಲ" : label) + ". ಇದು AI ತಪಾಸಣೆ ಫಲಿತಾಂಶ, ಪ್ರಯೋಗಾಲಯ ರೋಗನಿರ್ಣಯವಲ್ಲ.",
                "INFO"
        ));

        return list;
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase();
    }
}
