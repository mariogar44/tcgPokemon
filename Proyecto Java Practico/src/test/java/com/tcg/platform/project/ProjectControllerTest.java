package com.tcg.platform.project;

import com.tcg.platform.auth.entity.Role;
import com.tcg.platform.auth.entity.User;
import com.tcg.platform.auth.repository.UserRepository;
import com.tcg.platform.project.dto.ProjectRequest;
import com.tcg.platform.project.entity.Project;
import com.tcg.platform.project.entity.ProjectStatus;
import com.tcg.platform.project.repository.ProjectRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "juan", roles = "MEMBER")
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void setUp() {
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createProjectShouldSucceedForAuthenticatedUser() throws Exception {
        User owner = userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        ProjectRequest request = new ProjectRequest("Proyecto A", "Descripción", "ACTIVE");

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Proyecto A"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void listProjectsShouldReturnAllProjects() throws Exception {
        User owner = userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        projectRepository.save(new Project("Proyecto A", "Desc", ProjectStatus.ACTIVE, owner));
        projectRepository.save(new Project("Proyecto B", "Desc", ProjectStatus.ARCHIVED, owner));

        mockMvc.perform(get("/api/projects"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getProjectByIdShouldReturnProject() throws Exception {
        User owner = userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        Project project = projectRepository.save(new Project("Proyecto A", "Desc", ProjectStatus.ACTIVE, owner));

        mockMvc.perform(get("/api/projects/{id}", project.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Proyecto A"));
    }

    @Test
    void updateProjectShouldSucceedForOwner() throws Exception {
        User owner = userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        Project project = projectRepository.save(new Project("Proyecto A", "Desc", ProjectStatus.ACTIVE, owner));
        ProjectRequest request = new ProjectRequest("Proyecto Actualizado", "Nueva desc", "ARCHIVED");

        mockMvc.perform(put("/api/projects/{id}", project.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Proyecto Actualizado"))
            .andExpect(jsonPath("$.status").value("ARCHIVED"));
    }

    @Test
    void deleteProjectShouldSucceedForOwner() throws Exception {
        User owner = userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        Project project = projectRepository.save(new Project("Proyecto A", "Desc", ProjectStatus.ACTIVE, owner));

        mockMvc.perform(delete("/api/projects/{id}", project.getId()))
            .andExpect(status().isNoContent());
    }

    @Test
    void getNonExistentProjectShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/projects/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}
