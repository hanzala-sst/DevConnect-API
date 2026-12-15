package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(projectMapper::toResponse);
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findBySkill(skill)
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request.getOwnerDeveloperId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerDeveloperId is required");
        }
        Developer owner = developerRepository.findById(request.getOwnerDeveloperId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Owner developer not found with id: " + request.getOwnerDeveloperId()));

        if (request.getProjectTitle() != null
                && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(
                        request.getProjectTitle(), owner.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Project '" + request.getProjectTitle() + "' already exists for this owner");
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwner(owner);
        project.setGitHubUrl(request.getGitHubUrl());
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));

        ProjectMember ownerMember = new ProjectMember();
        ownerMember.setProject(project);
        ownerMember.setDeveloper(owner);
        ownerMember.setRole(ProjectMemberRole.ADMIN);
        project.getMembers().add(ownerMember);

        if (request.getMemberIds() != null) {
            Set<Long> addedDeveloperIds = new HashSet<>();
            addedDeveloperIds.add(owner.getId());
            for (Long memberId : request.getMemberIds()) {
                if (memberId == null || !addedDeveloperIds.add(memberId)) {
                    continue;
                }
                Developer memberDev = developerRepository.findById(memberId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Member developer not found with id: " + memberId));
                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(memberDev);
                member.setRole(ProjectMemberRole.MEMBER);
                project.getMembers().add(member);
            }
        }

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));

        Developer oldOwner = project.getProjectOwner();
        Developer newOwner = oldOwner;
        if (request.getOwnerDeveloperId() != null
                && !request.getOwnerDeveloperId().equals(oldOwner.getId())) {
            newOwner = developerRepository.findById(request.getOwnerDeveloperId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Owner developer not found with id: " + request.getOwnerDeveloperId()));
        }

        validateUniqueTitleForUpdate(project, request.getProjectTitle(), newOwner.getId());

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwner(newOwner);
        syncOwnerMembership(project, oldOwner, newOwner);
        project.setGitHubUrl(request.getGitHubUrl());
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));

        Developer oldOwner = project.getProjectOwner();
        Developer targetOwner = oldOwner;
        if (request.getOwnerDeveloperId() != null
                && !request.getOwnerDeveloperId().equals(oldOwner.getId())) {
            targetOwner = developerRepository.findById(request.getOwnerDeveloperId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Owner developer not found with id: " + request.getOwnerDeveloperId()));
        }

        String targetTitle = request.getProjectTitle() != null
                ? request.getProjectTitle()
                : project.getProjectTitle();
        validateUniqueTitleForUpdate(project, targetTitle, targetOwner.getId());

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }
        project.setProjectOwner(targetOwner);
        syncOwnerMembership(project, oldOwner, targetOwner);
        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getTechStack() != null) {
            project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        }

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    private void syncOwnerMembership(Project project, Developer oldOwner, Developer newOwner) {
        if (oldOwner.getId().equals(newOwner.getId())) {
            return;
        }
        ProjectMember newOwnerMember = null;
        for (ProjectMember member : project.getMembers()) {
            Long memberId = member.getDeveloper().getId();
            if (memberId.equals(oldOwner.getId())) {
                member.setRole(ProjectMemberRole.MEMBER);
            } else if (memberId.equals(newOwner.getId())) {
                newOwnerMember = member;
            }
        }
        if (newOwnerMember != null) {
            newOwnerMember.setRole(ProjectMemberRole.ADMIN);
        } else {
            ProjectMember added = new ProjectMember();
            added.setProject(project);
            added.setDeveloper(newOwner);
            added.setRole(ProjectMemberRole.ADMIN);
            project.getMembers().add(added);
        }
    }

    private void validateUniqueTitleForUpdate(Project existing, String newTitle, Long newOwnerId) {
        boolean titleChanged = newTitle != null && !newTitle.equalsIgnoreCase(existing.getProjectTitle());
        boolean ownerChanged = !newOwnerId.equals(existing.getProjectOwner().getId());
        if ((titleChanged || ownerChanged)
                && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(newTitle, newOwnerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Project '" + newTitle + "' already exists for this owner");
        }
    }
}
