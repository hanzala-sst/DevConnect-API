package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for creating a new Project (POST /api/v1/projects).
 */
public class CreateProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private Long ownerDeveloperId;
    private String gitHubUrl;
    private List<String> techStack;
    private List<Long> memberIds;

    public CreateProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerDeveloperId() {
        return ownerDeveloperId;
    }

    public void setOwnerDeveloperId(Long ownerDeveloperId) {
        this.ownerDeveloperId = ownerDeveloperId;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
