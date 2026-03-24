package com.Miscko.Lab_2_2.example.controller;

import com.Miscko.Lab_2_2.example.dto.AvailabilityRequest;
import com.Miscko.Lab_2_2.example.dto.BookingRequest;
import com.Miscko.Lab_2_2.example.dto.CancelBookingResponse;
import com.Miscko.Lab_2_2.example.model.Booking;
import com.Miscko.Lab_2_2.example.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(bookingService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Booking> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(request));
    }

    @PostMapping("/check-availability")
    public ResponseEntity<?> checkAvailability(@Valid @RequestBody AvailabilityRequest request) {
        boolean available = bookingService.isRoomAvailable(
                request.getRoomId(),
                request.getCheckIn(),
                request.getCheckOut()
        );

        Map<String, Object> result = new HashMap<>();
        result.put("roomId", request.getRoomId());
        result.put("available", available);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<CancelBookingResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancel(id));
    }
}