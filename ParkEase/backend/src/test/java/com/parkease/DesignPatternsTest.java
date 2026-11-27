package com.parkease;

import com.parkease.controller.dto.BookingRequest;
import com.parkease.controller.dto.PriceQuote;
import com.parkease.exception.InvalidRequestException;
import com.parkease.exception.InvalidStateTransitionException;
import com.parkease.model.*;
import com.parkease.patterns.facade.BookingFacade;
import com.parkease.patterns.factory.EvSpotCreator;
import com.parkease.patterns.factory.ParkingSpotCreator;
import com.parkease.patterns.factory.VipSpotCreator;
import com.parkease.patterns.observer.SpotObserver;
import com.parkease.patterns.strategy.PeakHourPricingStrategy;
import com.parkease.patterns.strategy.PriceCalculator;
import com.parkease.patterns.strategy.RegularPricingStrategy;
import com.parkease.patterns.strategy.VIPPricingStrategy;
import com.parkease.repository.ReservationRepository;
import com.parkease.service.ParkingSpotService;
import com.parkease.service.PricingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * One test group per design pattern. Run with:  ./mvnw test
 */
@SpringBootTest
class DesignPatternsTest {

    @Autowired ParkingSpotService spotService;
    @Autowired BookingFacade bookingFacade;
    @Autowired PricingService pricingService;
    @Autowired ReservationRepository reservationRepository;

    // ---------------- Factory Method ----------------

    @Test
    void factoryMethod_concreteCreatorsBuildTheRightProduct() {
        ParkingSpotCreator vipCreator = new VipSpotCreator();
        ParkingSpot vip = vipCreator.createParkingSpot("x09", null);
        assertInstanceOf(VipSpot.class, vip);
        assertEquals("X09", vip.getSpotNumber());          // normalised by the shared workflow
        assertEquals(20.0, vip.getHourlyPrice());          // product's default price
        assertEquals(SpotStatus.AVAILABLE, vip.getStatus()); // new spots start Available

        ParkingSpot ev = new EvSpotCreator().createParkingSpot("X10", 18.0);
        assertInstanceOf(EvSpot.class, ev);
        assertEquals(18.0, ev.getHourlyPrice());           // custom price accepted
    }

    @Test
    void factoryMethod_workflowRejectsBadSpotNumber() {
        assertThrows(InvalidRequestException.class, () -> new VipSpotCreator().createParkingSpot("hello", null));
    }

    @Test
    void factoryMethod_serviceCreatesSpotAndRegistersObservers() {
        ParkingSpot spot = spotService.createSpot(ParkingType.ACCESSIBLE, "Z01", null);
        assertInstanceOf(AccessibleSpot.class, spot);
        assertEquals(3, spot.getObserverCount());
        spotService.deleteSpot(spot.getId());
    }

    // ---------------- State ----------------

    @Test
    void state_validTransitions() {
        ParkingSpot spot = new VipSpotCreator().createParkingSpot("S01", null);
        spot.reserve();
        assertEquals(SpotStatus.RESERVED, spot.getStatus());
        spot.confirmArrival();
        assertEquals(SpotStatus.OCCUPIED, spot.getStatus());
        spot.completeParking();
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
        spot.startMaintenance();
        assertEquals(SpotStatus.MAINTENANCE, spot.getStatus());
        spot.finishMaintenance();
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
        spot.reserve();
        spot.cancelReservation();
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
    }

    @Test
    void state_invalidTransitionsAreRefused() {
        ParkingSpot spot = new VipSpotCreator().createParkingSpot("S02", null);
        spot.startMaintenance();
        assertThrows(InvalidStateTransitionException.class, spot::reserve);      // maintenance cannot be booked
        spot.finishMaintenance();
        spot.reserve();
        assertThrows(InvalidStateTransitionException.class, spot::reserve);      // reserved cannot be reserved again
        assertThrows(InvalidStateTransitionException.class, spot::completeParking);
        spot.confirmArrival();
        assertThrows(InvalidStateTransitionException.class, spot::reserve);      // occupied cannot be reserved
        assertFalse(spot.canBeDeleted());
        assertEquals(SpotStatus.OCCUPIED, spot.getStatus());                     // unchanged after refusals
    }

    // ---------------- Observer ----------------

    @Test
    void observer_allRegisteredObserversAreNotifiedAndRemovedOnesAreNot() {
        ParkingSpot spot = new VipSpotCreator().createParkingSpot("O01", null);
        List<String> heardByA = new ArrayList<>();
        List<String> heardByB = new ArrayList<>();
        SpotObserver a = (s, previous) -> heardByA.add(previous + "->" + s.getStatus());
        SpotObserver b = (s, previous) -> heardByB.add(previous + "->" + s.getStatus());
        spot.registerObserver(a);
        spot.registerObserver(b);

        spot.reserve();
        assertEquals(List.of("AVAILABLE->RESERVED"), heardByA);
        assertEquals(List.of("AVAILABLE->RESERVED"), heardByB);

        spot.removeObserver(b);
        spot.cancelReservation();
        assertEquals(2, heardByA.size());
        assertEquals(1, heardByB.size());   // B no longer listens
    }

    @Test
    void observer_refusedTransitionNotifiesNobody() {
        ParkingSpot spot = new VipSpotCreator().createParkingSpot("O02", null);
        List<String> heard = new ArrayList<>();
        spot.registerObserver((s, previous) -> heard.add("changed"));
        assertThrows(InvalidStateTransitionException.class, spot::completeParking);
        assertTrue(heard.isEmpty());
    }

    // ---------------- Strategy ----------------

    @Test
    void strategy_eachTypeUsesItsOwnRule() {
        LocalDateTime morning = LocalDateTime.now().withHour(10);
        assertEquals(30.0, pricingService.quote(new com.parkease.patterns.factory.RegularSpotCreator().createParkingSpot("P00", null), 3, morning).totalPrice()); // 10 x 3
        assertEquals(60.0, pricingService.quote(new VipSpotCreator().createParkingSpot("P01", null), 3, morning).totalPrice()); // 20 x 3
        assertEquals(40.0, pricingService.quote(new VipSpotCreator().createParkingSpot("P02", null), 1, morning).totalPrice()); // VIP min 2h
        assertEquals(35.0, pricingService.quote(new EvSpotCreator().createParkingSpot("P03", null), 2, morning).totalPrice()); // 15x2 + 5
    }

    @Test
    void strategy_peakHourAdds25PercentWithoutDuplicatingTheBaseRule() {
        LocalDateTime evening = LocalDateTime.now().withHour(18);
        PriceQuote q = pricingService.quote(new EvSpotCreator().createParkingSpot("P04", null), 2, evening);
        assertTrue(q.peakHour());
        assertEquals(35.0, q.baseAmount());
        assertEquals(43.75, q.totalPrice());
        assertTrue(q.strategyName().startsWith("PeakHourPricingStrategy"));
        assertFalse(pricingService.isPeakHour(evening.withHour(21)));   // 9 PM is outside the window
    }

    @Test
    void strategy_contextCanSwapStrategyAtRuntime() {
        PriceCalculator calculator = new PriceCalculator(new RegularPricingStrategy());
        assertEquals(10.0, calculator.calculate(10, 1));
        calculator.setStrategy(new PeakHourPricingStrategy(new VIPPricingStrategy()));
        assertEquals(50.0, calculator.calculate(20, 1));   // 20 x 2 (VIP minimum) x 1.25
    }

    // ---------------- Facade ----------------

    @Test
    void facade_bookCheckInCompleteFlow() {
        ParkingSpot spot = spotService.createSpot(ParkingType.REGULAR, "F01", null);
        Reservation r = bookingFacade.bookSpot(new BookingRequest(spot.getId(), 2, LocalDateTime.now().plusHours(1)), "Test");
        assertEquals(SpotStatus.RESERVED, spot.getStatus());
        assertEquals(ReservationStatus.ACTIVE, r.getStatus());
        assertTrue(reservationRepository.findById(r.getId()).isPresent());

        bookingFacade.confirmArrival(r.getId());
        assertEquals(SpotStatus.OCCUPIED, spot.getStatus());
        bookingFacade.completeReservation(r.getId());
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
        assertEquals(ReservationStatus.COMPLETED, r.getStatus());
        spotService.deleteSpot(spot.getId());
    }

    @Test
    void facade_rejectsBookingOfUnavailableSpotAndCreatesNoReservation() {
        ParkingSpot spot = spotService.createSpot(ParkingType.REGULAR, "F02", null);
        spotService.startMaintenance(spot.getId());
        int before = reservationRepository.findAll().size();
        BookingRequest request = new BookingRequest(spot.getId(), 2, LocalDateTime.now().plusHours(1));
        assertThrows(InvalidStateTransitionException.class, () -> bookingFacade.bookSpot(request, "Test"));
        assertEquals(before, reservationRepository.findAll().size());
        spotService.deleteSpot(spot.getId());
    }

    @Test
    void facade_validatesRequest() {
        assertThrows(InvalidRequestException.class,
                () -> bookingFacade.bookSpot(new BookingRequest(1L, 0, LocalDateTime.now()), "Test"));
        assertThrows(InvalidRequestException.class,
                () -> bookingFacade.bookSpot(new BookingRequest(1L, 2, LocalDateTime.now().minusDays(1)), "Test"));
    }

    @Test
    void sampleDataIsLoaded() {
        assertTrue(spotService.getSpots(null, null, null).size() >= 12);
        assertEquals(1, spotService.getSpots(null, SpotStatus.MAINTENANCE, null).size());
    }
}
