package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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

    public static class MemberSummary {
        private Long developerId;
        private String developerName;
        private ProjectMemberRole role;
        private LocalDateTime joinedAt;

        public MemberSummary() {}

        public static MemberSummary from(ProjectMember member) {
            MemberSummary summary = new MemberSummary();
            summary.developerId = member.getDeveloper().getId();
            summary.developerName = member.getDeveloper().getName();
            summary.role = member.getRole();
            summary.joinedAt = member.getJoinedAt();
            return summary;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public ProjectMemberRole getRole() {
            return role;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
    }

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.projectId = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.projectDescription = project.getProjectDescription();
        if (project.getProjectOwner() != null) {
            response.ownerDeveloperId = project.getProjectOwner().getId();
            response.ownerName = project.getProjectOwner().getName();
        }
        response.gitHubUrl = project.getGitHubUrl();

        response.techStack = project.getTechStack() != null
                ? project.getTechStack().stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList())
                : List.of();

        response.members = project.getMembers() != null
                ? project.getMembers().stream()
                    .map(MemberSummary::from)
                    .collect(Collectors.toList())
                : List.of();

        response.projectCreatedAt = project.getProjectCreatedAt();
        return response;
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
