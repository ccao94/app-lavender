package com.solvana.s3c.controller;

import com.solvana.s3c.dto.CreateAlertRequest;
import com.solvana.s3c.entity.Alert;
import com.solvana.s3c.entity.AlertStatus;
import com.solvana.s3c.entity.AlertType;
import com.solvana.s3c.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Errors (404, 409, 400) are turned into an ErrorResponse by GlobalExceptionHandler,
// so this controller only deals with the normal cases
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // GET /api/alerts, or with filters: /api/alerts?type=LOW_STOCK&status=OPEN
    @GetMapping
    public List<Alert> getAlerts(@RequestParam(required = false) AlertType type,
                                 @RequestParam(required = false) AlertStatus status) {
        return alertService.getAlerts(type, status);
    }

    @GetMapping("/{id}")
    public Alert getAlert(@PathVariable Long id) {
        return alertService.getAlertById(id);
    }

    // mostly for testing: later the alerts will be created by the app itself
    // (stock checks, recalls), so we may restrict this endpoint to the admin
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Alert createAlert(@Valid @RequestBody CreateAlertRequest request) {
        return alertService.createAlert(request.type(), request.message());
    }

    // PATCH because we only change one field of the alert (its status)
    @PatchMapping("/{id}/acknowledge")
    public Alert acknowledge(@PathVariable Long id) {
        return alertService.acknowledge(id);
    }

    @PatchMapping("/{id}/close")
    public Alert close(@PathVariable Long id) {
        return alertService.close(id);
    }
}
