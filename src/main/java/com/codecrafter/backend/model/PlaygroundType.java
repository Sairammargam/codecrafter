package com.codecrafter.backend.model;

public enum PlaygroundType {
    UBUNTU("Ubuntu", "Ubuntu 22.04 LTS with development tools"),
    KUBERNETES("Kubernetes", "Kubernetes cluster with kubectl and helm"),
    DOCKER("Docker", "Docker environment with docker-compose"),
    PYTHON("Python", "Python development environment with pip and virtualenv"),
    NODEJS("Node.js", "Node.js environment with npm and yarn"),
    JAVA("Java", "Java development environment with Maven and Gradle"),
    GO("Go", "Go development environment with Go modules"),
    RUST("Rust", "Rust development environment with Cargo"),
    PHP("PHP", "PHP development environment with Composer"),
    RUBY("Ruby", "Ruby development environment with Bundler");

    private final String displayName;
    private final String description;

    PlaygroundType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
} 