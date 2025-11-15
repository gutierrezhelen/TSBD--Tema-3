package com.microservice.student.PruebasRendimientoUsabilidad;
import com.microservice.student.entities.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
public class StudentRendimientoTest {
    @Autowired
    private MockMvc mockMvc;
    private Student testStudent;
    @BeforeEach
    void setup() {
        testStudent = new Student();
        testStudent.setName("Prueba");
        testStudent.setLastName("Rendimiento");
        testStudent.setEmail("rendimiento@test.com");
        testStudent.setCourseId(1L);
    }
    @Test
    void shouldMeasureGetAllStudentsPerformance() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(MockMvcRequestBuilders.get("/api/student/all"))
                .andExpect(status().isOk());
        long end = System.currentTimeMillis();
        long duration = end - start;
        System.out.println("⏱ Tiempo de respuesta GET /all: " + duration + " ms");
        assert(duration < 2000); // Espera que tarde menos de 2 segundos
    }
    @Test
    void shouldMeasureCreateStudentPerformance() throws Exception {
        String json = """
                {
                  "name": "Ana",
                  "lastName": "Performance",
                  "email": "ana.performance@test.com",
                  "courseId": 2
                }
                """;

        long start = System.currentTimeMillis();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        long end = System.currentTimeMillis();
        System.out.println("⏱ Tiempo de respuesta POST /create: " + (end - start) + " ms");
    }
}
