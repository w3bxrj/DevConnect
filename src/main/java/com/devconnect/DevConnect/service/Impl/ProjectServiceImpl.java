package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public List<Project> getAllProjectsForDeveloper(Long developerId) {
        List<Project> developerProjects = new ArrayList<>();
        if (developerId == null) {
            return developerProjects;
        }
        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project project) {
        if (project == null) {
            return null;
        }
        project.setId(idCounter.getAndIncrement());
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(LocalDateTime.now());
        }
        projectStore.put(project.getId(), project);
        return project;
    }

    @Override
    public Project replaceProject(Long projectId, Project updatedProject) {
        Project existingProject = projectStore.get(projectId);
        if (existingProject == null || updatedProject == null) {
            return null;
        }
        updatedProject.setId(projectId);
        if (updatedProject.getCreatedAt() == null) {
            updatedProject.setCreatedAt(existingProject.getCreatedAt());
        }
        updatedProject.setUpdatedAt(LocalDateTime.now());
        projectStore.put(projectId, updatedProject);
        return updatedProject;
    }

    @Override
    public Project updateProject(Long projectId, Map<String, Object> updates) {
        Project existingProject = projectStore.get(projectId);
        if (existingProject == null || updates == null) {
            return null;
        }

        if (updates.containsKey("developerId")) {
            Object value = updates.get("developerId");
            existingProject.setDeveloperId(value instanceof Number ? ((Number) value).longValue() : null);
        }
        if (updates.containsKey("title")) {
            existingProject.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("description")) {
            existingProject.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("techStack")) {
            Object value = updates.get("techStack");
            if (value instanceof List<?> rawList) {
                List<String> techStack = new ArrayList<>();
                for (Object item : rawList) {
                    if (item != null) {
                        techStack.add(item.toString());
                    }
                }
                existingProject.setTechStack(techStack);
            } else if (value == null) {
                existingProject.setTechStack(null);
            }
        }
        if (updates.containsKey("githubUrl")) {
            existingProject.setGithubUrl((String) updates.get("githubUrl"));
        }
        if (updates.containsKey("liveUrl")) {
            existingProject.setLiveUrl((String) updates.get("liveUrl"));
        }
        if (updates.containsKey("status")) {
            existingProject.setStatus((String) updates.get("status"));
        }

        existingProject.setUpdatedAt(LocalDateTime.now());
        return existingProject;
    }

    @Override
    public boolean deleteProject(Long projectId) {
        return projectStore.remove(projectId) != null;
    }
}
