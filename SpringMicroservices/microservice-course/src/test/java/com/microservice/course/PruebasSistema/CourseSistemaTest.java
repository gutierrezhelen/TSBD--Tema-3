package com.microservice.course.PruebasSistema;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.course.entities.Course;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/*** 🔹 Prueba de sistema para validar la integración completa del microservicio Course.*/
@SpringBootTest
@AutoConfigureMockMvc
class CourseSistemaTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    private Course testCourse;
    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setName("Matemáticas");
        testCourse.setTeacher("Prof. García");
    }
    @Test
    void testCreateCourse() throws Exception {
        mockMvc.perform(post("/api/course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCourse)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Matemáticas"))
                .andExpect(jsonPath("$.teacher").value("Prof. García"));
    }
    @Test
    void testFindAllCourses() throws Exception {
        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testFindCourseById_NotFound() throws Exception {
        mockMvc.perform(get("/api/course/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Curso no encontrado")));
    }

    @Test
    void testUpdateCourse_NotFound() throws Exception {
        Course updated = new Course();
        updated.setName("Historia");
        updated.setTeacher("Prof. López");

        mockMvc.perform(put("/api/course/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Curso no encontrado")));
    }

    @Test
    void testDeleteCourse_NotFound() throws Exception {
        mockMvc.perform(delete("/api/course/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Curso no encontrado")));
    }
}

