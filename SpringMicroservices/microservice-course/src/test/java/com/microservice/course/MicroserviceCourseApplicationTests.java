package com.microservice.course;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")  // 👈 indica que usará application-test.yml
class MicroserviceCourseApplicationTests {

    @Test
    void contextLoads() {
        // Prueba mínima para validar que el contexto de Spring levanta bien
    }
}
