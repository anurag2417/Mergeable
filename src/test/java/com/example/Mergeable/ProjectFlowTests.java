package com.example.Mergeable;

import com.example.Mergeable.model.Project;
import com.example.Mergeable.repository.ProjectRepository;
import com.example.Mergeable.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProjectFlowTests {
    @Autowired ProjectService service;
    @Autowired ProjectRepository repository;

    @Test
    void persistsAndSearchesBySkillAndOwnerOrMember() {
        Project project = project();
        project = service.createProject(project);
        Long id = project.getProjectId();
        assertNotNull(id);
        assertNotNull(project.getCreatedAt());
        assertNotNull(project.getUpdatedAt());
        assertEquals(id, service.getProjectById(id).getProjectId());
        assertTrue(service.getAllProjects().stream().anyMatch(p -> p.getProjectId().equals(id)));
        assertEquals(1, service.getProjectsBySkill("java").size());
        assertEquals(1, service.getProjectsByDeveloperId(1L).size());
        assertEquals(1, service.getProjectsByDeveloperId(2L).size());
        assertTrue(service.getProjectsByDeveloperId(3L).isEmpty());
    }

    @Test
    void rejectsInvalidPatchWithoutPartialWritesAndProtectsId() {
        Project project = service.createProject(project());
        Long id = project.getProjectId();
        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("projectTitle", "Changed");
        patch.put("members", List.of("invalid"));
        assertThrows(ResponseStatusException.class, () -> service.updateProject(id, patch));
        assertEquals("Original", repository.findById(id).orElseThrow().getProjectTitle());
        assertThrows(ResponseStatusException.class, () -> service.updateProject(id, Map.of("projectId", 42)));
        Project replacement = project();
        replacement.setProjectId(42L);
        assertThrows(ResponseStatusException.class, () -> service.replaceProject(id, replacement));
        assertEquals(id, service.updateProject(id, Map.of("projectTitle", "Updated")).getProjectId());
        assertEquals("Updated", repository.findById(id).orElseThrow().getProjectTitle());
    }

    private Project project() {
        Project project = new Project();
        project.setProjectTitle("Original");
        project.setOwnerId(1L);
        project.setSkills(List.of("Java"));
        project.setMembers(List.of(1L, 2L));
        return project;
    }
}