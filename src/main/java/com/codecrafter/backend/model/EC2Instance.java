package com.codecrafter.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ec2_instances")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EC2Instance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "instance_id", unique = true)
    private String instanceId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    private InstanceState state = InstanceState.PENDING;

    @Column(name = "public_ip")
    private String publicIp;

    @Column(name = "private_ip")
    private String privateIp;

    @Column(name = "ttyd_port")
    private Integer ttydPort = 7681;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "last_activity")
    private LocalDateTime lastActivity;

    @Column(name = "auto_shutdown_minutes")
    private Integer autoShutdownMinutes = 30;

    @Column(name = "ami_id")
    private String amiId;

    @Column(name = "instance_type")
    private String instanceType = "t3.micro";

    @Enumerated(EnumType.STRING)
    @Column(name = "playground_type")
    private PlaygroundType playgroundType = PlaygroundType.UBUNTU;

    @Column(name = "playground_name")
    private String playgroundName;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}




