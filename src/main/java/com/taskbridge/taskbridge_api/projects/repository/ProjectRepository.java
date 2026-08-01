package com.taskbridge.taskbridge_api.projects.repository;

import com.taskbridge.taskbridge_api.projects.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Persistence repository for project entities.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Finds projects for a specific tenant.
     *
     * @param organisationId tenant identifier
     * @return projects belonging to the tenant
     */
    List<Project> findByOrganisationId(String organisationId);

    /**
     * Finds projects for a specific tenant and team.
     *
     * @param organisationId tenant identifier
     * @param teamId team identifier
     * @return matching projects
     */
    List<Project> findByOrganisationIdAndTeamId(String organisationId, String teamId);

    /**
     * Finds a project by identifier and tenant.
     *
     * @param id project identifier
     * @param organisationId tenant identifier
     * @return the matching project if present
     */
    Optional<Project> findByIdAndOrganisationId(Long id, String organisationId);
}
