package ch.bzz.controller;

import ch.bzz.data.Project;
import ch.bzz.repository.ProjectRepository;
import ch.bzz.security.JwtUtil;
import ch.bzz.generated.api.ProjectApi;
import ch.bzz.generated.model.LoginProject200Response;
import ch.bzz.generated.model.LoginRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Slf4j
public class ProjectApiController implements ProjectApi {

    private final ProjectRepository projectRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ProjectApiController(ProjectRepository projectRepository, JwtUtil jwtUtil) {
        this.projectRepository = projectRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public ResponseEntity<Void> createProject(LoginRequest loginRequest) {
        if (loginRequest == null || loginRequest.getProjectName() == null || loginRequest.getPassword() == null) {
            log.warn("createProject: missing fields");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        String projectName = loginRequest.getProjectName();
        if (projectRepository.findById(projectName).isPresent()) {
            log.info("createProject: project '{}' already exists", projectName);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        String hash = encoder.encode(loginRequest.getPassword());
        projectRepository.save(new Project(projectName, hash));
        log.info("createProject: project '{}' created", projectName);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<LoginProject200Response> loginProject(LoginRequest loginRequest) {
        if (loginRequest == null || loginRequest.getProjectName() == null || loginRequest.getPassword() == null) {
            log.warn("loginProject: missing fields");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        String projectName = loginRequest.getProjectName();
        Optional<Project> existing = projectRepository.findById(projectName);
        if (existing.isEmpty()) {
            log.warn("loginProject: project '{}' not found", projectName);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Project project = existing.get();
        if (!encoder.matches(loginRequest.getPassword(), project.getPasswordHash())) {
            log.warn("loginProject: invalid password for '{}'", projectName);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtUtil.generateToken(projectName);
        LoginProject200Response body = new LoginProject200Response();
        body.setToken(token);
        body.setProjectName(projectName);
        log.info("loginProject: '{}' logged in", projectName);
        return ResponseEntity.ok(body);
    }
}


