package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    List<Project> getAllProjects();

    List<Project> getAllProjectsForDeveloper(Long developerId);

    Project createProject(Project project);

    Project replaceProject(Long projectId, Project updatedProject);

    Project updateProject(Long projectId, Map<String, Object> updates);

    boolean deleteProject(Long projectId);
}
