package com.codecrafter.backend.repository;

import com.codecrafter.backend.model.PlaygroundConfiguration;
import com.codecrafter.backend.model.PlaygroundType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaygroundConfigurationRepository extends JpaRepository<PlaygroundConfiguration, Long> {
    Optional<PlaygroundConfiguration> findByPlaygroundType(PlaygroundType playgroundType);
    List<PlaygroundConfiguration> findByEnabledTrue();
    boolean existsByPlaygroundType(PlaygroundType playgroundType);
} 