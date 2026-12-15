package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse.MemberSummary;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps {@link Project} persistence entities to {@link ProjectResponse} DTOs.
 */
@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        Long ownerDeveloperId = null;
        String ownerName = null;
        if (project.getProjectOwner() != null) {
            ownerDeveloperId = project.getProjectOwner().getId();
            ownerName = project.getProjectOwner().getName();
        }

        List<String> techStack = project.getTechStack() != null
                ? project.getTechStack().stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList())
                : List.of();

        List<MemberSummary> members = project.getMembers() != null
                ? project.getMembers().stream()
                    .map(this::toMemberSummary)
                    .collect(Collectors.toList())
                : List.of();

        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getProjectDescription(),
                ownerDeveloperId,
                ownerName,
                project.getGitHubUrl(),
                techStack,
                members,
                project.getProjectCreatedAt()
        );
    }

    private MemberSummary toMemberSummary(ProjectMember member) {
        return new MemberSummary(
                member.getDeveloper().getId(),
                member.getDeveloper().getName(),
                member.getRole().name(),
                member.getJoinedAt()
        );
    }
}
