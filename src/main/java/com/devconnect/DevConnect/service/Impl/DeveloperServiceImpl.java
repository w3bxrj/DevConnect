package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        List<DeveloperResponseDTO> responseList = new ArrayList<>();
        for (Developer developer : allDevelopers) {
            responseList.add(toResponseDTO(developer));
        }
        return responseList;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) {
            return null;
        }
        return toResponseDTO(developer);
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill);
        List<DeveloperResponseDTO> responseList = new ArrayList<>();
        for (Developer developer : developersWithSkill) {
            responseList.add(toResponseDTO(developer));
        }
        return responseList;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (hasDuplicateContact(null, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getLinkedInUrl(), requestDTO.getGitHubUrl())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setCity(requestDTO.getCity());
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience() != null
                ? requestDTO.getYearsOfExperience().doubleValue()
                : null);
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        if (requestDTO.getSkills() != null) {
            newDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existingDeveloper = developerRepository.findById(developerId).orElse(null);
        if (existingDeveloper == null) {
            return null;
        }

        if (hasDuplicateContact(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getLinkedInUrl(), requestDTO.getGitHubUrl())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email, phone number, or profile URL");
        }

        existingDeveloper.setName(requestDTO.getName());
        existingDeveloper.setEmail(requestDTO.getEmail());
        existingDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        existingDeveloper.setBio(requestDTO.getBio());
        existingDeveloper.setCity(requestDTO.getCity());
        existingDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        existingDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        existingDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());

        if (existingDeveloper.getSkills() != null) {
            existingDeveloper.getSkills().clear();
        }
        if (requestDTO.getSkills() != null) {
            existingDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existingDeveloper = developerRepository.findById(developerId).orElse(null);
        if (existingDeveloper == null) {
            return null;
        }

        if (hasDuplicateContact(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getLinkedInUrl(), requestDTO.getGitHubUrl())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email, phone number, or profile URL");
        }

        if (requestDTO.getName() != null) {
            existingDeveloper.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            existingDeveloper.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            existingDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            existingDeveloper.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            existingDeveloper.setCity(requestDTO.getCity());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            existingDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getGitHubUrl() != null) {
            existingDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            existingDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getSkills() != null) {
            if (existingDeveloper.getSkills() != null) {
                existingDeveloper.getSkills().clear();
            }
            existingDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return toResponseDTO(savedDeveloper);
    }

    private boolean hasDuplicateContact(Long currentDeveloperId, String email, String phoneNumber,
                                        String linkedInUrl, String gitHubUrl) {
        if (email != null) {
            Developer byEmail = developerRepository.findByEmail(email).orElse(null);
            if (byEmail != null && !byEmail.getDeveloperId().equals(currentDeveloperId)) {
                return true;
            }
        }
        if (phoneNumber != null) {
            Developer byPhone = developerRepository.findByPhoneNumber(phoneNumber).orElse(null);
            if (byPhone != null && !byPhone.getDeveloperId().equals(currentDeveloperId)) {
                return true;
            }
        }
        if (linkedInUrl != null) {
            Developer byLinkedIn = developerRepository.findByLinkedInURL(linkedInUrl).orElse(null);
            if (byLinkedIn != null && !byLinkedIn.getDeveloperId().equals(currentDeveloperId)) {
                return true;
            }
        }
        if (gitHubUrl != null) {
            Developer byGitHub = developerRepository.findByGithubInURL(gitHubUrl).orElse(null);
            if (byGitHub != null && !byGitHub.getDeveloperId().equals(currentDeveloperId)) {
                return true;
            }
        }
        return false;
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolved = new ArrayList<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmedName = rawName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmedName)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmedName, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

    private DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skillNames.add(skill.getName());
            }
        }
        dto.setSkills(skillNames);
        return dto;
    }
}
