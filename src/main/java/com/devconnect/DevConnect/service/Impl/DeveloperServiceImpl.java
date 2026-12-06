package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperByID(Long developerId) {
        try {
            return developerRepository.getReferenceById(developerId);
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
    public Developer addDeveloper(Developer newDeveloper) {
        if (developerRepository.findByEmailOrPhoneNumber(newDeveloper.getEmail(),
                newDeveloper.getPhoneNumber()).isPresent()) {
            return null;
        }

        newDeveloper.addSkill("React");
        newDeveloper.addSkill("Java");
        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");

        return developerRepository.save(newDeveloper);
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
        if (updatedValues.containsKey("skills")) {
            Object value = updatedValues.get("skills");
            if (value instanceof List<?> rawList) {
                List<String> updatedSkills = new ArrayList<>();
                for (Object item : rawList) {
                    if (item != null) {
                        updatedSkills.add(item.toString());
                    }
                }
                if (existingDeveloper.getSkills() != null) {
                    existingDeveloper.getSkills().clear();
                }
                existingDeveloper.setSkills(updatedSkills);
            }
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
