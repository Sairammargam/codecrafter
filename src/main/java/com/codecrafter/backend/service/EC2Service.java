package com.codecrafter.backend.service;



import com.codecrafter.backend.model.EC2Instance;
import com.codecrafter.backend.model.InstanceState;
import com.codecrafter.backend.model.PlaygroundConfiguration;
import com.codecrafter.backend.model.PlaygroundType;
import com.codecrafter.backend.repository.EC2InstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class EC2Service {

    private final Ec2Client ec2Client;
    private final EC2InstanceRepository instanceRepository;
    private final PlaygroundService playgroundService;

    @Value("${aws.ec2.ami-id}")
    private String amiId;

    @Value("${aws.ec2.instance-type}")
    private String instanceType;

    @Value("${aws.ec2.key-name}")
    private String keyName;

    @Value("${aws.ec2.security-group}")
    private String securityGroup;

    public EC2Instance startInstance(Long userId, PlaygroundType playgroundType) {
        try {
            // Get playground configuration
            PlaygroundConfiguration config = playgroundService.getPlaygroundConfigurationOrThrow(playgroundType);
            
            // Check if user already has a running instance of this playground type
            Optional<EC2Instance> existingInstance = instanceRepository
                    .findByUserIdAndPlaygroundTypeAndStateIn(userId, playgroundType, 
                            List.of(com.codecrafter.backend.model.InstanceState.RUNNING, com.codecrafter.backend.model.InstanceState.PENDING));

            if (existingInstance.isPresent()) {
                return existingInstance.get();
            }

            // Check if user has reached the maximum instances for this playground type
            long userInstanceCount = instanceRepository.countByUserIdAndPlaygroundType(userId, playgroundType);
            if (userInstanceCount >= config.getMaxInstancesPerUser()) {
                throw new RuntimeException("User has reached maximum instances for playground type: " + playgroundType);
            }

            RunInstancesRequest runRequest = RunInstancesRequest.builder()
                    .imageId(config.getAmiId())
                    .instanceType(InstanceType.fromValue(config.getInstanceType()))
                    .keyName(keyName)
                    .securityGroups(securityGroup)
                    .minCount(1)
                    .maxCount(1)
                    .userData(Base64.getEncoder().encodeToString(config.getUserDataScript().getBytes()))
                    .tagSpecifications(TagSpecification.builder()
                            .resourceType(ResourceType.INSTANCE)
                            .tags(Tag.builder()
                                            .key("Name")
                                            .value("CodeCrafter-" + playgroundType.name() + "-User-" + userId)
                                            .build(),
                                    Tag.builder()
                                            .key("UserId")
                                            .value(userId.toString())
                                            .build(),
                                    Tag.builder()
                                            .key("PlaygroundType")
                                            .value(playgroundType.name())
                                            .build(),
                                    Tag.builder()
                                            .key("Application")
                                            .value("CodeCrafter")
                                            .build())
                            .build())
                    .build();

            RunInstancesResponse response = ec2Client.runInstances(runRequest);
            Instance instance = response.instances().get(0);

            // Save instance to database
            EC2Instance ec2Instance = new EC2Instance();
            ec2Instance.setInstanceId(instance.instanceId());
            ec2Instance.setUserId(userId);
            ec2Instance.setPlaygroundType(playgroundType);
            ec2Instance.setPlaygroundName(playgroundType.getDisplayName());
            ec2Instance.setState(com.codecrafter.backend.model.InstanceState.PENDING);
            ec2Instance.setAmiId(config.getAmiId());
            ec2Instance.setInstanceType(config.getInstanceType());
            ec2Instance.setTtydPort(config.getTtydPort());
            ec2Instance.setAutoShutdownMinutes(config.getDefaultTimeoutMinutes());
            ec2Instance.setStartedAt(LocalDateTime.now());

            return instanceRepository.save(ec2Instance);

        } catch (Exception e) {
            log.error("Failed to start EC2 instance for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to start instance", e);
        }
    }

    public void stopInstance(String instanceId) {
        try {
            StopInstancesRequest stopRequest = StopInstancesRequest.builder()
                    .instanceIds(instanceId)
                    .build();

            ec2Client.stopInstances(stopRequest);

            // Update database
            Optional<EC2Instance> instance = instanceRepository.findByInstanceId(instanceId);
            if (instance.isPresent()) {
                instance.get().setState(com.codecrafter.backend.model.InstanceState.STOPPING);
                instanceRepository.save(instance.get());
            }

        } catch (Exception e) {
            log.error("Failed to stop EC2 instance {}: {}", instanceId, e.getMessage());
            throw new RuntimeException("Failed to stop instance", e);
        }
    }

    public void terminateInstance(String instanceId) {
        try {
            TerminateInstancesRequest terminateRequest = TerminateInstancesRequest.builder()
                    .instanceIds(instanceId)
                    .build();

            ec2Client.terminateInstances(terminateRequest);

            // Update database
            Optional<EC2Instance> instance = instanceRepository.findByInstanceId(instanceId);
            if (instance.isPresent()) {
                instance.get().setState(com.codecrafter.backend.model.InstanceState.TERMINATED);
                instanceRepository.save(instance.get());
            }

        } catch (Exception e) {
            log.error("Failed to terminate EC2 instance {}: {}", instanceId, e.getMessage());
            throw new RuntimeException("Failed to terminate instance", e);
        }
    }

    public EC2Instance getInstanceStatus(String instanceId) {
        try {
            DescribeInstancesRequest request = DescribeInstancesRequest.builder()
                    .instanceIds(instanceId)
                    .build();

            DescribeInstancesResponse response = ec2Client.describeInstances(request);

            Optional<EC2Instance> dbInstance = instanceRepository.findByInstanceId(instanceId);
            if (dbInstance.isPresent() && !response.reservations().isEmpty()) {
                Instance awsInstance = response.reservations().get(0).instances().get(0);

                EC2Instance instance = dbInstance.get();
                instance.setState(mapAwsStateToLocal(awsInstance.state().name()));
                instance.setPublicIp(awsInstance.publicIpAddress());
                instance.setPrivateIp(awsInstance.privateIpAddress());

                return instanceRepository.save(instance);
            }

            return dbInstance.orElse(null);

        } catch (Exception e) {
            log.error("Failed to get instance status {}: {}", instanceId, e.getMessage());
            throw new RuntimeException("Failed to get instance status", e);
        }
    }

    public List<EC2Instance> getUserInstances(Long userId) {
        return instanceRepository.findByUserId(userId);
    }

    public List<EC2Instance> getAllInstances() {
        return instanceRepository.findAll();
    }



    private com.codecrafter.backend.model.InstanceState mapAwsStateToLocal(InstanceStateName awsState) {
        return switch (awsState) {
            case PENDING -> com.codecrafter.backend.model.InstanceState.PENDING;
            case RUNNING -> com.codecrafter.backend.model.InstanceState.RUNNING;
            case STOPPING -> com.codecrafter.backend.model.InstanceState.STOPPING;
            case STOPPED -> com.codecrafter.backend.model.InstanceState.STOPPED;
            case TERMINATED -> com.codecrafter.backend.model.InstanceState.TERMINATED;
            default -> com.codecrafter.backend.model.InstanceState.ERROR;
        };
    }
}
