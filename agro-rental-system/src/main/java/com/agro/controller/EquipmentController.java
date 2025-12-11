package com.agro.controller;

import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.service.EquipmentService;
import com.agro.service.FeedbackService;
import com.agro.service.MaintenanceRecordService;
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
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private MaintenanceRecordService maintenanceRecordService;

    @GetMapping("/equipment/list")
    public String listEquipment(Model model, Authentication authentication) {
        model.addAttribute("equipmentList", equipmentService.getAllEquipment());
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                User user = userService.findByEmail(authentication.getName()).orElse(null);
                model.addAttribute("user", user);
            }
        } catch (Exception e) {
            // ignore
        }
        return "equipment_list";
    }

    @GetMapping("/equipment/add")
    public String showAddEquipmentForm(Model model) {
        model.addAttribute("equipment", new Equipment());
        return "equipment_add";
    }

    @PostMapping("/equipment/add")
    public String addEquipment(@ModelAttribute("equipment") Equipment equipment, BindingResult result, Authentication authentication, Model model) {
        if (result.hasErrors()) {
            return "equipment_add";
        }
        try {
            User owner = userService.findByEmail(authentication.getName()).orElseThrow();
            equipment.setOwner(owner);
            equipmentService.addEquipment(equipment);
            return "redirect:/equipment/list";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to add equipment");
            return "equipment_add";
        }
    }

    @GetMapping("/equipment/{id}")
    public String equipmentDetail(@PathVariable Long id, Model model, Authentication authentication) {
        Equipment equipment = equipmentService.findById(id).orElseThrow();
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("equipment", equipment);
        model.addAttribute("user", user);
        model.addAttribute("feedbacks", feedbackService.getFeedbackByEquipment(id));
        model.addAttribute("maintenanceRecords", maintenanceRecordService.getMaintenanceRecordsByEquipment(id));
        return "equipment_detail";
    }

    @GetMapping("/equipment/{id}/edit")
    public String showEditEquipmentForm(@PathVariable Long id, Model model, Authentication authentication) {
        Equipment equipment = equipmentService.findById(id).orElseThrow();
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        if (!equipment.getOwner().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
            return "redirect:/dashboard";
        }
        model.addAttribute("equipment", equipment);
        return "equipment_edit";
    }

    @PostMapping("/equipment/{id}/edit")
    public String editEquipment(@PathVariable Long id, @ModelAttribute("equipment") Equipment equipment, BindingResult result, Authentication authentication, Model model) {
        if (result.hasErrors()) {
            return "equipment_edit";
        }
        try {
            Equipment existingEquipment = equipmentService.findById(id).orElseThrow();
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            if (!existingEquipment.getOwner().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
                return "redirect:/dashboard";
            }
            existingEquipment.setName(equipment.getName());
            existingEquipment.setType(equipment.getType());
            existingEquipment.setRentPrice(equipment.getRentPrice());
            existingEquipment.setAvailable(equipment.getAvailable());
            existingEquipment.setImageUrl(equipment.getImageUrl());
            equipmentService.updateEquipment(existingEquipment);
            return "redirect:/equipment/" + id;
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update equipment");
            return "equipment_edit";
        }
    }

    @PostMapping("/equipment/{id}/delete")
    public String deleteEquipment(@PathVariable Long id, Authentication authentication) {
        try {
            Equipment equipment = equipmentService.findById(id).orElseThrow();
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            if (!equipment.getOwner().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
                return "redirect:/dashboard";
            }
            equipmentService.deleteEquipment(id);
            return "redirect:/dashboard";
        } catch (Exception e) {
            return "redirect:/dashboard";
        }
    }
}
