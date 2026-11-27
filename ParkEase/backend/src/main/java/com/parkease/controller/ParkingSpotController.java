package com.parkease.controller;

import com.parkease.controller.dto.CreateSpotRequest;
import com.parkease.controller.dto.SpotResponse;
import com.parkease.controller.dto.StatusChangeRequest;
import com.parkease.controller.dto.UpdateSpotRequest;
import com.parkease.exception.InvalidRequestException;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import com.parkease.model.SpotStatus;
import com.parkease.patterns.facade.BookingFacade;
import com.parkease.service.ParkingSpotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spots")
public class ParkingSpotController {

    private final ParkingSpotService spotService;
    private final BookingFacade bookingFacade;

    public ParkingSpotController(ParkingSpotService spotService, BookingFacade bookingFacade) {
        this.spotService = spotService;
        this.bookingFacade = bookingFacade;
    }

    /** GET /api/spots?type=VIP&status=AVAILABLE&maxPrice=15 (all filters optional) */
    @GetMapping
    public List<SpotResponse> getSpots(@RequestParam(required = false) ParkingType type,
                                       @RequestParam(required = false) SpotStatus status,
                                       @RequestParam(required = false) Double maxPrice) {
        return spotService.getSpots(type, status, maxPrice).stream().map(SpotResponse::from).toList();
    }

    @GetMapping("/{id}")
    public SpotResponse getSpot(@PathVariable Long id) {
        return SpotResponse.from(spotService.getSpot(id));
    }

    /** Admin adds a spot. Created through the Factory Method creators. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpotResponse createSpot(@RequestBody CreateSpotRequest request) {
        return SpotResponse.from(spotService.createSpot(request.type(), request.spotNumber(), request.hourlyPrice()));
    }

    @PutMapping("/{id}")
    public SpotResponse updateSpot(@PathVariable Long id, @RequestBody UpdateSpotRequest request) {
        return SpotResponse.from(spotService.updateSpot(id, request.spotNumber(), request.hourlyPrice()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSpot(@PathVariable Long id) {
        spotService.deleteSpot(id);
    }

    /**
     * Admin changes a spot's status. This only forwards the request;
     * the spot's current State object decides whether the change is allowed.
     */
    @PatchMapping("/{id}/status")
    public SpotResponse changeStatus(@PathVariable Long id, @RequestBody StatusChangeRequest request) {
        if (request == null || request.action() == null) {
            throw new InvalidRequestException("Please choose a status action.");
        }
        ParkingSpot spot = switch (request.action()) {
            case START_MAINTENANCE -> spotService.startMaintenance(id);
            case FINISH_MAINTENANCE -> spotService.finishMaintenance(id);
            case CONFIRM_ARRIVAL -> bookingFacade.confirmArrivalForSpot(id);
            case COMPLETE_PARKING -> bookingFacade.completeParkingForSpot(id);
        };
        return SpotResponse.from(spot);
    }
}
