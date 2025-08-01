package com.codecrafter.backend.dto;

import com.codecrafter.backend.model.PlaygroundType;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class PlaygroundRequest {
    @NotNull
    private PlaygroundType playgroundType;
} 