package com.votaciones.api.service;

import com.votaciones.api.dto.CandidateRequest;
import com.votaciones.api.exception.BusinessRuleException;
import com.votaciones.api.exception.ResourceNotFoundException;
import com.votaciones.api.model.Candidate;
import com.votaciones.api.repository.CandidateRepository;
import com.votaciones.api.repository.ElectionRepository;
import com.votaciones.api.repository.PoliticalPartyRepository;
import com.votaciones.api.repository.VoterRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final VoterRepository voterRepository;
    private final PoliticalPartyRepository partyRepository;
    private final ElectionRepository electionRepository;

    public CandidateService(CandidateRepository candidateRepository,
            VoterRepository voterRepository,
            PoliticalPartyRepository partyRepository,
            ElectionRepository electionRepository) {
        this.candidateRepository = candidateRepository;
        this.voterRepository = voterRepository;
        this.partyRepository = partyRepository;
        this.electionRepository = electionRepository;
    }

    public Candidate createCandidate(CandidateRequest request) {
        boolean isVoter = voterRepository.findAll().stream()
                .anyMatch(v -> v.getName().equalsIgnoreCase(request.getName()));
        if (isVoter) {
            throw new BusinessRuleException("La persona ya esta registrada como votante y no puede ser candidato");
        }

        if (candidateRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new BusinessRuleException("Ya existe un candidato registrado con ese nombre");
        }

        if (!partyRepository.existsById(request.getPartyId())) {
            throw new ResourceNotFoundException("Partido politico no encontrado con id: " + request.getPartyId());
        }

        if (!electionRepository.existsById(request.getElectionId())) {
            throw new ResourceNotFoundException("Eleccion no encontrada con id: " + request.getElectionId());
        }

        Candidate candidate = new Candidate(request.getName(), request.getPartyId(), request.getElectionId());
        return candidateRepository.save(candidate);
    }

    public List<Candidate> getAllCandidates(int page, int size) {
        return candidateRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    public Candidate getCandidateById(String id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato no encontrado con id: " + id));
    }

    public void deleteCandidate(String id) {
        if (!candidateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidato no encontrado con id: " + id);
        }
        candidateRepository.deleteById(id);
    }
}