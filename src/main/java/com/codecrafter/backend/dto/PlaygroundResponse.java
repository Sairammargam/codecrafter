package com.codecrafter.backend.dto;

import com.codecrafter.backend.model.PlaygroundType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PlaygroundResponse {
    private String playgroundType;
    private String displayName;
    private String description;
    private String iconUrl;
    private String documentationUrl;
    private Boolean enabled;
    private Integer maxInstancesPerUser;
    private Integer defaultTimeoutMinutes;
} 