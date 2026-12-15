package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO for Developer data returned by the API.
 * Excludes persistence entity graphs and represents related records by ID or name.
 */
public class DeveloperResponse {

    private Long id;
    private String name;
    private String phoneNumber;
    private String email;
    private String bio;
    private String city;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;
    private List<String> skills;
    private List<Long> ownedProjectIds;
    private List<Long> joinedProjectIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponse() {}

    public static DeveloperResponse from(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.id = developer.getId();
        response.name = developer.getName();
        response.phoneNumber = developer.getPhoneNumber();
        response.email = developer.getEmail();
        response.bio = developer.getBio();
        response.city = developer.getCity();
        response.githubUrl = developer.getGithubInURL();
        response.linkedInUrl = developer.getLinkedInURL();
        response.yearsOfExperience = developer.getYearsOfExperience();

        response.skills = developer.getSkills() != null
                ? developer.getSkills().stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList())
                : List.of();

        response.ownedProjectIds = developer.getOwnedProjects() != null
                ? developer.getOwnedProjects().stream()
                    .map(Project::getProjectId)
                    .collect(Collectors.toList())
                : List.of();

        response.joinedProjectIds = developer.getJoinedProjects() != null
                ? developer.getJoinedProjects().stream()
                    .map(pm -> pm.getProject().getProjectId())
                    .distinct()
                    .collect(Collectors.toList())
                : List.of();

        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<Long> getOwnedProjectIds() {
        return ownedProjectIds;
    }

    public List<Long> getJoinedProjectIds() {
        return joinedProjectIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
