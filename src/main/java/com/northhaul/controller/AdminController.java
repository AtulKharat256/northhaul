package com.northhaul.controller;

import com.northhaul.dto.request.CreateStaffRequest;
import com.northhaul.entity.User;
import com.northhaul.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/staff")
    public ResponseEntity<List<User>> getAllStaff() {
        return ResponseEntity.ok(adminService.getAllStaff());
    }

    @PostMapping("/staff")
    public ResponseEntity<User> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.ok(adminService.createStaff(request));
    }

    @DeleteMapping("/staff/{id}")
    public ResponseEntity<Void> deactivateStaff(@PathVariable Long id) {
        adminService.deactivateStaff(id);
        return ResponseEntity.ok().build();
    }
}
