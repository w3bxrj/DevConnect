package com.devconnect.DevConnect.service;

import java.util.List;
import com.devconnect.DevConnect.model.Developer;
import java.util.Map;
public interface DeveloperService {

    // Return all devs present in Dev Store
    public List<Developer> getAllDevelopers();

    public Developer getDevelopersByID(Long id);

    public List<Developer> getDevelopersBySkill(String skill);

    public Developer addDeveloper(Developer newDeveloper);

    public Developer replacDeveloper(Long developerId, Developer newDeveloper);

    public Developer updateDeveloper(Long developerId, Map<String,Object> updateValues);
}
