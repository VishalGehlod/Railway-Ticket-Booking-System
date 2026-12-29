package in.vishal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import in.vishal.dto.BookingRequestDTO;
import in.vishal.entity.Booking;
import in.vishal.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestBody BookingRequestDTO request) {

        return ResponseEntity.ok(
                bookingService.createBooking(request)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.getBookingById(id)
        );
    }

    @GetMapping("/pnr/{pnr}")
    public ResponseEntity<Booking> getBookingByPnr(
            @PathVariable String pnr) {

        return ResponseEntity.ok(
                bookingService.getBookingByPnr(pnr)
        );
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings()
        );
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getBookingsByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                bookingService.getBookingsByUserId(userId)
        );
    }

@PutMapping("/{id}/cancel")
public ResponseEntity<Booking> cancelBooking(
        @PathVariable Long id) {

    return ResponseEntity.ok(
            bookingService.cancelBooking(id));
}

@GetMapping("/schedule/{scheduleId}/exists")
public ResponseEntity<Boolean> checkScheduleBookings(
        @PathVariable Long scheduleId) {

    return ResponseEntity.ok(
            bookingService.existsByScheduleId(scheduleId)
    );
}

}