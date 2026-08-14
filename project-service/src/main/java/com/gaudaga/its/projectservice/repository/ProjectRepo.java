package com.gaudaga.its.projectservice.repository;

import com.gaudaga.its.projectservice.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Defines the contract for ProjectRepo.
 */
@Repository
public interface ProjectRepo extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectName(String projectName);

    List<Project> findByProjectOwnerId(Long projectOwnerId);

    boolean existsByProjectName(String projectName);
}
