package com.codecrafter.backend.controller;

import com.codecrafter.backend.service.CleanupService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class TerminalWebSocketController {

    private final CleanupService cleanupService;

    @MessageMapping("/terminal/{instanceId}/activity")
    @SendTo("/topic/terminal/{instanceId}/status")
    public String handleTerminalActivity(@DestinationVariable String instanceId) {
        // Update last activity timestamp
        cleanupService.updateInstanceActivity(instanceId);
        return "Activity recorded for instance: " + instanceId;
    }
}

