package com.example.Mergeable.service.Impl;

import com.example.Mergeable.model.Project;
import com.example.Mergeable.repository.ProjectRepository;
import com.example.Mergeable.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository repository;

    public ProjectServiceImpl(ProjectRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Project> getAllProjects() {
        return repository.findAll();
    }

    @Override
    public Project getProjectById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) throw invalid();
        return repository.findBySkill(skill);
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        return repository.findByDeveloperId(id);
    }

    @Override
    public Project createProject(Project project) {
        if (project.getProjectId() != null || project.getCreatedAt() != null || project.getUpdatedAt() != null) throw invalid();
        validate(project);
        return repository.save(project);
    }

    @Override
    @Transactional
    public Project replaceProject(Long id, Project project) {
        Project existing = getProjectById(id);
        if (existing == null) return null;
        if (project.getProjectId() != null && !id.equals(project.getProjectId())) throw invalid();
        if (project.getCreatedAt() != null || project.getUpdatedAt() != null) throw invalid();
        validate(project);
        copy(project, existing);
        return repository.saveAndFlush(existing);
    }

    @Override
    @Transactional
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project existing = getProjectById(id);
        if (existing == null) return null;
        Project candidate = new Project();
        copy(existing, candidate);
        updatedValues.forEach((key, value) -> {
            switch (key) {
                case "projectTitle" -> candidate.setProjectTitle(string(value, false));
                case "description" -> candidate.setDescription(string(value, true));
                case "githubUrl" -> candidate.setGithubUrl(string(value, true));
                case "ownerId" -> candidate.setOwnerId(id(value));
                case "skills" -> {
                    if (!(value instanceof List<?> list)) throw invalid();
                    List<String> skills = new ArrayList<>();
                    for (Object item : list) skills.add(string(item, false));
                    candidate.setSkills(skills);
                }
                case "members" -> {
                    if (!(value instanceof List<?> list)) throw invalid();
                    List<Long> members = new ArrayList<>();
                    for (Object item : list) members.add(id(item));
                    candidate.setMembers(members);
                }
                default -> throw invalid();
            }
        });
        validate(candidate);
        copy(candidate, existing);
        return repository.saveAndFlush(existing);
    }

    private static void validate(Project project) {
        if (project.getProjectTitle() == null || project.getProjectTitle().isBlank()
                || project.getOwnerId() == null || project.getOwnerId() <= 0
                || project.getSkills() == null || project.getMembers() == null
                || project.getSkills().stream().anyMatch(s -> s == null || s.isBlank())
                || project.getMembers().stream().anyMatch(id -> id == null || id <= 0)) throw invalid();
    }

    private static void copy(Project source, Project target) {
        target.setProjectTitle(source.getProjectTitle());
        target.setDescription(source.getDescription());
        target.setOwnerId(source.getOwnerId());
        target.setGithubUrl(source.getGithubUrl());
        target.setSkills(source.getSkills() == null ? null : new ArrayList<>(source.getSkills()));
        target.setMembers(source.getMembers() == null ? null : new ArrayList<>(source.getMembers()));
    }

    private static String string(Object value, boolean nullable) {
        if (value == null && nullable) return null;
        if (!(value instanceof String text)) throw invalid();
        return text;
    }

    private static Long id(Object value) {
        if (!(value instanceof Integer || value instanceof Long)) throw invalid();
        long result = ((Number) value).longValue();
        if (result <= 0) throw invalid();
        return result;
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid project data");
    }
}