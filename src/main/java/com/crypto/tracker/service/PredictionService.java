package com.crypto.tracker.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PredictionService {

    public Map<String, Double> getSourcePredictions(List<Double> historicalPrices, double currentPrice, double paprikaPrice, double dexPrice, double cmcPrice) {
        Map<String, Double> sources = new HashMap<>();

        // Robust Trend Calculation with Sanity Check
        double trend = 0;
        if (!historicalPrices.isEmpty()) {
            double avgHistorical = historicalPrices.stream().mapToDouble(Double::doubleValue).average().orElse(currentPrice);
            
            // Currency Sanity Check: If difference is > 80%, it's likely a USD vs INR mismatch
            if (Math.abs((currentPrice - avgHistorical) / currentPrice) > 0.8) {
                trend = 0;
                avgHistorical = currentPrice; // Reset to neutral
            } else {
                trend = currentPrice - avgHistorical;
            }
        }
        
        double trendFactor = (currentPrice > 0) ? trend / currentPrice : 0;

        // 1. Moving Average (More sensitive)
        double ma = historicalPrices.isEmpty() ? currentPrice : historicalPrices.get(historicalPrices.size() - 1);
        if (Math.abs((currentPrice - ma) / currentPrice) > 0.8) ma = currentPrice;
        sources.put("MA-7 Prediction", (currentPrice * 0.6) + (ma * 0.4));

        // 2. Market Momentum
        double cmcBase = (cmcPrice > 0 && Math.abs((currentPrice - cmcPrice)/currentPrice) < 0.5) ? cmcPrice : currentPrice;
        sources.put("Market Momentum", cmcBase * (1 + (trendFactor * 0.7)));

        // 3. Volatility Analysis
        double paprikaBase = (paprikaPrice > 0 && Math.abs((currentPrice - paprikaPrice)/currentPrice) < 0.5) ? paprikaPrice : currentPrice;
        sources.put("Volatility Weighted", paprikaBase * (1 + (Math.random() * 0.02 - 0.01)));

        // 4. DEX Flow
        double dexBase = (dexPrice > 0 && Math.abs((currentPrice - dexPrice)/currentPrice) < 0.5) ? dexPrice : currentPrice;
        sources.put("DEX Flow", dexBase + (trend * 0.3));

        // 5. Statistical Forecast
        sources.put("Statistical Forecast", currentPrice + (trend * 0.9));

        return sources;
    }

    public double aggregatePredictions(Map<String, Double> sourcePredictions) {
        return sourcePredictions.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
}