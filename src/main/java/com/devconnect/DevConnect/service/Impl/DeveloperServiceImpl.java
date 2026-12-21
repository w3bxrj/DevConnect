package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_SIZE = 100;
    private static final int DEFAULT_SIZE = 20;
    private static final int DEFAULT_PAGE = 0;

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sort, String order) {
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<DeveloperResponseDTO> responsePage = developerRepository.findAll(pageable)
                .map(DeveloperResponseDTO::from);
        return PageResponseDTO.of(responsePage);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId)
                .map(DeveloperResponseDTO::from)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "developerId", developerId));
    }

    @Override
    @Transactional
    public PageResponseDTO<DeveloperResponseDTO> getDevelopersBySkill(String skill, int page, int size, String sort, String order) {
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<DeveloperResponseDTO> responsePage = developerRepository.findDevelopersBySkill(skill, pageable)
                .map(DeveloperResponseDTO::from);
        return PageResponseDTO.of(responsePage);
    }

    private Pageable buildPageable(int page, int size, String sort, String order) {
        int safePage = Math.max(page, DEFAULT_PAGE);
        int safeSize = size > MAX_SIZE ? MAX_SIZE : (size < 1 ? DEFAULT_SIZE : size);
        String sortField = (sort == null || sort.isBlank()) ? "name" : sort;
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, sortField));
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        // Duplicate Check
        if (developerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Developer", "Email", requestDTO.getEmail());
        }
        if (developerRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "Phone Number", requestDTO.getPhoneNumber());
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null || requestDTO == null) {
            return null;
        }

        existing.setName(requestDTO.getName());
        existing.setEmail(requestDTO.getEmail());
        existing.setPhoneNumber(requestDTO.getPhoneNumber());
        existing.setBio(requestDTO.getBio());
        existing.setCity(requestDTO.getCity());
        existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        existing.setGithubInURL(requestDTO.getGitHubUrl());
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());

        if (existing.getSkills() != null) {
            existing.getSkills().clear();
        }
        if (requestDTO.getSkills() != null) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId).orElse(null);
        if (existing == null || requestDTO == null) {
            return null;
        }

        if (requestDTO.getName() != null) {
            existing.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            existing.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            existing.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            existing.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            existing.setCity(requestDTO.getCity());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getGitHubUrl() != null) {
            existing.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getSkills() != null) {
            if (existing.getSkills() != null) {
                existing.getSkills().clear();
            }
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolved = new ArrayList<>();
        for (String skillName : skillNames) {
            if (skillName == null || skillName.isBlank()) {
                continue;
            }
            String trimmed = skillName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            resolved.add(skill);
        }
        return resolved;
    }
}
