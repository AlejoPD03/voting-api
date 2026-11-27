package com.votaciones.api.service;

import com.votaciones.api.dto.PoliticalPartyRequest;
import com.votaciones.api.exception.BusinessRuleException;
import com.votaciones.api.exception.ResourceNotFoundException;
import com.votaciones.api.model.PoliticalParty;
import com.votaciones.api.repository.PoliticalPartyRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PoliticalPartyService {

    private final PoliticalPartyRepository partyRepository;

    public PoliticalPartyService(PoliticalPartyRepository partyRepository) {
        this.partyRepository = partyRepository;
    }

    public PoliticalParty createParty(PoliticalPartyRequest request) {
        if (partyRepository.existsByAcronymIgnoreCase(request.getAcronym())) {
            throw new BusinessRuleException("Ya existe un partido politico con las siglas: " + request.getAcronym());
        }
        PoliticalParty party = new PoliticalParty(request.getName(), request.getAcronym());
        return partyRepository.save(party);
    }

    public List<PoliticalParty> getAllParties(int page, int size) {
        return partyRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    public PoliticalParty getPartyById(String id) {
        return partyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partido politico no encontrado con id: " + id));
    }

    public void deleteParty(String id) {
        if (!partyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Partido politico no encontrado con id: " + id);
        }
        partyRepository.deleteById(id);
    }
}