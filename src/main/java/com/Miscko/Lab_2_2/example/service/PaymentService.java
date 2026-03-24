package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Booking;
import com.Miscko.Lab_2_2.example.model.Payment;
import com.Miscko.Lab_2_2.example.model.PaymentStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PaymentService {

    private final Map<Long, Payment> payments = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    private final BookingService bookingService;

    public PaymentService(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public List<Payment> getAll() {
        return new ArrayList<>(payments.values());
    }

    public Payment getById(Long id) {
        Payment payment = payments.get(id);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment with id " + id + " not found");
        }
        return payment;
    }

    public Payment create(Long bookingId) {
        Booking booking = bookingService.getById(bookingId);

        Payment payment = new Payment();
        payment.setId(idGenerator.getAndIncrement());
        payment.setBookingId(booking.getId());
        payment.setAmount(booking.getTotalPrice());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDateTime.now());

        payments.put(payment.getId(), payment);
        return payment;
    }
}