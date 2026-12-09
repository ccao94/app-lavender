package com.solvana.s3c.service;

import com.solvana.s3c.entity.Alert;
import com.solvana.s3c.entity.AlertStatus;
import com.solvana.s3c.entity.AlertType;
import com.solvana.s3c.exception.ConflictException;
import com.solvana.s3c.exception.NotFoundException;
import com.solvana.s3c.repository.AlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

// Unit tests of the lifecycle rules, no database: the repository is a Mockito mock
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @InjectMocks
    private AlertService alertService;

    @Test
    void acknowledge_openAlert_becomesAcknowledged() {
        Alert alert = new Alert(AlertType.LOW_STOCK, "test alert");
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));

        Alert result = alertService.acknowledge(1L);

        assertEquals(AlertStatus.ACKNOWLEDGED, result.getStatus());
    }

    @Test
    void acknowledge_closedAlert_isRefused() {
        Alert alert = new Alert(AlertType.LOW_STOCK, "test alert");
        alert.setStatus(AlertStatus.CLOSED);
        when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));

        assertThrows(ConflictException.class, () -> alertService.acknowledge(1L));
        // the status must not change when the action is refused
        assertEquals(AlertStatus.CLOSED, alert.getStatus());
    }

    @Test
    void close_openAlert_isRefused_becauseItMustBeAcknowledgedFirst() {
        Alert alert = new Alert(AlertType.NEAR_EXPIRY, "test alert");
        when(alertRepository.findById(2L)).thenReturn(Optional.of(alert));

        assertThrows(ConflictException.class, () -> alertService.close(2L));
        assertEquals(AlertStatus.OPEN, alert.getStatus());
    }

    @Test
    void close_acknowledgedAlert_becomesClosed() {
        Alert alert = new Alert(AlertType.DELAY, "test alert");
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        when(alertRepository.findById(3L)).thenReturn(Optional.of(alert));

        Alert result = alertService.close(3L);

        assertEquals(AlertStatus.CLOSED, result.getStatus());
    }

    @Test
    void acknowledge_unknownId_throwsNotFound() {
        when(alertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> alertService.acknowledge(99L));
    }
}
