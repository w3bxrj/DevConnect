package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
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
            if (project.getOwner() != null && developerId.equals(project.getOwner().getDeveloperId())) {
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
        project.setProjectId(idCounter.getAndIncrement());
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(LocalDateTime.now());
        }
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public Project replaceProject(Long projectId, Project updatedProject) {
        Project existingProject = projectStore.get(projectId);
        if (existingProject == null || updatedProject == null) {
            return null;
        }
        updatedProject.setProjectId(projectId);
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

        if (updates.containsKey("title")) {
            existingProject.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("description")) {
            existingProject.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("status")) {
            Object value = updates.get("status");
            if (value instanceof String statusStr) {
                existingProject.setStatus(ProjectStatus.valueOf(statusStr));
            }
        }

        existingProject.setUpdatedAt(LocalDateTime.now());
        return existingProject;
    }

    @Override
    public boolean deleteProject(Long projectId) {
        return projectStore.remove(projectId) != null;
    }
}
