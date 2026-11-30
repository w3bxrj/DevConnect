package com.devconnect.DevConnect.service.Impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.http.ResponseEntity;


@Service 
public class DeveloperServiceImpl implements DeveloperService{

    // ConcurrentHashMap - Thread safe hashmap - safe for concurrent requests

    private final Map<Long,Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Developer getDevelopersByID(Long developerId) {
       if(!developerStore.containsKey(developerId))
        return null;

       return developerStore.get(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
       List<Developer> developersWithSkill = new ArrayList<>();

        for (Developer developer : developerStore.values()) {
            if (developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }

        return developersWithSkill;
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        // Duplicate Check

        for (Developer existingDeveloper : developerStore.values()) {
            if (existingDeveloper.getEmail().equals(newDeveloper.getEmail()) ||
                    existingDeveloper.getPhoneNumber().equals(newDeveloper.getPhoneNumber())) {
                return null;
            }
        }

        newDeveloper.setId(idCounter.getAndIncrement());
        developerStore.put(newDeveloper.getId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replacDeveloper(Long developerId, Developer newDeveloper) {
        
        if(!developerStore.containsKey(developerId))
            return null;
        
        developerStore.remove(developerId);
        newDeveloper.setId(developerId);
        developerStore.put(developerId,newDeveloper);

        return newDeveloper;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updateValues) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateDeveloper'");
    }

}
