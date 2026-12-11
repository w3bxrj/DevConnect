package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Map;

public interface DeveloperService {

    List<Developer> getAllDevelopers();

    Developer getDeveloperByID(Long developerId);

    List<Developer> getDevelopersBySkill(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    Developer replaceDeveloper(Long developerId, Developer newDeveloper);

    Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);
}
