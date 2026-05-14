package com.example.codingagent;

import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CodingagentApplicationTests {

    @MockBean
    OllamaChatModel ollamaChatModel;

    @Test
    void contextLoads() {
    }

}
