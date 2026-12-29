package com.example.codingagent;

import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CodingagentApplicationTests {

    @MockitoBean
    OllamaChatModel ollamaChatModel;

    @Test
    void contextLoads() {
    }

}
