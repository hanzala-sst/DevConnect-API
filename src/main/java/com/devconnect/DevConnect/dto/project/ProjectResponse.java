package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Project data returned by the API.
 * Represents owner and members via bounded summaries rather than nested entity graphs.
 */
public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private Long ownerDeveloperId;
    private String ownerName;
    private String gitHubUrl;
    private List<String> techStack;
    private List<MemberSummary> members;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {}

    public ProjectResponse(
            Long projectId,
            String projectTitle,
            String projectDescription,
            Long ownerDeveloperId,
            String ownerName,
            String gitHubUrl,
            List<String> techStack,
            List<MemberSummary> members,
            LocalDateTime projectCreatedAt) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.projectDescription = projectDescription;
        this.ownerDeveloperId = ownerDeveloperId;
        this.ownerName = ownerName;
        this.gitHubUrl = gitHubUrl;
        this.techStack = techStack;
        this.members = members;
        this.projectCreatedAt = projectCreatedAt;
    }

    public static class MemberSummary {
        private Long developerId;
        private String developerName;
        private String role;
        private LocalDateTime joinedAt;

        public MemberSummary() {}

        public MemberSummary(Long developerId, String developerName, String role, LocalDateTime joinedAt) {
            this.developerId = developerId;
            this.developerName = developerName;
            this.role = role;
            this.joinedAt = joinedAt;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public String getRole() {
            return role;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public Long getOwnerDeveloperId() {
        return ownerDeveloperId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public List<MemberSummary> getMembers() {
        return members;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }
}
