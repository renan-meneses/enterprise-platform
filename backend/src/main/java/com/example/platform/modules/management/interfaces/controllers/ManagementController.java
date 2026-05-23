package com.example.platform.modules.management.interfaces.controllers;

import com.example.platform.modules.management.application.services.ManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/management")
public class ManagementController {

    private final ManagementService managementService;

    public ManagementController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(managementService.getDashboard());
    }

    @GetMapping("/users/metrics")
    public ResponseEntity<Map<String, Object>> getUserMetrics() {
        return ResponseEntity.ok(managementService.getUserMetrics());
    }

    @GetMapping("/orders/metrics")
    public ResponseEntity<Map<String, Object>> getOrderMetrics() {
        return ResponseEntity.ok(managementService.getOrderMetrics());
    }

    @GetMapping("/schedules/metrics")
    public ResponseEntity<Map<String, Object>> getScheduleMetrics() {
        return ResponseEntity.ok(managementService.getScheduleMetrics());
    }

    @GetMapping("/etl/metrics")
    public ResponseEntity<Map<String, Object>> getEtlMetrics() {
        return ResponseEntity.ok(managementService.getEtlMetrics());
    }
}
