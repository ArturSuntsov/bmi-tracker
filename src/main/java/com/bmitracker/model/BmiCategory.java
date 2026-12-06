package com.bmitracker.model;

public enum BmiCategory {
    UNDERWEIGHT("Недостаток веса", 1),
    NORMAL("Норма", 0),
    OVERWEIGHT("Избыточный вес", 1),
    OBESE("Ожирение", 2);

    private final String description;
    private final int riskLevel;

    BmiCategory(String description, int riskLevel) {
        this.description = description;
        this.riskLevel = riskLevel;
    }

    public String getDescription() {
        return description;
    }

    public int getRiskLevel() {
        return riskLevel;
    }
}