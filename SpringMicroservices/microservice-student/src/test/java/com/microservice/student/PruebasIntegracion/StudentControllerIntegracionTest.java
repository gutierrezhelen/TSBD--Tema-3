package com.microservice.student.PruebasIntegracion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.student.entities.Student;
import com.microservice.student.persistence.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// 🚀 Prueba de integración completa
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Limpia los datos después de cada prueba
class StudentControllerIntegracionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Student student;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .name("Juan")
                .lastName("Pérez")
                .email("juan.perez@example.com")
                .courseId(1L)
                .build();

        studentRepository.save(student);
    }

    // ✅ PRUEBA CREAR ESTUDIANTE
    @Test
    void shouldCreateStudent() throws Exception {
        Student newStudent = Student.builder()
                .name("María")
                .lastName("López")
                .email("maria.lopez@example.com")
                .courseId(2L)
                .build();

        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isCreated());
    }

    // ✅ PRUEBA OBTENER TODOS
    @Test
    void shouldReturnAllStudents() throws Exception {
        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", is("Juan")));
    }

    // ✅ PRUEBA BUSCAR POR ID
    @Test
    void shouldFindStudentById() throws Exception {
        mockMvc.perform(get("/api/student/search/{id}", student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Juan")))
                .andExpect(jsonPath("$.lastName", is("Pérez")));
    }

    // ✅ PRUEBA BUSCAR POR ID DE CURSO
    @Test
    void shouldFindStudentsByCourseId() throws Exception {
        mockMvc.perform(get("/api/student/search-by-course/{idCourse}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId", is(1)));
    }

    // ✅ PRUEBA ACTUALIZAR ESTUDIANTE
    @Test
    void shouldUpdateStudent() throws Exception {
        Student updated = Student.builder()
                .name("Juan Carlos")
                .lastName("Pérez Díaz")
                .email("juan.carlos@example.com")
                .courseId(3L)
                .build();

        mockMvc.perform(put("/api/student/update/{id}", student.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Estudiante actualizado correctamente")));
    }

    // ✅ PRUEBA ELIMINAR ESTUDIANTE
    @Test
    void shouldDeleteStudent() throws Exception {
        mockMvc.perform(delete("/api/student/delete/{id}", student.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Estudiante eliminado correctamente")));
    }

    // ❌ PRUEBA ERROR AL ACTUALIZAR ID NO EXISTENTE
    @Test
    void shouldReturnNotFoundWhenUpdatingNonexistentStudent() throws Exception {
        Student updated = Student.builder()
                .name("Falso")
                .lastName("Inexistente")
                .email("fake@example.com")
                .courseId(9L)
                .build();

        mockMvc.perform(put("/api/student/update/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound());
    }

    // ❌ PRUEBA ERROR AL ELIMINAR ID NO EXISTENTE
    @Test
    void shouldReturnNotFoundWhenDeletingNonexistentStudent() throws Exception {
        mockMvc.perform(delete("/api/student/delete/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
