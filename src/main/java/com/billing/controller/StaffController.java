package com.billing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.billing.dto.StaffDto;
import com.billing.service.StaffService;

@Controller
@RequestMapping("/admin/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public String listStaff(Model model) {
        model.addAttribute("staffList", staffService.getAllStaff());
        return "staff";
    }

    @GetMapping("/add")
    public String addStaff(Model model) {
        model.addAttribute("staffDto", new StaffDto());
        return "staff-form";
    }

    @PostMapping("/save")
    public String saveStaff(@ModelAttribute StaffDto staffDto) {
        staffService.createStaff(staffDto);
        return "redirect:/admin/staff";
    }
}