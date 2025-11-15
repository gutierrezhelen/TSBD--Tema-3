package com.microservice.course.PruebasIntegracion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.course.client.StudentClient;
import com.microservice.course.dto.StudentDTO;
import com.microservice.course.entities.Course;
import com.microservice.course.persistence.ICourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerIntegracionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICourseRepository courseRepository;

    @MockBean
    private StudentClient studentClient; // 🔹 Mockeamos Feign para no depender del microservicio real

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        courseRepository.deleteAll(); // limpiar base
    }

    @Test
    void testCreateCourse() throws Exception {
        Course course = new Course(null, "Matemáticas", "Prof. López");

        mockMvc.perform(post("/api/course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Matemáticas"))
                .andExpect(jsonPath("$.teacher").value("Prof. López"));
    }

    @Test
    void testFindAllCourses() throws Exception {
        courseRepository.save(new Course(null, "Historia", "Prof. Ruiz"));
        courseRepository.save(new Course(null, "Biología", "Prof. García"));

        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void testFindByIdCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Física", "Prof. Torres"));

        mockMvc.perform(get("/api/course/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Física"));
    }

    @Test
    void testFindStudentsByCourseId() throws Exception {
        // Guardamos un curso en la BD
        Course saved = courseRepository.save(new Course(null, "Programación", "Ing. Juárez"));

        // Simulamos que Feign devuelve esta lista
        List<StudentDTO> students = Arrays.asList(
                new StudentDTO("Ana", "López", "ana@mail.com", saved.getId()),
                new StudentDTO("Luis", "García", "luis@mail.com", saved.getId())
        );

        Mockito.when(studentClient.findAllStudentByCourse(saved.getId()))
                .thenReturn(students);

        mockMvc.perform(get("/api/course/" + saved.getId() + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Programación"))
                .andExpect(jsonPath("$.studentDTOList", hasSize(2)));
    }

    @Test
    void testUpdateCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Química", "Prof. Díaz"));
        Course updated = new Course(null, "Química Avanzada", "Prof. Herrera");

        mockMvc.perform(put("/api/course/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Química Avanzada"))
                .andExpect(jsonPath("$.teacher").value("Prof. Herrera"));
    }

    @Test
    void testDeleteCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Geometría", "Prof. Pérez"));

        mockMvc.perform(delete("/api/course/" + saved.getId()))
                .andExpect(status().isOk());
    }
}
