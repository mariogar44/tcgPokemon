package com.tcg.platform.project.service;

import com.tcg.platform.auth.entity.User;
import com.tcg.platform.auth.repository.UserRepository;
import com.tcg.platform.exception.AccessDeniedException;
import com.tcg.platform.exception.ResourceNotFoundException;
import com.tcg.platform.project.dto.ProjectRequest;
import com.tcg.platform.project.dto.ProjectResponse;
import com.tcg.platform.project.entity.Project;
import com.tcg.platform.project.entity.ProjectStatus;
import com.tcg.platform.project.repository.ProjectRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado con id " + id));
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request, Authentication authentication) {
        User owner = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Project project = new Project(
            request.name(),
            request.description(),
            parseStatus(request.status()),
            owner
        );
        project.getMembers().add(owner);
        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request, Authentication authentication) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado con id " + id));

        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = project.getOwner().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("No tienes permiso para editar este proyecto");
        }

        project.setName(request.name());
        project.setDescription(request.description());
        project.setStatus(parseStatus(request.status()));
        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado con id " + id));

        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = project.getOwner().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("No tienes permiso para eliminar este proyecto");
        }

        projectRepository.delete(project);
    }

    private ProjectStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return ProjectStatus.ACTIVE;
        }
        try {
            return ProjectStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ProjectStatus.ACTIVE;
        }
    }

    private ProjectResponse toResponse(Project project) {
        List<String> memberUsernames = project.getMembers().stream()
            .map(User::getUsername)
            .collect(Collectors.toList());
        return new ProjectResponse(
            project.getId(),
            project.getName(),
            project.getDescription(),
            project.getStatus().name(),
            project.getOwner().getUsername(),
            memberUsernames,
            project.getCreatedAt()
        );
    }
}
