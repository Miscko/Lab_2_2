package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Tariff;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TariffService {

    private final Map<Long, Tariff> tariffs = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Tariff> getAll() {
        return new ArrayList<>(tariffs.values());
    }

    public Tariff getById(Long id) {
        Tariff tariff = tariffs.get(id);
        if (tariff == null) {
            throw new ResourceNotFoundException("Tariff with id " + id + " not found");
        }
        return tariff;
    }

    public Tariff create(Tariff tariff) {
        Long id = idGenerator.getAndIncrement();
        tariff.setId(id);
        tariffs.put(id, tariff);
        return tariff;
    }
}