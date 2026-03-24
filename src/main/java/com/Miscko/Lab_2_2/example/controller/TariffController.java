package com.Miscko.Lab_2_2.example.controller;

import com.Miscko.Lab_2_2.example.model.Tariff;
import com.Miscko.Lab_2_2.example.service.TariffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tariffs")
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(tariffService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tariff> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tariffService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Tariff> create(@Valid @RequestBody Tariff tariff) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tariffService.create(tariff));
    }
}