package com.example.Mergeable.controller;

import com.example.Mergeable.model.Developer;
import com.example.Mergeable.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<Developer>> getDevelopers() {
        List<Developer> allDevelopers = developerService.getAllDevelopers();

        if(allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id) {
        Optional<Developer> developer = developerService.getDeveloperById(id);

        if(developer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Developer>> getDeveloperBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "10") int count) {

        if (count < 1 || count > 100 || skill.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        List<Developer> developers = developerService.getDevelopersBySkill(skill, name, count);
        if(developers == null || developers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developers);
    }

    @PostMapping
    public ResponseEntity<Developer> createDeveloper(@RequestBody Developer developer) {

        if (developer.getDeveloperId() != null || developer.getName() == null || developer.getName().isBlank()
                || developer.getEmail() == null || developer.getEmail().isBlank()
                || developer.getPhoneNumber() == null || developer.getPhoneNumber().isBlank()
                || developer.getBio() == null || developer.getBio().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Developer newDeveloper = developerService.createDeveloper(developer);

        if(newDeveloper == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new Developer());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
    }
}