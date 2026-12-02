package com.solvana.s3c.service;

import com.solvana.s3c.entity.TransportMode;
import com.solvana.s3c.exception.NotFoundException;
import com.solvana.s3c.repository.TransportModeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransportModeService {

    private final TransportModeRepository repository;

    public TransportModeService(TransportModeRepository repository) {
        this.repository = repository;
    }

    public List<TransportMode> findAll() {
        return repository.findAll();
    }

    public TransportMode findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("TransportMode " + id + " not found"));
    }

    public TransportMode create(TransportMode mode) {
        return repository.save(mode);
    }

    public TransportMode update(Long id, TransportMode data) {
        TransportMode existing = findById(id);
        existing.setTransportType(data.getTransportType());
        existing.setColdChain(data.isColdChain());
        return repository.save(existing);
    }
}
