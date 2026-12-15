package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(developerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(developerMapper::toResponse);
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(developerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request.getEmail() != null && developerRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Developer with email '" + request.getEmail() + "' already exists");
        }
        if (request.getPhoneNumber() != null && developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Developer with phoneNumber '" + request.getPhoneNumber() + "' already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setCity(request.getCity());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id));

        validateUniqueFieldsForUpdate(developer, request.getEmail(), request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setCity(request.getCity());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id));

        validateUniqueFieldsForUpdate(developer, request.getEmail(), request.getPhoneNumber());

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkills() != null) {
            developer.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    private void validateUniqueFieldsForUpdate(Developer existing, String newEmail, String newPhoneNumber) {
        if (newEmail != null && !newEmail.equals(existing.getEmail())
                && developerRepository.existsByEmail(newEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Developer with email '" + newEmail + "' already exists");
        }
        if (newPhoneNumber != null && !newPhoneNumber.equals(existing.getPhoneNumber())
                && developerRepository.existsByPhoneNumber(newPhoneNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Developer with phoneNumber '" + newPhoneNumber + "' already exists");
        }
    }
}
