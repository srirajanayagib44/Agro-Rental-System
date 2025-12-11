package com.agro.controller;

import com.agro.model.Feedback;
import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.service.EquipmentService;
import com.agro.service.FeedbackService;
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
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private UserService userService;

    @GetMapping("/feedback/submit/{equipmentId}")
    public String showFeedbackForm(@PathVariable Long equipmentId, Model model) {
        Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
        model.addAttribute("equipment", equipment);
        model.addAttribute("feedback", new Feedback());
        return "feedback";
    }

    @PostMapping("/feedback/submit/{equipmentId}")
    public String submitFeedback(@PathVariable Long equipmentId, @ModelAttribute("feedback") Feedback feedback, BindingResult result, Authentication authentication, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("equipment", equipmentService.findById(equipmentId).orElseThrow());
            return "feedback";
        }
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
            feedback.setUser(user);
            feedback.setEquipment(equipment);
            feedbackService.submitFeedback(feedback);
            return "redirect:/equipment/" + equipmentId;
        } catch (Exception e) {
            model.addAttribute("error", "Failed to submit feedback");
            model.addAttribute("equipment", equipmentService.findById(equipmentId).orElseThrow());
            return "feedback";
        }
    }
}
