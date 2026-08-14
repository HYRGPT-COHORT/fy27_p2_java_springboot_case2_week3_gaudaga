package com.gaudaga.its.issueservice.repository;

import com.gaudaga.its.issueservice.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Defines the contract for IssueRepo.
 */
@Repository
public interface IssueRepo extends JpaRepository<Issue, Long> {

    List<Issue> findByProjectId(Long projectId);

    List<Issue> findByProjectOwnerId(Long projectOwnerId);

    List<Issue> findByAssigneeId(Long assigneeId);
}
