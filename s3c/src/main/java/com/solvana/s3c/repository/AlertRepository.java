package com.solvana.s3c.repository;

import com.solvana.s3c.entity.Alert;
import com.solvana.s3c.entity.AlertStatus;
import com.solvana.s3c.entity.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    // Spring Data builds the SQL from the method name, newest alerts first
    List<Alert> findAllByOrderByCreatedAtDesc();

    List<Alert> findByTypeOrderByCreatedAtDesc(AlertType type);

    List<Alert> findByStatusOrderByCreatedAtDesc(AlertStatus status);

    List<Alert> findByTypeAndStatusOrderByCreatedAtDesc(AlertType type, AlertStatus status);
}
