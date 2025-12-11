package com.agro.controller;

import com.agro.model.Booking;
import com.agro.service.BookingService;
import com.agro.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/payments/process/{bookingId}")
    public String showPaymentForm(@PathVariable Long bookingId, Model model) {
        Booking booking = bookingService.findById(bookingId).orElseThrow();
        model.addAttribute("booking", booking);
        return "payment";
    }

    @GetMapping("/payments/success/{bookingId}")
    public String showPaymentSuccess(@PathVariable Long bookingId, String method, Model model) {
        Booking booking = bookingService.findById(bookingId).orElseThrow();
        model.addAttribute("booking", booking);
        model.addAttribute("paymentMethod", method);
        return "payment_success";
    }

    @PostMapping("/payments/process/{bookingId}")
    public String processPayment(@PathVariable Long bookingId, String paymentMethod, Model model) {
        try {
            Booking booking = bookingService.findById(bookingId).orElseThrow();

            if ("PAYPAL".equals(paymentMethod)) {
                // Redirect to PayPal for payment processing
                // In a real application, this would integrate with PayPal API
                return "redirect:https://www.paypal.com/signin";
            } else {
                // Process other payment methods
                paymentService.processPayment(booking, paymentMethod);
                bookingService.updateBookingStatus(bookingId, Booking.Status.CONFIRMED);
                return "redirect:/payments/success/" + bookingId + "?method=" + paymentMethod;
            }
        } catch (Exception e) {
            model.addAttribute("error", "Payment failed: " + e.getMessage());
            model.addAttribute("booking", bookingService.findById(bookingId).orElseThrow());
            return "payment";
        }
    }
}
