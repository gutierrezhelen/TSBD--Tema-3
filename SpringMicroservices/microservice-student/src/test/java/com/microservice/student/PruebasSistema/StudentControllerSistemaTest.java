package com.microservice.student.PruebasSistema;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.student.entities.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // 🔹 Limpia la BD después de cada prueba
public class StudentControllerSistemaTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    private Student student;
    @BeforeEach
    void setup() {
        student = new Student();
        student.setName("Juan");
        student.setLastName("Pérez");
        student.setEmail("juan@example.com");
        student.setCourseId(1L);
    }
    // ✅ 1. PRUEBA CREAR ESTUDIANTE
    @Test
    void testCreateStudent() throws Exception {
        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated());
    }
    // ✅ 2. PRUEBA LEER TODOS LOS ESTUDIANTES
    @Test
    void testFindAllStudents() throws Exception {
        // Crear un estudiante antes
        mockMvc.perform(post("/api/student/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)));

        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // ✅ 3. PRUEBA BUSCAR POR ID
    @Test
    void testFindById() throws Exception {
        // Crear estudiante
        ResultActions result = mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated());

        // Buscar por ID 1 (asume base de datos limpia)
        mockMvc.perform(get("/api/student/search/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"));
    }

    // ✅ 4. PRUEBA ACTUALIZAR ESTUDIANTE
    @Test
    void testUpdateStudent() throws Exception {
        // Crear estudiante
        mockMvc.perform(post("/api/student/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)));

        // Actualizar datos
        student.setName("Carlos");
        student.setEmail("carlos@example.com");

        mockMvc.perform(put("/api/student/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(content().string("Estudiante actualizado correctamente"));
    }

    // ✅ 5. PRUEBA ELIMINAR ESTUDIANTE
    @Test
    void testDeleteStudent() throws Exception {
        // Crear estudiante
        mockMvc.perform(post("/api/student/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)));

        // Eliminar
        mockMvc.perform(delete("/api/student/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Estudiante eliminado correctamente"));
    }
}
