package com.parkease.config;

import com.parkease.controller.dto.BookingRequest;
import com.parkease.controller.dto.PriceQuote;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import com.parkease.model.Reservation;
import com.parkease.model.ReservationStatus;
import com.parkease.patterns.facade.BookingFacade;
import com.parkease.repository.ReservationRepository;
import com.parkease.service.ParkingSpotService;
import com.parkease.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Loads sample data at start-up. It uses the SAME code paths as the website:
 * spots are made by the Factory Method creators, bookings go through the BookingFacade.
 */
@Component
public class SampleDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final ParkingSpotService spotService;
    private final BookingFacade bookingFacade;
    private final PricingService pricingService;
    private final ReservationRepository reservationRepository;

    public SampleDataInitializer(ParkingSpotService spotService, BookingFacade bookingFacade,
                                 PricingService pricingService, ReservationRepository reservationRepository) {
        this.spotService = spotService;
        this.bookingFacade = bookingFacade;
        this.pricingService = pricingService;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Loading ParkEase sample data ...");

        // 12 spots: 5 Regular, 3 VIP, 2 EV, 2 Accessible
        ParkingSpot a01 = spotService.createSpot(ParkingType.REGULAR, "A01", null);
        ParkingSpot a02 = spotService.createSpot(ParkingType.REGULAR, "A02", null);
        spotService.createSpot(ParkingType.REGULAR, "A03", null);
        ParkingSpot b01 = spotService.createSpot(ParkingType.REGULAR, "B01", null);
        spotService.createSpot(ParkingType.REGULAR, "B02", null);
        spotService.createSpot(ParkingType.ACCESSIBLE, "B03", null);
        ParkingSpot c01 = spotService.createSpot(ParkingType.VIP, "C01", null);
        ParkingSpot c02 = spotService.createSpot(ParkingType.VIP, "C02", null);
        spotService.createSpot(ParkingType.VIP, "C03", null);
        ParkingSpot d01 = spotService.createSpot(ParkingType.EV, "D01", null);
        ParkingSpot d02 = spotService.createSpot(ParkingType.EV, "D02", null);
        spotService.createSpot(ParkingType.ACCESSIBLE, "D03", null);

        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        // Past reservations (history) - stored directly because they already happened.
        addHistory("Demo Customer", c01, now.minusDays(3).withHour(10).withMinute(0), 3, ReservationStatus.COMPLETED);
        addHistory("Demo Customer", a01, now.minusDays(1).withHour(18).withMinute(0), 2, ReservationStatus.CANCELLED);
        addHistory("Noura Al-Harbi", d01, now.minusDays(2).withHour(9).withMinute(30), 2, ReservationStatus.COMPLETED);
        addHistory("Omar Al-Zahrani", a02, now.minusDays(1).withHour(19).withMinute(0), 1, ReservationStatus.COMPLETED);

        // Current reservations - made through the facade, exactly like the website does.
        bookingFacade.bookSpot(new BookingRequest(a02.getId(), 2, now.plusMinutes(30)), DemoCustomer.NAME);
        bookingFacade.bookSpot(new BookingRequest(c02.getId(), 3, now.plusHours(1)), "Faisal Al-Qahtani");
        Reservation parked = bookingFacade.bookSpot(new BookingRequest(b01.getId(), 4, now), "Lama Al-Otaibi");
        bookingFacade.confirmArrival(parked.getId());   // B01 becomes Occupied

        // One spot under maintenance
        spotService.startMaintenance(d02.getId());

        log.info("Sample data ready: 12 spots, {} reservations. Open http://localhost:5173",
                reservationRepository.findAll().size());
    }

    private void addHistory(String customer, ParkingSpot spot, LocalDateTime start, int hours, ReservationStatus status) {
        PriceQuote quote = pricingService.quote(spot, hours, start);
        Reservation r = new Reservation(customer, spot, start, hours, quote.totalPrice(), quote.peakHour(),
                quote.strategyName(), start.minusHours(2));
        r.setStatus(status);
        reservationRepository.save(r);
    }
}
