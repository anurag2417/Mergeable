package com.example.Mergeable.repository;

import com.example.Mergeable.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select p from Project p where exists (select s from Project p2 join p2.skills s where p2 = p and lower(s) = lower(:skill))")
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("select p from Project p where p.ownerId = :id or :id member of p.members")
    List<Project> findByDeveloperId(@Param("id") Long id);
}