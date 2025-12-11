package com.agro.service;

import com.agro.model.Booking;
import com.agro.model.Payment;
import com.agro.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    public Payment processPayment(Booking booking, String paymentMethod) throws Exception {
        // Simulate payment processing
        if ("CREDIT_CARD".equals(paymentMethod) || "DEBIT_CARD".equals(paymentMethod)) {
            // For demo purposes, always succeed for card payments
            Payment payment = new Payment(booking, booking.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setStatus(Payment.Status.COMPLETED);
            return paymentRepository.save(payment);
        } else if ("BANK_TRANSFER".equals(paymentMethod)) {
            // Bank transfer might take time, but for demo we'll complete it
            Payment payment = new Payment(booking, booking.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setStatus(Payment.Status.COMPLETED);
            return paymentRepository.save(payment);
        } else {
            throw new Exception("Unsupported payment method: " + paymentMethod);
        }
    }

    public List<Payment> getPaymentsByBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByOwner(Long ownerId) {
        return paymentRepository.findByBookingEquipmentOwnerId(ownerId);
    }
}
