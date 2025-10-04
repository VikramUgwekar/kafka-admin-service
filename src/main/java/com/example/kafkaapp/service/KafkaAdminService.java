package com.example.kafkaapp.service;

import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.TopicPartitionInfo;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Service for managing Kafka topics and consumer groups using the Kafka AdminClient API.
 * Provides methods to create topics, list topics, list consumer groups, and create consumer groups.
 */
@Service
public class KafkaAdminService {

    private final AdminClient adminClient;

    public KafkaAdminService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    public void createTopic(String name, int partitions, short replicationFactor) throws Exception {
        NewTopic newTopic = new NewTopic(name, partitions, replicationFactor);
        CreateTopicsResult result = adminClient.createTopics(Collections.singleton(newTopic));
        result.all().get();
    }

    public List<String> listTopics() throws Exception {
        return new ArrayList<>(adminClient.listTopics(new ListTopicsOptions().listInternal(false)).names().get());
    }

    public List<String> listConsumerGroups() throws Exception {
        Collection<ConsumerGroupListing> groups = adminClient.listConsumerGroups().all().get();
        return groups.stream().map(ConsumerGroupListing::groupId).collect(Collectors.toList());
    }

    public void createConsumerGroup(String groupId) throws Exception {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singleton("__consumer_offsets"));
            consumer.poll(Duration.ofMillis(100));
        }
    }

    // Delete a topic
    public void deleteTopic(String topic) throws ExecutionException, InterruptedException {
        adminClient.deleteTopics(Collections.singletonList(topic)).all().get();
    }

    // Describe a topic
    public Map<String, Object> describeTopic(String topic) throws ExecutionException, InterruptedException {
        Map<String, Object> details = new HashMap<>();
        TopicDescription desc = adminClient.describeTopics(Collections.singletonList(topic))
                .all().get().get(topic);
        details.put("name", desc.name());
        details.put("partitions", desc.partitions().size());

        List<Map<String, Object>> partitions = desc.partitions().stream()
                .map(p -> {
                    Map<String, Object> pd = new HashMap<>();
                    pd.put("id", p.partition());
                    pd.put("leader", p.leader().id());
                    pd.put("replicas", p.replicas().stream().map(Node::id).collect(Collectors.toList()));
                    pd.put("isr", p.isr().stream().map(Node::id).collect(Collectors.toList()));
                    return pd;
                }).collect(Collectors.toList());

        details.put("partitionDetails", partitions);
        return details;
    }

    // Describe consumer group
    public Map<String, Object> describeConsumerGroup(String groupId) throws ExecutionException, InterruptedException {
        Map<String, Object> details = new HashMap<>();
        ConsumerGroupDescription desc = adminClient.describeConsumerGroups(Collections.singletonList(groupId))
                .all().get().get(groupId);

        details.put("groupId", desc.groupId());
        details.put("coordinator", desc.coordinator().id());
        details.put("members", desc.members().size());
        details.put("state", desc.state().toString());

        return details;
    }

    // Cluster info
    public Map<String, Object> clusterInfo() throws ExecutionException, InterruptedException {
        Map<String, Object> info = new HashMap<>();
        DescribeClusterResult cluster = adminClient.describeCluster();
        info.put("clusterId", cluster.clusterId().get());
        info.put("controller", cluster.controller().get().id());
        info.put("nodes", cluster.nodes().get().stream().map(Node::id).collect(Collectors.toList()));
        return info;
    }
}
