package com.parkease.patterns.facade;

import com.parkease.controller.dto.BookingRequest;
import com.parkease.controller.dto.PriceQuote;
import com.parkease.exception.NotFoundException;
import com.parkease.model.ParkingSpot;
import com.parkease.model.Reservation;
import com.parkease.model.ReservationStatus;
import com.parkease.repository.ReservationRepository;
import com.parkease.service.BookingValidator;
import com.parkease.service.NotificationService;
import com.parkease.service.ParkingSpotService;
import com.parkease.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * FACADE PATTERN - one simple door onto the booking subsystem.
 *
 * Booking a spot needs six steps across five classes (validator, spot service,
 * pricing, reservation storage, notifications) plus the spot's State object.
 * The controller makes ONE call - bookSpot(...) - and this facade does the rest
 * in the correct order.
 *
 * The subsystem classes are still public: other code (e.g. admin maintenance)
 * may use them directly. A facade simplifies; it does not hide.
 */
@Service
public class BookingFacade {

    private static final Logger log = LoggerFactory.getLogger(BookingFacade.class);

    private final BookingValidator validator;
    private final ParkingSpotService spotService;
    private final PricingService pricingService;
    private final ReservationRepository reservationRepository;
    private final NotificationService notificationService;

    public BookingFacade(BookingValidator validator, ParkingSpotService spotService,
                         PricingService pricingService, ReservationRepository reservationRepository,
                         NotificationService notificationService) {
        this.validator = validator;
        this.spotService = spotService;
        this.pricingService = pricingService;
        this.reservationRepository = reservationRepository;
        this.notificationService = notificationService;
    }

    /** Price preview shown to the customer before they confirm. Nothing is changed. */
    public PriceQuote quote(BookingRequest request) {
        validator.validate(request);
        ParkingSpot spot = spotService.getSpot(request.spotId());
        return pricingService.quote(spot, request.hours(), request.startTime());
    }

    /** The main facade operation: book a parking spot. */
    public synchronized Reservation bookSpot(BookingRequest request, String customerName) {
        log.info("BookingFacade: booking request from {} for spot id {}", customerName, request == null ? null : request.spotId());

        // 1. Validate the booking request
        validator.validate(request);
        log.info("  step 1/6 - request validated");

        // 2. Find the spot and check it is available
        ParkingSpot spot = spotService.getSpot(request.spotId());
        log.info("  step 2/6 - spot {} found, current status {}", spot.getSpotNumber(), spot.getStatus());

        // 3. Calculate the price (Strategy pattern)
        PriceQuote quote = pricingService.quote(spot, request.hours(), request.startTime());
        log.info("  step 3/6 - price calculated: {} SAR", quote.totalPrice());

        // 4. Update the spot status (State pattern). The current state decides:
        //    AvailableState allows it, every other state throws a clear error,
        //    so an unavailable spot can never be booked.
        //    The status change automatically notifies the observers (Observer pattern).
        spot.reserve();
        log.info("  step 4/6 - spot {} is now {}", spot.getSpotNumber(), spot.getStatus());

        // 5. Create the reservation
        Reservation reservation = reservationRepository.save(new Reservation(customerName, spot,
                request.startTime(), request.hours(), quote.totalPrice(), quote.peakHour(),
                quote.strategyName(), LocalDateTime.now()));
        log.info("  step 5/6 - reservation {} created", reservation.getCode());

        // 6. Send the booking confirmation
        notificationService.send("Booking confirmed - " + reservation.getCode(),
                customerName + " booked spot " + spot.getSpotNumber() + " for " + request.hours()
                        + " h. Total: " + quote.totalPrice() + " SAR.", "BOOKING");
        log.info("  step 6/6 - confirmation sent");
        return reservation;
    }

    /** Customer cancels a reservation before arriving: Reserved -> Available. */
    public synchronized Reservation cancelReservation(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        reservation.requireStatus(ReservationStatus.ACTIVE, "cancelled");

        ParkingSpot spot = spotService.getSpot(reservation.getSpotId());
        spot.cancelReservation();                                   // State decides
        reservation.setStatus(ReservationStatus.CANCELLED);

        notificationService.send("Reservation cancelled - " + reservation.getCode(),
                "Spot " + spot.getSpotNumber() + " was released.", "BOOKING");
        return reservation;
    }

    /** Admin confirms the driver arrived: Reserved -> Occupied. */
    public synchronized Reservation confirmArrival(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        reservation.requireStatus(ReservationStatus.ACTIVE, "checked in");

        ParkingSpot spot = spotService.getSpot(reservation.getSpotId());
        spot.confirmArrival();                                      // State decides
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        return reservation;
    }

    /** Admin marks the parking as finished: Occupied -> Available. */
    public synchronized Reservation completeReservation(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        reservation.requireStatus(ReservationStatus.CHECKED_IN, "completed");

        ParkingSpot spot = spotService.getSpot(reservation.getSpotId());
        spot.completeParking();                                     // State decides
        reservation.setStatus(ReservationStatus.COMPLETED);

        notificationService.send("Parking completed - " + reservation.getCode(),
                "Spot " + spot.getSpotNumber() + " is free again. Charged " + reservation.getTotalPrice() + " SAR.",
                "BOOKING");
        return reservation;
    }

    /** Same as confirmArrival, but started from the spot (admin "Change status" menu). */
    public synchronized ParkingSpot confirmArrivalForSpot(Long spotId) {
        ParkingSpot spot = spotService.getSpot(spotId);
        reservationRepository.findBySpotAndStatus(spotId, ReservationStatus.ACTIVE)
                .ifPresentOrElse(r -> confirmArrival(r.getId()), spot::confirmArrival);
        return spot;
    }

    /** Same as completeReservation, but started from the spot (admin "Change status" menu). */
    public synchronized ParkingSpot completeParkingForSpot(Long spotId) {
        ParkingSpot spot = spotService.getSpot(spotId);
        reservationRepository.findBySpotAndStatus(spotId, ReservationStatus.CHECKED_IN)
                .ifPresentOrElse(r -> completeReservation(r.getId()), spot::completeParking);
        return spot;
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation R-" + id + " was not found."));
    }
}
