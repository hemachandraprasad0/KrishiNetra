package com.krishinetra.service;

import com.krishinetra.model.Detection;
import com.krishinetra.model.Recommendation;
import java.util.List;

/**
 * Service interface (OOP II: interface + polymorphism).
 */
public interface RecommendationService {
    List<Recommendation> generateRecommendations(Detection detection);
}
