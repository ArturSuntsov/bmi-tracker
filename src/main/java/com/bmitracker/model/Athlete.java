package com.bmitracker.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Athlete extends Person {
    public Athlete(String name, double weightKg, double heightCm) {
        super(name, weightKg, heightCm);
    }

    @JsonCreator
    public Athlete(
            @JsonProperty("name") String name,
            @JsonProperty("history") List<BmiMeasurement> history
    ) {
        super(name, history);
    }

    @Override
    public BmiCategory determineCategory(double bmi) {
        if (bmi < 18.5) {
            return BmiCategory.UNDERWEIGHT;
        }
        if (bmi < 27.5) {
            return BmiCategory.NORMAL;
        }
        if (bmi < 32.0) {
            return BmiCategory.OVERWEIGHT;
        }
        return BmiCategory.OBESE;
    }
}