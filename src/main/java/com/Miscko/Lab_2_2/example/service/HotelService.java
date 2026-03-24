package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Hotel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class HotelService {

    private final Map<Long, Hotel> hotels = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Hotel> getAll() {
        return new ArrayList<>(hotels.values());
    }

    public Hotel getById(Long id) {
        Hotel hotel = hotels.get(id);
        if (hotel == null) {
            throw new ResourceNotFoundException("Hotel with id " + id + " not found");
        }
        return hotel;
    }

    public Hotel create(Hotel hotel) {
        Long id = idGenerator.getAndIncrement();
        hotel.setId(id);
        hotels.put(id, hotel);
        return hotel;
    }
}