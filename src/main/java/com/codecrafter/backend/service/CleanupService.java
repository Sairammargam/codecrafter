package com.codecrafter.backend.service;

import com.codecrafter.backend.model.EC2Instance;
import com.codecrafter.backend.model.InstanceState;
import com.codecrafter.backend.repository.EC2InstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CleanupService {

    private final EC2InstanceRepository instanceRepository;
    private final EC2Service ec2Service;

    /**
     * Run every 5 minutes to check for idle instances
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void checkIdleInstances() {
        log.info("Checking for idle instances...");

        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(30);
        List<EC2Instance> idleInstances = instanceRepository
                .findByStateAndLastActivityBefore(InstanceState.RUNNING, cutoffTime);

        for (EC2Instance instance : idleInstances) {
            try {
                log.info("Stopping idle instance: {}", instance.getInstanceId());
                ec2Service.stopInstance(instance.getInstanceId());
            } catch (Exception e) {
                log.error("Failed to stop idle instance {}: {}", instance.getInstanceId(), e.getMessage());
            }
        }
    }

    /**
     * Run daily to cleanup terminated instances
     */
    @Scheduled(cron = "0 0 2 * * ?") // 2 AM daily
    public void cleanupTerminatedInstances() {
        log.info("Starting daily cleanup of terminated instances...");

        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(7);
        List<EC2Instance> oldTerminatedInstances = instanceRepository
                .findByStateAndLastActivityBefore(InstanceState.TERMINATED, cutoffTime);

        for (EC2Instance instance : oldTerminatedInstances) {
            try {
                log.info("Removing old terminated instance record: {}", instance.getInstanceId());
                instanceRepository.delete(instance);
            } catch (Exception e) {
                log.error("Failed to delete instance record {}: {}", instance.getInstanceId(), e.getMessage());
            }
        }

        // Also cleanup stopped instances older than 24 hours
        LocalDateTime stoppedCutoff = LocalDateTime.now().minusHours(24);
        List<EC2Instance> oldStoppedInstances = instanceRepository
                .findByStateAndLastActivityBefore(InstanceState.STOPPED, stoppedCutoff);

        for (EC2Instance instance : oldStoppedInstances) {
            try {
                log.info("Terminating old stopped instance: {}", instance.getInstanceId());
                ec2Service.terminateInstance(instance.getInstanceId());
            } catch (Exception e) {
                log.error("Failed to terminate old stopped instance {}: {}", instance.getInstanceId(), e.getMessage());
            }
        }
    }

    /**
     * Update instance activity timestamp
     */
    public void updateInstanceActivity(String instanceId) {
        instanceRepository.findByInstanceId(instanceId)
                .ifPresent(instance -> {
                    instance.setLastActivity(LocalDateTime.now());
                    instanceRepository.save(instance);
                });
    }

    /**
     * Sync instance states with AWS
     */
    @Scheduled(fixedRate = 120000) // 2 minutes
    public void syncInstanceStates() {
        log.debug("Syncing instance states with AWS...");

        List<EC2Instance> activeInstances = instanceRepository
                .findByState(InstanceState.RUNNING);

        activeInstances.addAll(instanceRepository.findByState(InstanceState.PENDING));
        activeInstances.addAll(instanceRepository.findByState(InstanceState.STOPPING));

        for (EC2Instance instance : activeInstances) {
            try {
                ec2Service.getInstanceStatus(instance.getInstanceId());
            } catch (Exception e) {
                log.error("Failed to sync instance state for {}: {}", instance.getInstanceId(), e.getMessage());
            }
        }
    }
}
