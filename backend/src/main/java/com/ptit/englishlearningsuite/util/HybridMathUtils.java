package com.ptit.englishlearningsuite.util;

public class HybridMathUtils {
    private static final int K_FACTOR = 32;
    public static int calculateNewElo(int currentRating, int opponentRating, double actualScore) {
        double expectedScore = calculateExpectedScore(currentRating, opponentRating);
        
        double newRating = currentRating + K_FACTOR * (actualScore - expectedScore);
        
        return Math.max(0, (int) Math.round(newRating));
    }

    public static double calculateExpectedScore(int currentRating, int opponentRating) {
        double ratingDiff = opponentRating - currentRating;
        double exponent = ratingDiff / 400.0;
        double denominator = 1.0 + Math.pow(10, exponent);
        
        return 1.0 / denominator;
    }
    
    public static double calculateCosineSimilarity(double[] vectorA, double[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException(
                String.format("Vectors must have same length. A: %d, B: %d", 
                    vectorA.length, vectorB.length)
            );
        }
        
        double dotProduct = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
        }
        
        double normA = 0.0;
        for (double value : vectorA) {
            normA += value * value;
        }
        normA = Math.sqrt(normA);
        
        double normB = 0.0;
        for (double value : vectorB) {
            normB += value * value;
        }
        normB = Math.sqrt(normB);
        
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        
        double cosineSimilarity = dotProduct / (normA * normB);
        
        return Math.max(-1.0, Math.min(1.0, cosineSimilarity));
    }
    
    public static double[] normalizeVector(double[] vector) {
        double norm = 0.0;
        for (double value : vector) {
            norm += value * value;
        }
        norm = Math.sqrt(norm);
        
        if (norm == 0.0) {
            return new double[vector.length];
        }
        
        double[] normalized = new double[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalized[i] = vector[i] / norm;
        }
        
        return normalized;
    }
}

