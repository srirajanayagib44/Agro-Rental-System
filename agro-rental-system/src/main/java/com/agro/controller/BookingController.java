package com.agro.controller;

import com.agro.model.Booking;
import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.service.BookingService;
import com.agro.service.EquipmentService;
import com.agro.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BookingController {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private com.agro.service.PaymentService paymentService;

    @GetMapping("/bookings/create/{equipmentId}")
    public String showBookingForm(@PathVariable Long equipmentId, Model model, Authentication authentication) {
        Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
        model.addAttribute("equipment", equipment);
        model.addAttribute("booking", new Booking());
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            // Prevent owners from opening the booking form for their own equipment
            if (equipment.getOwner() != null && equipment.getOwner().getId().equals(user.getId())) {
                logger.warn("User {} attempted to open booking form for own equipment {}", user.getId(), equipmentId);
                model.addAttribute("error", "Owners cannot book their own equipment.");
                return "redirect:/equipment/" + equipmentId;
            }
        } catch (Exception e) {
            // ignore and allow form for unauthenticated or users we can't resolve
        }
        return "booking_form";
    }

    @PostMapping("/bookings/create/{equipmentId}")
    public String createBooking(@PathVariable Long equipmentId, @ModelAttribute("booking") Booking booking, BindingResult result, Authentication authentication, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("equipment", equipmentService.findById(equipmentId).orElseThrow());
            return "booking_form";
        }
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
            // Server-side guard: owners must not be able to book their own equipment
            if (equipment.getOwner() != null && equipment.getOwner().getId().equals(user.getId())) {
                logger.warn("User {} attempted to create a booking for own equipment {}", user.getId(), equipmentId);
                model.addAttribute("error", "Owners cannot book their own equipment.");
                model.addAttribute("equipment", equipment);
                return "booking_form";
            }
            Booking createdBooking = bookingService.createBooking(user, equipment, booking);
            return "redirect:/payments/process/" + createdBooking.getId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("equipment", equipmentService.findById(equipmentId).orElseThrow());
            return "booking_form";
        }
    }

    @GetMapping("/bookings/my")
    public String myBookings(Model model, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("bookings", bookingService.getBookingsByUser(user.getId()));
        // Ensure template boolean isOwner is always defined to avoid SpEL null conversion errors
        model.addAttribute("isOwner", false);
        return "my_bookings";
    }

    @GetMapping("/bookings/owner")
    public String ownerBookings(Model model, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("bookings", bookingService.getBookingsByOwner(user.getId()));
        model.addAttribute("isOwner", true);
        return "my_bookings";
    }

    @PostMapping("/bookings/update/{id}")
    public String updateBookingStatus(@PathVariable Long id, String status, Authentication authentication) {
        try {
            Booking.Status bookingStatus = Booking.Status.valueOf(status.toUpperCase());
            bookingService.updateBookingStatus(id, bookingStatus);
        } catch (Exception e) {
            // Handle error
        }
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        if (user.getRole() == User.Role.ADMIN) {
            return "redirect:/admin/bookings";
        } else {
            return "redirect:/bookings/owner";
        }
    }

    @PostMapping("/bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, Authentication authentication) {
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            Booking booking = bookingService.findById(id).orElseThrow();

            // Only allow cancellation if the booking belongs to the user and is pending
            if (booking.getUser().getId().equals(user.getId()) && booking.getStatus() == Booking.Status.PENDING) {
                bookingService.updateBookingStatus(id, Booking.Status.CANCELLED);
            }
        } catch (Exception e) {
            // Handle error
        }
        return "redirect:/bookings/my";
    }

    @GetMapping("/bookings/{id}")
    public String bookingDetails(@PathVariable Long id, Model model, Authentication authentication) {
        Booking booking = bookingService.findById(id).orElseThrow();
        model.addAttribute("booking", booking);
        model.addAttribute("payments", paymentService.getPaymentsByBooking(id));
        return "booking_detail";
    }

    @GetMapping("/bookings/owner/{equipmentId}")
    public String ownerBookingsForEquipment(@PathVariable Long equipmentId, Model model, Authentication authentication) {
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
            // Only allow owners (or admins) to view bookings for this equipment
            if (equipment.getOwner() == null || (!equipment.getOwner().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN)) {
                return "redirect:/dashboard";
            }
            model.addAttribute("bookings", bookingService.getBookingsByEquipment(equipmentId));
            model.addAttribute("isOwner", true);
            model.addAttribute("filteredEquipment", equipment);
            return "my_bookings";
        } catch (Exception e) {
            return "redirect:/dashboard";
        }
    }
}
