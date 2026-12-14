package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectResponseDTO> responseList = new ArrayList<>();
        for (Project project : projects) {
            responseList.add(toResponseDTO(project));
        }
        return responseList;
    }

    @Override
    @Transactional
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return null;
        }
        return toResponseDTO(project);
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getAllProjectsForDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        List<Project> projects = projectRepository.findByOwnerDeveloperId(developerId);
        List<ProjectResponseDTO> responseList = new ArrayList<>();
        for (Project project : projects) {
            responseList.add(toResponseDTO(project));
        }
        return responseList;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.findProjectsBySkill(skill);
        List<ProjectResponseDTO> responseList = new ArrayList<>();
        for (Project project : projects) {
            responseList.add(toResponseDTO(project));
        }
        return responseList;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        if (requestDTO.getSkills() != null) {
            project.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Project savedProject = projectRepository.save(project);
        return toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existingProject = projectRepository.findById(projectId).orElse(null);
        if (existingProject == null) {
            return null;
        }
        if (requestDTO.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        existingProject.setTitle(requestDTO.getTitle());
        existingProject.setDescription(requestDTO.getDescription());
        existingProject.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        existingProject.setOwner(owner);

        if (existingProject.getSkills() != null) {
            existingProject.getSkills().clear();
        }
        if (requestDTO.getSkills() != null) {
            existingProject.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Project savedProject = projectRepository.save(existingProject);
        return toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existingProject = projectRepository.findById(projectId).orElse(null);
        if (existingProject == null) {
            return null;
        }

        if (requestDTO.getTitle() != null) {
            existingProject.setTitle(requestDTO.getTitle());
        }
        if (requestDTO.getDescription() != null) {
            existingProject.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            existingProject.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getOwnerId() != null) {
            Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));
            existingProject.setOwner(owner);
        }
        if (requestDTO.getSkills() != null) {
            if (existingProject.getSkills() != null) {
                existingProject.getSkills().clear();
            }
            existingProject.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Project savedProject = projectRepository.save(existingProject);
        return toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public boolean deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            return false;
        }
        projectRepository.deleteById(projectId);
        return true;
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

    private ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());

        if (project.getOwner() != null) {
            Developer owner = project.getOwner();
            dto.setOwner(new DeveloperSummaryDTO(
                    owner.getDeveloperId(),
                    owner.getName(),
                    owner.getEmail()
            ));
        }

        List<String> skillNames = new ArrayList<>();
        if (project.getSkills() != null) {
            for (Skill skill : project.getSkills()) {
                skillNames.add(skill.getName());
            }
        }
        dto.setSkills(skillNames);
        return dto;
    }
}
