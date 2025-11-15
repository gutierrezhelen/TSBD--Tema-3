package com.microservice.student.PruebasSeguridad;
import com.microservice.student.controller.StudentController;
import com.microservice.student.entities.Student;
import com.microservice.student.service.IStudentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
// ✅ Simula pruebas de seguridad sobre StudentController
@WebMvcTest(StudentController.class)
public class StudentSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IStudentService studentService;

    // 🚫 Caso 1: Acceso sin autenticación
    @Test
    void shouldRejectAccessWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isUnauthorized());
    }

    // ✅ Caso 2: Acceso con usuario autenticado
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldAllowAccessWithAuthentication() throws Exception {
        Mockito.when(studentService.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isOk());
    }

    // 🚫 Caso 3: Usuario sin rol de ADMIN intenta eliminar
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldRejectDeleteForNonAdmin() throws Exception {
        mockMvc.perform(delete("/api/student/delete/1"))
                .andExpect(status().isForbidden());
    }

    // ✅ Caso 4: Usuario ADMIN puede eliminar
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldAllowDeleteForAdmin() throws Exception {
        Student student = new Student(1L, "Juan", "Pérez", "juan@gmail.com", 1L);
        Mockito.when(studentService.findById(1L)).thenReturn(student);

        mockMvc.perform(delete("/api/student/delete/1"))
                .andExpect(status().isOk());
    }
}
