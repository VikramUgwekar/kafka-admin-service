package com.example.kafkaapp.web;

import com.example.kafkaapp.service.KafkaAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Kafka Admin", description = "Manage Kafka topics and consumer groups")
@RestController
@RequestMapping("/api")
public class KafkaController {
    private final KafkaAdminService kafkaAdminService;

    public KafkaController(KafkaAdminService kafkaAdminService) {
        this.kafkaAdminService = kafkaAdminService;
    }

    @Operation(summary = "List all topics")
    @GetMapping("/topics")
    public List<String> topics() throws Exception {
        return kafkaAdminService.listTopics();
    }

    @Operation(summary = "Create a new topic")
    @PostMapping("/topics")
    public ResponseEntity<String> createTopic(@Parameter(description = "Topic name") @RequestParam String name,
                                              @RequestParam(defaultValue = "1") int partitions,
                                              @RequestParam(defaultValue = "1") short replication) {
        try {
            kafkaAdminService.createTopic(name, partitions, replication);
            return ResponseEntity.ok("Topic created");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "List all consumer groups")
    @GetMapping("/consumers")
    public List<String> consumerGroups() throws Exception {
        return kafkaAdminService.listConsumerGroups();
    }

    @Operation(summary = "Create a consumer group")
    @PostMapping("/consumers")
    public ResponseEntity<String> createConsumerGroup(@Parameter(description = "Consumer group id") @RequestParam String groupId) {
        try {
            kafkaAdminService.createConsumerGroup(groupId);
            return ResponseEntity.ok("Consumer group created: " + groupId);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "Delete a topic")
    @DeleteMapping("/topics/{name}")
    public String deleteTopic(@PathVariable String name) throws Exception {
        kafkaAdminService.deleteTopic(name);
        return "Topic deleted: " + name;
    }

    @Operation(summary = "Describe a topic")
    @GetMapping("/topics/{name}")
    public Map<String, Object> describeTopic(@PathVariable String name) throws Exception {
        return kafkaAdminService.describeTopic(name);
    }

    @Operation(summary = "Describe consumer group")
    @GetMapping("/consumers/{groupId}")
    public Map<String, Object> describeConsumerGroup(@PathVariable String groupId) throws Exception {
        return kafkaAdminService.describeConsumerGroup(groupId);
    }

    @Operation(summary = "Cluster Info")
    @GetMapping("/cluster")
    public Map<String, Object> clusterInfo() throws Exception {
        return kafkaAdminService.clusterInfo();
    }

}
