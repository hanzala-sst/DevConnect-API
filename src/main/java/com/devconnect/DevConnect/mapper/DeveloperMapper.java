package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps {@link Developer} persistence entities to {@link DeveloperResponse} DTOs.
 */
@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer developer) {
        List<String> skills = developer.getSkills() != null
                ? developer.getSkills().stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList())
                : List.of();

        List<Long> ownedProjectIds = developer.getOwnedProjects() != null
                ? developer.getOwnedProjects().stream()
                    .map(Project::getProjectId)
                    .collect(Collectors.toList())
                : List.of();

        List<Long> joinedProjectIds = developer.getJoinedProjects() != null
                ? developer.getJoinedProjects().stream()
                    .map(pm -> pm.getProject().getProjectId())
                    .distinct()
                    .collect(Collectors.toList())
                : List.of();

        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getPhoneNumber(),
                developer.getEmail(),
                developer.getBio(),
                developer.getCity(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                developer.getYearsOfExperience(),
                skills,
                ownedProjectIds,
                joinedProjectIds,
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }
}
