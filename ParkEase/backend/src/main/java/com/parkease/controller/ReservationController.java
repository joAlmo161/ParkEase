package com.parkease.controller;

import com.parkease.config.DemoCustomer;
import com.parkease.controller.dto.BookingRequest;
import com.parkease.controller.dto.PriceQuote;
import com.parkease.model.Reservation;
import com.parkease.patterns.facade.BookingFacade;
import com.parkease.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Reservation endpoints. Notice how thin this controller is:
 * every booking operation is ONE call to the BookingFacade.
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final BookingFacade bookingFacade;
    private final ReservationRepository reservationRepository;

    public ReservationController(BookingFacade bookingFacade, ReservationRepository reservationRepository) {
        this.bookingFacade = bookingFacade;
        this.reservationRepository = reservationRepository;
    }

    /** GET /api/reservations?scope=mine  -> only the demo customer's reservations; otherwise all. */
    @GetMapping
    public List<Reservation> getReservations(@RequestParam(required = false) String scope) {
        List<Reservation> all = reservationRepository.findAll();
        if ("mine".equalsIgnoreCase(scope)) {
            return all.stream().filter(r -> DemoCustomer.NAME.equals(r.getCustomerName())).toList();
        }
        return all;
    }

    /** Price preview - the customer sees this before confirming. */
    @PostMapping("/quote")
    public PriceQuote quote(@RequestBody BookingRequest request) {
        return bookingFacade.quote(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation book(@RequestBody BookingRequest request) {
        return bookingFacade.bookSpot(request, DemoCustomer.NAME);
    }

    @PostMapping("/{id}/cancel")
    public Reservation cancel(@PathVariable Long id) {
        return bookingFacade.cancelReservation(id);
    }

    @PostMapping("/{id}/check-in")
    public Reservation checkIn(@PathVariable Long id) {
        return bookingFacade.confirmArrival(id);
    }

    @PostMapping("/{id}/complete")
    public Reservation complete(@PathVariable Long id) {
        return bookingFacade.completeReservation(id);
    }
}
