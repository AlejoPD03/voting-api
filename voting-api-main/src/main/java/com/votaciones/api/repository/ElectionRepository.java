package com.votaciones.api.repository;

import com.votaciones.api.model.Election;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<Election, String> {
}