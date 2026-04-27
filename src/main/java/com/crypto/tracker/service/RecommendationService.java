package com.crypto.tracker.service;

import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    public String getRecommendation(double currentPrice, double predictedPrice) {
        if (currentPrice <= 0)
            return "SELL";

        double changePercent = (predictedPrice - currentPrice) / currentPrice;

        // Threshold of 0.5% for more sensitive recommendations
        if (changePercent > 0.005) {
            return "BUY";
        } else if (changePercent < -0.005) {
            return "SELL";
        } else {
            return "HOLD";
        }
    }
}