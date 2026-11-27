package com.votaciones.api.service;

import com.votaciones.api.dto.ElectionRequest;
import com.votaciones.api.exception.BusinessRuleException;
import com.votaciones.api.exception.ResourceNotFoundException;
import com.votaciones.api.model.Election;
import com.votaciones.api.repository.ElectionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ElectionService {

    private final ElectionRepository electionRepository;

    public ElectionService(ElectionRepository electionRepository) {
        this.electionRepository = electionRepository;
    }

    public Election createElection(ElectionRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
        Election election = new Election(
                request.getTitle(),
                request.getStartDate(),
                request.getEndDate(),
                request.getStatus());
        return electionRepository.save(election);
    }

    public List<Election> getAllElections(int page, int size) {
        return electionRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    public Election getElectionById(String id) {
        return electionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Eleccion no encontrada con id: " + id));
    }

    public void deleteElection(String id) {
        if (!electionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Eleccion no encontrada con id: " + id);
        }
        electionRepository.deleteById(id);
    }
}