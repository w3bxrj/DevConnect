package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public List<Developer> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        for (Developer developer : allDevelopers) {
            System.out.println(developer.getSkills());
        }
        return allDevelopers;
    }

    @Override
    @Transactional
    public Developer getDeveloperByID(Long developerId) {
        try {
            Developer developer = developerRepository.getReferenceById(developerId);
            System.out.println(developer.getSkills().size());
            return developer;
        } catch (EntityNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill);
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (developerRepository.findByEmailOrPhoneNumber(requestDTO.getEmail(),
                requestDTO.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience() != null
                ? requestDTO.getYearsOfExperience().doubleValue()
                : null);
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());

        developerRepository.save(newDeveloper);
        return new DeveloperResponseDTO();
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        return null;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer existingDeveloper = developerRepository.findById(developerId).orElse(null);
        if (existingDeveloper == null || updatedValues == null) {
            return null;
        }

        if (updatedValues.containsKey("name")) {
            existingDeveloper.setName((String) updatedValues.get("name"));
        }
        if (updatedValues.containsKey("email")) {
            existingDeveloper.setEmail((String) updatedValues.get("email"));
        }
        if (updatedValues.containsKey("phoneNumber")) {
            existingDeveloper.setPhoneNumber((String) updatedValues.get("phoneNumber"));
        }
        if (updatedValues.containsKey("bio")) {
            existingDeveloper.setBio((String) updatedValues.get("bio"));
        }
        if (updatedValues.containsKey("city")) {
            existingDeveloper.setCity((String) updatedValues.get("city"));
        }
        if (updatedValues.containsKey("linkedInURL")) {
            existingDeveloper.setLinkedInURL((String) updatedValues.get("linkedInURL"));
        }
        if (updatedValues.containsKey("githubInURL")) {
            existingDeveloper.setGithubInURL((String) updatedValues.get("githubInURL"));
        }
        if (updatedValues.containsKey("yearsOfExperience")) {
            Object value = updatedValues.get("yearsOfExperience");
            existingDeveloper.setYearsOfExperience(value instanceof Number ? ((Number) value).doubleValue() : null);
        }

        return developerRepository.save(existingDeveloper);
    }
}
