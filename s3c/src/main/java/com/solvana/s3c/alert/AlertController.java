package com.solvana.s3c.alert;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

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
    public ResponseEntity<Alert> getAlert(@PathVariable Long id) {
        return alertService.getAlertById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // mostly for testing: later the alerts will be created by the app itself
    // (stock checks, recalls), so we may restrict this endpoint to the admin
    @PostMapping
    public ResponseEntity<Alert> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        Alert created = alertService.createAlert(request.type(), request.message());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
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

    // The service throws plain Java exceptions and knows nothing about HTTP,
    // here we turn them into the right status code
    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleWrongStatus(IllegalStateException e) {
        // 409 Conflict: the request is valid but not with the current state of the alert
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
