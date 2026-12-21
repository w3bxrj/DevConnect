package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

public interface DeveloperService {

    /*
    Returns paginated developers present in the Developer Store
     */
    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sort, String order);

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    PageResponseDTO<DeveloperResponseDTO> getDevelopersBySkill(String skill, int page, int size, String sort, String order);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

}
