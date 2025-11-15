package com.microservice.student.PruebasAceptacion;

import com.microservice.student.entities.Student; // ✅ Paquete corregido
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ✅ Pruebas de aceptación para el microservicio Student.
 * Verifica que las operaciones CRUD funcionen correctamente con MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class StudentAceptacionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student();
        sampleStudent.setName("Helen");
        sampleStudent.setLastName("Gutiérrez");
        sampleStudent.setEmail("helen@example.com");
        sampleStudent.setCourseId(1L);
    }

    // ✅ Crear estudiante
    @Test
    void testCrearEstudiante() throws Exception {
        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleStudent)))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("Helen")));
    }

    // ✅ Listar estudiantes
    @Test
    void testListarEstudiantes() throws Exception {
        // Primero crear uno para asegurar datos
        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleStudent)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Helen")));
    }

    // ✅ Actualizar estudiante
    @Test
    void testActualizarEstudiante() throws Exception {
        // Crear un estudiante primero
        MvcResult result = mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleStudent)))
                .andExpect(status().isCreated())
                .andReturn();

        // Estudiante actualizado
        Student updated = new Student();
        updated.setName("Helen Actualizada");
        updated.setLastName("Gutiérrez");
        updated.setEmail("helen.actualizada@example.com");
        updated.setCourseId(2L);

        mockMvc.perform(put("/api/student/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("actualizado")));
    }

    // ✅ Obtener estudiante por ID
    @Test
    void testObtenerEstudiantePorId() throws Exception {
        // Crear un estudiante
        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleStudent)))
                .andExpect(status().isCreated());

        // Consultar por ID 1
        mockMvc.perform(get("/api/student/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Helen")));
    }

    // ✅ Eliminar estudiante
    @Test
    void testEliminarEstudiante() throws Exception {
        // Crear un estudiante
        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleStudent)))
                .andExpect(status().isCreated());

        // Eliminarlo
        mockMvc.perform(delete("/api/student/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("eliminado")));
    }
}
