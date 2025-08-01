package com.codecrafter.backend.repository;

import com.codecrafter.backend.model.EC2Instance;
import com.codecrafter.backend.model.InstanceState;
import com.codecrafter.backend.model.PlaygroundType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EC2InstanceRepository extends JpaRepository<EC2Instance, Long> {
    Optional<EC2Instance> findByInstanceId(String instanceId);
    List<EC2Instance> findByUserId(Long userId);
    Optional<EC2Instance> findByUserIdAndStateIn(Long userId, List<InstanceState> states);
    Optional<EC2Instance> findByUserIdAndPlaygroundTypeAndStateIn(Long userId, PlaygroundType playgroundType, List<InstanceState> states);
    long countByUserIdAndPlaygroundType(Long userId, PlaygroundType playgroundType);
    List<EC2Instance> findByUserIdAndPlaygroundType(Long userId, PlaygroundType playgroundType);
    List<EC2Instance> findByStateAndLastActivityBefore(InstanceState state, LocalDateTime cutoff);
    List<EC2Instance> findByState(InstanceState state);
}
