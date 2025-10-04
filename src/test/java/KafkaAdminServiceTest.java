import com.example.kafkaapp.service.KafkaAdminService;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.common.KafkaFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KafkaAdminServiceTest {

    private AdminClient adminClient;
    private KafkaAdminService kafkaAdminService;

    @BeforeEach
    void setUp() {
        adminClient = mock(AdminClient.class);
        kafkaAdminService = new KafkaAdminService(adminClient);
    }

    @Test
    void testListTopics() throws Exception {
        ListTopicsResult result = mock(ListTopicsResult.class);
        // Mock the overloaded method with ListTopicsOptions
        when(adminClient.listTopics(any(ListTopicsOptions.class))).thenReturn(result);
        when(result.names()).thenReturn(completedFutureToKafkaFuture(Collections.singleton("test-topic")));

        var topics = kafkaAdminService.listTopics();
        assertTrue(topics.contains("test-topic"));
    }

    // Helper to convert CompletableFuture to KafkaFuture
    private static <T> KafkaFuture<T> completedFutureToKafkaFuture(T value) {
        return KafkaFuture.completedFuture(value);
    }
}
