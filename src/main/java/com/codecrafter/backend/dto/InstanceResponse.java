package com.codecrafter.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InstanceResponse {
    private String instanceId;
    private String message;
    private String state;
    private String publicIp;
    private Long userId;
    private String playgroundType;
    private String playgroundName;
    private Integer ttydPort;
}
