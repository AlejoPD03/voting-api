package com.votaciones.api.service;

import com.votaciones.api.dto.AuthResponse;
import com.votaciones.api.dto.LoginRequest;
import com.votaciones.api.dto.RegisterRequest;
import com.votaciones.api.exception.BusinessRuleException;
import com.votaciones.api.model.User;
import com.votaciones.api.model.Voter;
import com.votaciones.api.repository.CandidateRepository;
import com.votaciones.api.repository.UserRepository;
import com.votaciones.api.repository.VoterRepository;
import com.votaciones.api.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final VoterRepository voterRepository;
    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
            VoterRepository voterRepository,
            CandidateRepository candidateRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.voterRepository = voterRepository;
        this.candidateRepository = candidateRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse registerVoter(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail()) || voterRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Ya existe un usuario registrado con ese email");
        }

        if (candidateRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new BusinessRuleException("La persona ya esta registrada como candidato y no puede ser votante");
        }

        Voter voter = voterRepository.save(new Voter(request.getName(), request.getEmail()));

        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                "VOTER",
                voter.getId());
        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole(), voter.getId());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessRuleException("Usuario no encontrado"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole(), user.getVoterId());
    }
}