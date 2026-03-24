package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Room;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RoomService {

    private final Map<Long, Room> rooms = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    private final HotelService hotelService;
    private final TariffService tariffService;

    public RoomService(HotelService hotelService, TariffService tariffService) {
        this.hotelService = hotelService;
        this.tariffService = tariffService;
    }

    public List<Room> getAll() {
        return new ArrayList<>(rooms.values());
    }

    public Room getById(Long id) {
        Room room = rooms.get(id);
        if (room == null) {
            throw new ResourceNotFoundException("Room with id " + id + " not found");
        }
        return room;
    }

    public Room create(Room room) {
        hotelService.getById(room.getHotelId());
        tariffService.getById(room.getTariffId());

        Long id = idGenerator.getAndIncrement();
        room.setId(id);
        rooms.put(id, room);
        return room;
    }
}