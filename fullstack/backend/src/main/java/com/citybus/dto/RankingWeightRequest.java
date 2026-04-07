package com.citybus.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

public class RankingWeightRequest {
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private double frequencyWeight;
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private double popularityWeight;

    public double getFrequencyWeight() {
        return frequencyWeight;
    }

    public void setFrequencyWeight(double frequencyWeight) {
        this.frequencyWeight = frequencyWeight;
    }

    public double getPopularityWeight() {
        return popularityWeight;
    }

    public void setPopularityWeight(double popularityWeight) {
        this.popularityWeight = popularityWeight;
    }
}
