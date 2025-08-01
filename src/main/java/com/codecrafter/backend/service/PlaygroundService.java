package com.codecrafter.backend.service;

import com.codecrafter.backend.model.PlaygroundConfiguration;
import com.codecrafter.backend.model.PlaygroundType;
import com.codecrafter.backend.repository.PlaygroundConfigurationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaygroundService {

    private final PlaygroundConfigurationRepository playgroundConfigRepository;

    @PostConstruct
    public void initializeDefaultConfigurations() {
        for (PlaygroundType type : PlaygroundType.values()) {
            if (!playgroundConfigRepository.existsByPlaygroundType(type)) {
                PlaygroundConfiguration config = createDefaultConfiguration(type);
                playgroundConfigRepository.save(config);
                log.info("Created default configuration for playground type: {}", type);
            }
        }
    }

    public List<PlaygroundConfiguration> getAvailablePlaygrounds() {
        return playgroundConfigRepository.findByEnabledTrue();
    }

    public Optional<PlaygroundConfiguration> getPlaygroundConfiguration(PlaygroundType type) {
        return playgroundConfigRepository.findByPlaygroundType(type);
    }

    public PlaygroundConfiguration getPlaygroundConfigurationOrThrow(PlaygroundType type) {
        return playgroundConfigRepository.findByPlaygroundType(type)
                .orElseThrow(() -> new RuntimeException("Playground configuration not found for type: " + type));
    }

    private PlaygroundConfiguration createDefaultConfiguration(PlaygroundType type) {
        PlaygroundConfiguration config = new PlaygroundConfiguration();
        config.setPlaygroundType(type);
        config.setEnabled(true);
        config.setTtydPort(7681);
        config.setMaxInstancesPerUser(1);
        config.setDefaultTimeoutMinutes(30);

        switch (type) {
            case UBUNTU:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createUbuntuUserDataScript());
                config.setDescription("Ubuntu 22.04 LTS with development tools");
                break;
            case KUBERNETES:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.medium");
                config.setUserDataScript(createKubernetesUserDataScript());
                config.setDescription("Kubernetes cluster with kubectl and helm");
                break;
            case DOCKER:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.small");
                config.setUserDataScript(createDockerUserDataScript());
                config.setDescription("Docker environment with docker-compose");
                break;
            case PYTHON:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createPythonUserDataScript());
                config.setDescription("Python development environment with pip and virtualenv");
                break;
            case NODEJS:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createNodeJsUserDataScript());
                config.setDescription("Node.js environment with npm and yarn");
                break;
            case JAVA:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.small");
                config.setUserDataScript(createJavaUserDataScript());
                config.setDescription("Java development environment with Maven and Gradle");
                break;
            case GO:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createGoUserDataScript());
                config.setDescription("Go development environment with Go modules");
                break;
            case RUST:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.small");
                config.setUserDataScript(createRustUserDataScript());
                config.setDescription("Rust development environment with Cargo");
                break;
            case PHP:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createPhpUserDataScript());
                config.setDescription("PHP development environment with Composer");
                break;
            case RUBY:
                config.setAmiId("ami-0abcdef1234567890"); // Ubuntu 22.04 LTS
                config.setInstanceType("t3.micro");
                config.setUserDataScript(createRubyUserDataScript());
                config.setDescription("Ruby development environment with Bundler");
                break;
        }

        return config;
    }

    private String createUbuntuUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createKubernetesUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop docker.io
                
                # Install kubectl
                curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
                chmod +x kubectl
                mv kubectl /usr/local/bin/
                
                # Install minikube
                curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
                chmod +x minikube-linux-amd64
                mv minikube-linux-amd64 /usr/local/bin/minikube
                
                # Install helm
                curl https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash
                
                # Start minikube
                minikube start --driver=docker
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createDockerUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop
                
                # Install Docker
                curl -fsSL https://get.docker.com -o get-docker.sh
                sh get-docker.sh
                usermod -aG docker ubuntu
                
                # Install docker-compose
                curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
                chmod +x /usr/local/bin/docker-compose
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createPythonUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop python3 python3-pip python3-venv
                
                # Install Python packages
                pip3 install --upgrade pip
                pip3 install virtualenv jupyter notebook ipython
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createNodeJsUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop
                
                # Install Node.js
                curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
                apt-get install -y nodejs
                
                # Install yarn
                npm install -g yarn
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createJavaUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop openjdk-17-jdk
                
                # Install Maven
                apt-get install -y maven
                
                # Install Gradle
                wget https://services.gradle.org/distributions/gradle-8.4-bin.zip
                unzip gradle-8.4-bin.zip
                mv gradle-8.4 /opt/gradle
                echo 'export PATH=$PATH:/opt/gradle/bin' >> /home/ubuntu/.bashrc
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createGoUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop
                
                # Install Go
                wget https://go.dev/dl/go1.21.0.linux-amd64.tar.gz
                tar -C /usr/local -xzf go1.21.0.linux-amd64.tar.gz
                echo 'export PATH=$PATH:/usr/local/go/bin' >> /home/ubuntu/.bashrc
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createRustUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop build-essential
                
                # Install Rust
                curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y
                echo 'source $HOME/.cargo/env' >> /home/ubuntu/.bashrc
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createPhpUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop php php-cli php-mysql php-pgsql php-sqlite3 php-xml php-mbstring php-curl php-zip
                
                # Install Composer
                curl -sS https://getcomposer.org/installer | php
                mv composer.phar /usr/local/bin/composer
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }

    private String createRubyUserDataScript() {
        return """
                #!/bin/bash
                apt-get update -y
                apt-get install -y git curl wget vim nano htop ruby ruby-dev build-essential
                
                # Install Bundler
                gem install bundler
                
                # Install ttyd
                wget https://github.com/tsl0922/ttyd/releases/download/1.7.3/ttyd.x86_64
                chmod +x ttyd.x86_64
                mv ttyd.x86_64 /usr/local/bin/ttyd
                
                # Create ttyd service
                cat > /etc/systemd/system/ttyd.service << EOF
                [Unit]
                Description=ttyd terminal server
                After=network.target
                
                [Service]
                Type=simple
                User=ubuntu
                ExecStart=/usr/local/bin/ttyd -p 7681 -i lo bash
                Restart=always
                
                [Install]
                WantedBy=multi-user.target
                EOF
                
                systemctl enable ttyd
                systemctl start ttyd
                
                # Auto shutdown after 30 minutes of inactivity
                echo '*/5 * * * * /usr/local/bin/check_activity.sh' | crontab -
                
                cat > /usr/local/bin/check_activity.sh << 'EOF'
                #!/bin/bash
                IDLE_TIME=$(who -u | awk '{print $6}' | grep -E '^[0-9]+:[0-9]+$' | wc -l)
                if [ $IDLE_TIME -eq 0 ]; then
                    LAST_ACTIVITY=$(last -n 1 | head -n 1 | awk '{print $4, $5, $6}')
                    if [ -z "$LAST_ACTIVITY" ] || [ $(date -d "$LAST_ACTIVITY" +%s 2>/dev/null || echo 0) -lt $(date -d "30 minutes ago" +%s) ]; then
                        shutdown -h now
                    fi
                fi
                EOF
                
                chmod +x /usr/local/bin/check_activity.sh
                """;
    }
} 