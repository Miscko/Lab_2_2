package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.dto.BookingRequest;
import com.Miscko.Lab_2_2.example.dto.CancelBookingResponse;
import com.Miscko.Lab_2_2.example.exception.BusinessException;
import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Booking;
import com.Miscko.Lab_2_2.example.model.BookingStatus;
import com.Miscko.Lab_2_2.example.model.Room;
import com.Miscko.Lab_2_2.example.model.Tariff;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookingService {

    private final Map<Long, Booking> bookings = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    private final RoomService roomService;
    private final TariffService tariffService;
    private final ClientService clientService;

    public BookingService(RoomService roomService, TariffService tariffService, ClientService clientService) {
        this.roomService = roomService;
        this.tariffService = tariffService;
        this.clientService = clientService;
    }

    public List<Booking> getAll() {
        return new ArrayList<>(bookings.values());
    }

    public Booking getById(Long id) {
        Booking booking = bookings.get(id);
        if (booking == null) {
            throw new ResourceNotFoundException("Booking with id " + id + " not found");
        }
        return booking;
    }

    public List<Booking> getClientHistory(Long clientId) {
        clientService.getById(clientId);

        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getClientId().equals(clientId)) {
                result.add(booking);
            }
        }
        return result;
    }

    public boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        for (Booking booking : bookings.values()) {
            if (booking.getRoomId().equals(roomId) && booking.getStatus() != BookingStatus.CANCELLED) {
                boolean overlaps = checkIn.isBefore(booking.getCheckOut()) && checkOut.isAfter(booking.getCheckIn());
                if (overlaps) {
                    return false;
                }
            }
        }
        return true;
    }

    public Booking create(BookingRequest request) {
        if (!request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        clientService.getById(request.getClientId());
        Room room = roomService.getById(request.getRoomId());
        Tariff tariff = tariffService.getById(room.getTariffId());

        if (!isRoomAvailable(room.getId(), request.getCheckIn(), request.getCheckOut())) {
            throw new BusinessException("Room is not available for the selected period");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());

        BigDecimal totalPrice = room.getBasePrice()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(tariff.getMultiplier())
                .setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setId(idGenerator.getAndIncrement());
        booking.setClientId(request.getClientId());
        booking.setRoomId(request.getRoomId());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.CREATED);

        bookings.put(booking.getId(), booking);
        return booking;
    }

    public CancelBookingResponse cancel(Long bookingId) {
        Booking booking = getById(bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Booking is already cancelled");
        }

        Room room = roomService.getById(booking.getRoomId());
        Tariff tariff = tariffService.getById(room.getTariffId());

        BigDecimal penalty = booking.getTotalPrice()
                .multiply(BigDecimal.valueOf(tariff.getCancellationPenaltyPercent()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal refund = booking.getTotalPrice().subtract(penalty);

        booking.setStatus(BookingStatus.CANCELLED);

        return new CancelBookingResponse(
                booking.getId(),
                penalty,
                refund,
                "Booking cancelled successfully"
        );
    }
}