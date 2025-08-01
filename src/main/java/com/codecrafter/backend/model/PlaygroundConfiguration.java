package com.codecrafter.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "playground_configurations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaygroundConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private PlaygroundType playgroundType;

    @Column(nullable = false)
    private String amiId;

    @Column(nullable = false)
    private String instanceType;

    @Column(nullable = false)
    private String userDataScript;

    @Column(nullable = false)
    private Integer ttydPort = 7681;

    @Column(nullable = false)
    private Integer maxInstancesPerUser = 1;

    @Column(nullable = false)
    private Integer defaultTimeoutMinutes = 30;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column
    private String description;

    @Column
    private String iconUrl;

    @Column
    private String documentationUrl;
} 