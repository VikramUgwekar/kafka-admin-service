import com.example.kafkaapp.service.KafkaAdminService;
import com.example.kafkaapp.web.KafkaController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ContextConfiguration;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KafkaController.class)
@ContextConfiguration(classes = com.example.kafkaapp.KafkaAppApplication.class)
class KafkaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaAdminService kafkaAdminService;

    @Test
    void testListTopicsEndpoint() throws Exception {
        when(kafkaAdminService.listTopics()).thenReturn(Collections.singletonList("test-topic"));

        mockMvc.perform(get("/api/topics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("test-topic"));
    }
}
