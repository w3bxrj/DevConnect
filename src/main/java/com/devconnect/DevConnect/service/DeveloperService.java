package com.devconnect.DevConnect.service;

import java.util.List;
import com.devconnect.DevConnect.model.Developer;

public interface DeveloperService {

    // Return all devs present in Dev Store
    public List<Developer> getAllDevelopers();

    public Developer getDevelopersByID(Long id);

    public List<Developer> getDevelopersBySkill(String skill);

    public Developer addDeveloper(Developer newDeveloper);

    public Developer replacDeveloper(Long DeveloperID, Developer newDeveloper);
}
