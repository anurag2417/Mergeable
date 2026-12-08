package com.example.Mergeable.service.Impl;

import com.example.Mergeable.model.Developer;
import com.example.Mergeable.repository.DeveloperRepository;
import com.example.Mergeable.service.DeveloperService;
import org.springframework.data.domain.PageRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Optional<Developer> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill, String name, int count) {

        return developerRepository.getDeveloperBySkill(skill, name, PageRequest.of(0, count));

    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {

        if(developerRepository.existsByEmailOrPhoneNumber(newDeveloper.getEmail(),
                newDeveloper.getPhoneNumber())) {
            return null;
        }

        try {
            return developerRepository.saveAndFlush(newDeveloper);
        } catch (DataIntegrityViolationException ex) {
            if (developerRepository.existsByEmailOrPhoneNumber(newDeveloper.getEmail(), newDeveloper.getPhoneNumber())) {
                return null;
            }
            throw ex;
        }
    }

}