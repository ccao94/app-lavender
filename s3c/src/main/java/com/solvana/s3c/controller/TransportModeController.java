package com.solvana.s3c.controller;

import com.solvana.s3c.entity.TransportMode;
import com.solvana.s3c.service.TransportModeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transport-modes")
public class TransportModeController {

    private final TransportModeService service;

    public TransportModeController(TransportModeService service) {
        this.service = service;
    }

    @GetMapping
    public List<TransportMode> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TransportMode findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransportMode create(@Valid @RequestBody TransportMode mode) {
        return service.create(mode);
    }

    @PutMapping("/{id}")
    public TransportMode update(@PathVariable Long id, @Valid @RequestBody TransportMode data) {
        return service.update(id, data);
    }
}
