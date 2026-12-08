package com.example.Mergeable.service;

import com.example.Mergeable.model.Developer;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    /*

     */
    public List<Developer> getAllDevelopers();


    public Optional<Developer> getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill, String name, int count);

    public Developer createDeveloper(Developer newDeveloper);




}