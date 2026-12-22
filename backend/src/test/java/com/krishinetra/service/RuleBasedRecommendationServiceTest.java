package com.krishinetra.service;

import com.krishinetra.model.Detection;
import com.krishinetra.model.Recommendation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuleBasedRecommendationServiceTest {

    private final RecommendationService service = new RuleBasedRecommendationService();

    @Test
    void healthyPredictionProducesInfoRecommendations() {
        Detection d = new Detection();
        d.setDiseaseName("healthy");
        d.setPredictedLabel("tomato__healthy");
        d.setConfidence(0.95);

        List<Recommendation> recs = service.generateRecommendations(d);

        assertFalse(recs.isEmpty());
        assertTrue(recs.stream().anyMatch(r -> r.getSeverity().equals("INFO")));
        assertTrue(recs.stream().anyMatch(r -> r.getTitleEn().contains("healthy")));
    }

    @Test
    void lowConfidenceAddsWarning() {
        Detection d = new Detection();
        d.setDiseaseName("early_blight");
        d.setPredictedLabel("tomato__early_blight");
        d.setConfidence(0.55);

        List<Recommendation> recs = service.generateRecommendations(d);

        assertTrue(recs.stream().anyMatch(r -> r.getTitleEn().equals("Low confidence result")));
        assertTrue(recs.stream().anyMatch(r -> r.getDescriptionEn().contains("not a laboratory diagnosis") || r.getTitleEn().contains("transparency")));
    }
}
