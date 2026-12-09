package com.solvana.s3c.alert;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Body of POST /api/alerts. A record is enough, we only read the values.
// The client can't choose the id, the status or the date, the server sets them.
public record CreateAlertRequest(
        @NotNull AlertType type,
        @NotBlank @Size(max = 500) String message) {
}
