package com.agro.controller;

import com.agro.model.Booking;
import com.agro.model.User;
import com.agro.service.BookingService;
import com.agro.service.EquipmentService;
import com.agro.service.PaymentService;
import com.agro.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            model.addAttribute("equipmentList", equipmentService.getAvailableEquipment());
            model.addAttribute("user", user);
            model.addAttribute("userRole", user.getRole() != null ? user.getRole().name() : "FARMER");

            // Add role-specific data
            if (user.getRole() == User.Role.ADMIN) {
                model.addAttribute("allBookings", bookingService.getAllBookings());
                model.addAttribute("allEquipment", equipmentService.getAllEquipment());
                model.addAttribute("totalUsers", userService.findAllUsers().size());
                model.addAttribute("totalRevenue", paymentService.getAllPayments().stream()
                        .mapToDouble(p -> p.getAmount().doubleValue()).sum());
            } else if (user.getRole() == User.Role.OWNER) {
                model.addAttribute("ownedEquipment", equipmentService.getEquipmentByOwner(user.getId()));
                model.addAttribute("ownerBookings", bookingService.getBookingsByOwner(user.getId()));
                model.addAttribute("ownerPayments", paymentService.getPaymentsByOwner(user.getId()));
                model.addAttribute("totalEquipment", equipmentService.getEquipmentByOwner(user.getId()).size());
                model.addAttribute("activeBookings", bookingService.getBookingsByOwner(user.getId()).stream()
                        .filter(b -> b.getStatus() == Booking.Status.CONFIRMED).count());
                model.addAttribute("totalIncome", paymentService.getPaymentsByOwner(user.getId()).stream()
                        .mapToDouble(p -> p.getAmount().doubleValue()).sum());
            } else { // FARMER
                model.addAttribute("myBookings", bookingService.getBookingsByUser(user.getId()));
            }

            return "dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Unable to load dashboard: " + e.getMessage());
            return "error";
        }
    }
}
