package com.microservice.course.PruebasAceptacion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.course.client.StudentClient;
import com.microservice.course.dto.StudentDTO;
import com.microservice.course.entities.Course;
import com.microservice.course.http.response.StudentByCourseResponse;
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

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerAceptacionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ICourseRepository courseRepository;

    @MockBean
    private StudentClient studentClient; // 🔹 Mockeamos el cliente Feign

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll(); // Limpia la BD antes de cada prueba
    }

    // ✅ 1. Prueba de creación (POST)
    @Test
    void shouldCreateCourseSuccessfully() throws Exception {
        Course course = new Course(null, "Programación", "Profesor Juan");

        mockMvc.perform(post("/api/course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Programación"))
                .andExpect(jsonPath("$.teacher").value("Profesor Juan"));
    }

    // ✅ 2. Prueba de lectura de todos (GET)
    @Test
    void shouldReturnAllCourses() throws Exception {
        courseRepository.save(new Course(null, "Bases de Datos", "Profesor Ana"));
        courseRepository.save(new Course(null, "Redes", "Profesor Luis"));

        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ✅ 3. Prueba de búsqueda por ID (GET)
    @Test
    void shouldReturnCourseById() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Sistemas Operativos", "Profesor Mario"));

        mockMvc.perform(get("/api/course/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sistemas Operativos"));
    }

    // ✅ 4. Prueba de actualización (PUT)
    @Test
    void shouldUpdateCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Matemáticas", "Profesor X"));

        saved.setName("Matemáticas Avanzadas");
        saved.setTeacher("Profesor Y");

        mockMvc.perform(put("/api/course/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Matemáticas Avanzadas"))
                .andExpect(jsonPath("$.teacher").value("Profesor Y"));
    }

    // ✅ 5. Prueba de eliminación (DELETE)
    @Test
    void shouldDeleteCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "IA", "Profesor Z"));

        mockMvc.perform(delete("/api/course/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Curso eliminado correctamente"));
    }

    // ✅ 6. Prueba de estudiantes por curso (mock del Feign Client)
    @Test
    void shouldReturnStudentsByCourse() throws Exception {
        Course saved = courseRepository.save(new Course(null, "Programación Web", "Profesor Lara"));

        List<StudentDTO> mockStudents = List.of(
                new StudentDTO("Helen", "Gutiérrez", "helen@mail.com", saved.getId()),
                new StudentDTO("Carlos", "Martínez", "carlos@mail.com", saved.getId())
        );

        Mockito.when(studentClient.findAllStudentByCourse(saved.getId())).thenReturn(mockStudents);

        mockMvc.perform(get("/api/course/" + saved.getId() + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Programación Web"))
                .andExpect(jsonPath("$.studentDTOList", hasSize(2)))
                .andExpect(jsonPath("$.studentDTOList[0].name").value("Helen"));
    }
}

