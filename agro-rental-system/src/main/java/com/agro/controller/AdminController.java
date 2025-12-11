package com.agro.controller;

import com.agro.model.User;
import com.agro.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/admin/bookings")
    public String adminBookings(Model model) {
        model.addAttribute("allBookings", bookingService.getAllBookings());
        model.addAttribute("allEquipment", equipmentService.getAllEquipment());
        return "admin_panel";
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        model.addAttribute("allUsers", userService.findAllUsers());
        return "admin_user_manage";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String updateUserRole(@PathVariable Long id, @RequestParam User.Role role, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id).orElseThrow();
            user.setRole(role);
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("success", "User role updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update user role: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/equipment/{id}/delete")
    public String deleteEquipment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            equipmentService.deleteEquipment(id);
            redirectAttributes.addFlashAttribute("success", "Equipment deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete equipment: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @GetMapping("/admin/payments")
    public String adminPayments(Model model) {
        model.addAttribute("allPayments", paymentService.getAllPayments());
        return "admin_payments";
    }

    @GetMapping("/admin/reports")
    public String adminReports(Model model) {
        model.addAttribute("totalRevenue", paymentService.getAllPayments().stream()
                .mapToDouble(p -> p.getAmount().doubleValue()).sum());
        model.addAttribute("totalBookings", bookingService.getAllBookings().size());
        model.addAttribute("totalEquipment", equipmentService.getAllEquipment().size());
        model.addAttribute("totalUsers", userService.findAllUsers().size());

    // Build a simple recent activity feed (latest payments, bookings, equipment, users)
    List<String> recentActivities = new ArrayList<>();
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd yyyy HH:mm");

    // Recent payments (sorted by date desc)
    paymentService.getAllPayments().stream()
        .sorted(Comparator.comparing(p -> p.getDate(), Comparator.reverseOrder()))
        .limit(5)
        .forEach(p -> recentActivities.add("Payment: $" + p.getAmount() + " for booking #" + p.getBooking().getId() + " — " + p.getDate().format(dtf)));

    // Recent bookings (by id desc as proxy for most recent)
    bookingService.getAllBookings().stream()
        .sorted(Comparator.comparing(b -> b.getId(), Comparator.reverseOrder()))
        .limit(5)
        .forEach(b -> recentActivities.add("Booking: #" + b.getId() + " by " + b.getUser().getName() + " — " + b.getStatus() + " (" + b.getStartDate() + " to " + b.getEndDate() + ")"));

    // Recent equipment (by id desc)
    equipmentService.getAllEquipment().stream()
        .sorted(Comparator.comparing(e -> e.getId(), Comparator.reverseOrder()))
        .limit(5)
        .forEach(e -> recentActivities.add("Equipment added: '" + e.getName() + "' by " + (e.getOwner() != null ? e.getOwner().getName() : "Unknown")));

    // Recent users (by id desc)
    userService.findAllUsers().stream()
        .sorted(Comparator.comparing(u -> u.getId(), Comparator.reverseOrder()))
        .limit(5)
        .forEach(u -> recentActivities.add("User registered: " + u.getName() + " (" + u.getRole() + ")"));

    model.addAttribute("recentActivities", recentActivities);
        return "admin_reports";
    }

    @GetMapping("/admin/feedback")
    public String adminFeedback(Model model) {
        model.addAttribute("allFeedback", feedbackService.getAllFeedback());
        return "admin_feedback_manage";
    }

    @PostMapping("/admin/feedback/{id}/delete")
    public String deleteFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            feedbackService.deleteFeedback(id);
            redirectAttributes.addFlashAttribute("success", "Feedback deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete feedback: " + e.getMessage());
        }
        return "redirect:/admin/feedback";
    }
}
