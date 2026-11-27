package com.parkease.patterns.strategy;

/**
 * STRATEGY PATTERN - the Context.
 * It HAS-A PricingStrategy and delegates the calculation to it.
 * The strategy can be swapped at runtime with setStrategy(...).
 */
public class PriceCalculator {

    private PricingStrategy strategy;

    public PriceCalculator(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public PricingStrategy getStrategy() {
        return strategy;
    }

    public double calculate(double hourlyRate, int hours) {
        return strategy.calculatePrice(hourlyRate, hours);
    }
}
