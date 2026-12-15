package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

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

    public DeveloperResponse(
            Long id,
            String name,
            String phoneNumber,
            String email,
            String bio,
            String city,
            String githubUrl,
            String linkedInUrl,
            Double yearsOfExperience,
            List<String> skills,
            List<Long> ownedProjectIds,
            List<Long> joinedProjectIds,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.bio = bio;
        this.city = city;
        this.githubUrl = githubUrl;
        this.linkedInUrl = linkedInUrl;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = skills;
        this.ownedProjectIds = ownedProjectIds;
        this.joinedProjectIds = joinedProjectIds;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
