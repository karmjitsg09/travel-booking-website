package com.makemytrip.demo;

import com.makemytrip.demo.repositaries.UserRepositary;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class DemoApplicationTests {

    @MockitoBean
    private MongoClient mongoClient;

    @MockitoBean
    private UserRepositary userRepositary;

    @Test
    void contextLoads() {
    }
}
