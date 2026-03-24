package com.Miscko.Lab_2_2.example.controller;

import com.Miscko.Lab_2_2.example.model.Client;
import com.Miscko.Lab_2_2.example.service.BookingService;
import com.Miscko.Lab_2_2.example.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final BookingService bookingService;

    public ClientController(ClientService clientService, BookingService bookingService) {
        this.clientService = clientService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Client> create(@Valid @RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(client));
    }

    @GetMapping("/{id}/bookings")
    public ResponseEntity<?> getClientBookings(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getClientHistory(id));
    }
}