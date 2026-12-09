package com.solvana.s3c.service;

import com.solvana.s3c.entity.Alert;
import com.solvana.s3c.entity.AlertStatus;
import com.solvana.s3c.entity.AlertType;
import com.solvana.s3c.exception.ConflictException;
import com.solvana.s3c.exception.NotFoundException;
import com.solvana.s3c.repository.AlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    // both filters are optional, so we pick the right query
    public List<Alert> getAlerts(AlertType type, AlertStatus status) {
        if (type != null && status != null) {
            return alertRepository.findByTypeAndStatusOrderByCreatedAtDesc(type, status);
        }
        if (type != null) {
            return alertRepository.findByTypeOrderByCreatedAtDesc(type);
        }
        if (status != null) {
            return alertRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    public Alert getAlertById(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Alert " + id + " not found"));
    }

    // public on purpose: the recall feature and the stock checks will call it too
    public Alert createAlert(AlertType type, String message) {
        return alertRepository.save(new Alert(type, message));
    }

    @Transactional
    public Alert acknowledge(Long id) {
        Alert alert = getAlertById(id);
        // business rule: only an OPEN alert can be acknowledged
        if (alert.getStatus() != AlertStatus.OPEN) {
            throw new ConflictException(
                    "Only an OPEN alert can be acknowledged, this one is " + alert.getStatus());
        }
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        // no save() here: the alert is managed by JPA inside the transaction,
        // so Hibernate writes the change at commit (dirty checking)
        return alert;
    }

    @Transactional
    public Alert close(Long id) {
        Alert alert = getAlertById(id);
        // we can't skip a step, the alert must be acknowledged before closing it
        if (alert.getStatus() != AlertStatus.ACKNOWLEDGED) {
            throw new ConflictException(
                    "Only an ACKNOWLEDGED alert can be closed, this one is " + alert.getStatus());
        }
        alert.setStatus(AlertStatus.CLOSED);
        return alert;
    }
}
