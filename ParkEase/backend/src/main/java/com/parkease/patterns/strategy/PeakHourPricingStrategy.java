package com.parkease.patterns.strategy;

/**
 * STRATEGY PATTERN - Concrete Strategy for peak hours (5 PM - 9 PM).
 *
 * It does NOT copy any pricing rule. It asks the normal strategy for the
 * spot type (Regular / VIP / EV) for its price, then adds the 25% surcharge.
 * So the base rules live in exactly one place.
 */
public class PeakHourPricingStrategy implements PricingStrategy {

    public static final double SURCHARGE = 0.25;

    private final PricingStrategy baseStrategy;

    public PeakHourPricingStrategy(PricingStrategy baseStrategy) {
        this.baseStrategy = baseStrategy;
    }

    @Override
    public double calculatePrice(double hourlyRate, int hours) {
        return baseStrategy.calculatePrice(hourlyRate, hours) * (1 + SURCHARGE);
    }

    @Override
    public String getName() {
        return "PeakHourPricingStrategy (on " + baseStrategy.getName() + ")";
    }

    @Override
    public String getDescription() {
        return baseStrategy.getDescription() + ", +25% peak-hour surcharge";
    }
}
