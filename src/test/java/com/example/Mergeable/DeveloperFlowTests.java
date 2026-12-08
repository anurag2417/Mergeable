package com.example.Mergeable;

import com.example.Mergeable.controller.DeveloperController;
import com.example.Mergeable.model.Developer;
import com.example.Mergeable.repository.DeveloperRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DeveloperFlowTests {
    @Autowired DeveloperController controller;
    @Autowired DeveloperRepository repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    private Developer developer(String name, String email, String phone, String skill) {
        Developer developer = new Developer(name, email, phone);
        developer.setBio("Bio");
        developer.setSkills(List.of(skill));
        return developer;
    }

    @Test
    void createAndSearchUseSubmittedSkillsAndFilters() {
        assertEquals(HttpStatus.CREATED, controller.createDeveloper(developer("Alice", "a@example.com", "1", "Java")).getStatusCode());
        assertEquals(HttpStatus.CREATED, controller.createDeveloper(developer("Bob", "b@example.com", "2", "Java")).getStatusCode());
        var result = controller.getDeveloperBySkill("java", "ali", 1);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, result.getBody().size());
        assertEquals("Alice", result.getBody().get(0).getName());
        assertEquals(List.of("Java"), result.getBody().get(0).getSkills());
        assertEquals(HttpStatus.NOT_FOUND, controller.getDeveloperBySkill("Python", null, 10).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, controller.getDeveloperBySkill("Java", null, 0).getStatusCode());
    }

    @Test
    void rejectsDuplicateAndClientSuppliedId() {
        Developer saved = controller.createDeveloper(developer("Alice", "a@example.com", "1", "Java")).getBody();
        assertEquals(HttpStatus.CONFLICT, controller.createDeveloper(developer("Other", "a@example.com", "2", "Go")).getStatusCode());
        Developer replacement = developer("Other", "b@example.com", "3", "Go");
        replacement.setDeveloperId(saved.getDeveloperId());
        assertEquals(HttpStatus.BAD_REQUEST, controller.createDeveloper(replacement).getStatusCode());
        assertEquals("Alice", repository.findById(saved.getDeveloperId()).orElseThrow().getName());
    }
}