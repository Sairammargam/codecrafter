package com.codecrafter.backend.controller;


import com.codecrafter.backend.dto.InstanceRequest;
import com.codecrafter.backend.dto.InstanceResponse;
import com.codecrafter.backend.dto.PlaygroundRequest;
import com.codecrafter.backend.dto.PlaygroundResponse;
import com.codecrafter.backend.model.EC2Instance;
import com.codecrafter.backend.model.User;
import com.codecrafter.backend.repository.UserRepository;
import com.codecrafter.backend.service.EC2Service;
import com.codecrafter.backend.service.PlaygroundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EC2Controller {

    private final EC2Service ec2Service;
    private final UserRepository userRepository;
    private final PlaygroundService playgroundService;

    @PostMapping("/ec2/start")
    @PreAuthorize("hasRole('USER') or hasRole('MENTOR') or hasRole('ADMIN')")
    public ResponseEntity<?> startInstance(@RequestBody PlaygroundRequest request, Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            EC2Instance instance = ec2Service.startInstance(user.getId(), request.getPlaygroundType());
            return ResponseEntity.ok(convertToResponse(instance));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new InstanceResponse(null, "Failed to start instance: " + e.getMessage(), null, null, null, null, null, null));
        }
    }

    @PostMapping("/ec2/stop")
    @PreAuthorize("hasRole('USER') or hasRole('MENTOR') or hasRole('ADMIN')")
    public ResponseEntity<?> stopInstance(@RequestBody InstanceRequest request, Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Verify the instance belongs to the user (or user is admin)
            EC2Instance instance = ec2Service.getInstanceStatus(request.getInstanceId());
            if (instance == null) {
                return ResponseEntity.notFound().build();
            }

            if (!instance.getUserId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            ec2Service.stopInstance(request.getInstanceId());
            return ResponseEntity.ok(new InstanceResponse(null, "Instance stop initiated", null, null, null, null, null, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new InstanceResponse(null, "Failed to stop instance: " + e.getMessage(), null, null, null, null, null, null));
        }
    }

    @GetMapping("/ec2/status/{instanceId}")
    @PreAuthorize("hasRole('USER') or hasRole('MENTOR') or hasRole('ADMIN')")
    public ResponseEntity<?> getInstanceStatus(@PathVariable String instanceId, Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            EC2Instance instance = ec2Service.getInstanceStatus(instanceId);
            if (instance == null) {
                return ResponseEntity.notFound().build();
            }

            // Check ownership or admin role
            if (!instance.getUserId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            return ResponseEntity.ok(convertToResponse(instance));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new InstanceResponse(null, "Failed to get instance status: " + e.getMessage(), null, null, null, null, null, null));
        }
    }

    @GetMapping("/user/instances")
    @PreAuthorize("hasRole('USER') or hasRole('MENTOR') or hasRole('ADMIN')")
    public ResponseEntity<List<InstanceResponse>> getUserInstances(Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<EC2Instance> instances = ec2Service.getUserInstances(user.getId());
            List<InstanceResponse> responses = instances.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/admin/instances")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InstanceResponse>> getAllInstances() {
        try {
            List<EC2Instance> instances = ec2Service.getAllInstances();
            List<InstanceResponse> responses = instances.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/admin/instances/{instanceId}/terminate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> terminateInstance(@PathVariable String instanceId) {
        try {
            ec2Service.terminateInstance(instanceId);
            return ResponseEntity.ok(new InstanceResponse(null, "Instance termination initiated", null, null, null, null, null, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new InstanceResponse(null, "Failed to terminate instance: " + e.getMessage(), null, null, null, null, null, null));
        }
    }

    @GetMapping("/playgrounds")
    public ResponseEntity<List<PlaygroundResponse>> getAvailablePlaygrounds() {
        try {
            List<PlaygroundResponse> playgrounds = playgroundService.getAvailablePlaygrounds().stream()
                    .map(config -> new PlaygroundResponse(
                            config.getPlaygroundType().name(),
                            config.getPlaygroundType().getDisplayName(),
                            config.getDescription(),
                            config.getIconUrl(),
                            config.getDocumentationUrl(),
                            config.getEnabled(),
                            config.getMaxInstancesPerUser(),
                            config.getDefaultTimeoutMinutes()
                    ))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(playgrounds);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private InstanceResponse convertToResponse(EC2Instance instance) {
        return new InstanceResponse(
                instance.getInstanceId(),
                "Success",
                instance.getState().name(),
                instance.getPublicIp(),
                instance.getUserId(),
                instance.getPlaygroundType() != null ? instance.getPlaygroundType().name() : null,
                instance.getPlaygroundName(),
                instance.getTtydPort()
        );
    }
}


