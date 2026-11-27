package com.parkease.service;

import com.parkease.controller.dto.PriceQuote;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import com.parkease.patterns.strategy.EVPricingStrategy;
import com.parkease.patterns.strategy.PeakHourPricingStrategy;
import com.parkease.patterns.strategy.PriceCalculator;
import com.parkease.patterns.strategy.PricingStrategy;
import com.parkease.patterns.strategy.RegularPricingStrategy;
import com.parkease.patterns.strategy.VIPPricingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * STRATEGY PATTERN - the Client.
 * Chooses which PricingStrategy to give the PriceCalculator (the context).
 * There is no big if/else of price formulas: each formula lives in its own strategy class.
 */
@Service
public class PricingService {

    private static final Logger log = LoggerFactory.getLogger(PricingService.class);
    public static final int PEAK_START_HOUR = 17; // 5 PM
    public static final int PEAK_END_HOUR = 21;   // 9 PM (exclusive)

    private final Map<ParkingType, PricingStrategy> strategyByType = new EnumMap<>(ParkingType.class);

    public PricingService() {
        RegularPricingStrategy regular = new RegularPricingStrategy();
        strategyByType.put(ParkingType.REGULAR, regular);
        strategyByType.put(ParkingType.ACCESSIBLE, regular);   // same rule, reused
        strategyByType.put(ParkingType.VIP, new VIPPricingStrategy());
        strategyByType.put(ParkingType.EV, new EVPricingStrategy());
    }

    public PriceQuote quote(ParkingSpot spot, int hours, LocalDateTime startTime) {
        PricingStrategy baseStrategy = strategyByType.get(spot.getType());
        PriceCalculator calculator = new PriceCalculator(baseStrategy);
        double baseAmount = calculator.calculate(spot.getHourlyPrice(), hours);

        boolean peak = isPeakHour(startTime);
        if (peak) {
            // Swap the strategy at runtime - the PeakHour strategy wraps the base one.
            calculator.setStrategy(new PeakHourPricingStrategy(baseStrategy));
        }
        double total = calculator.calculate(spot.getHourlyPrice(), hours);
        PricingStrategy used = calculator.getStrategy();

        log.info("Price for spot {} ({}h): {} SAR using {}", spot.getSpotNumber(), hours, round(total), used.getName());
        return new PriceQuote(spot.getId(), spot.getSpotNumber(), spot.getType().getLabel(),
                spot.getHourlyPrice(), hours, startTime, startTime.plusHours(hours), peak,
                round(baseAmount), round(total - baseAmount), round(total),
                used.getName(), used.getDescription());
    }

    /** Peak hours: bookings that START between 5 PM and 9 PM. */
    public boolean isPeakHour(LocalDateTime startTime) {
        int hour = startTime.getHour();
        return hour >= PEAK_START_HOUR && hour < PEAK_END_HOUR;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
