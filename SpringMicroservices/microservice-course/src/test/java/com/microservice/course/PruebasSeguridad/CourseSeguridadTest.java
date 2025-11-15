package com.microservice.course.PruebasSeguridad;
import com.microservice.course.controller.CourseController;
import com.microservice.course.entities.Course;
import com.microservice.course.service.ICourseService;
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
// ✅ Pruebas de seguridad para CourseController
@WebMvcTest(CourseController.class)
public class CourseSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ICourseService courseService;

    // 🚫 Caso 1: Acceso sin autenticación
    @Test
    void shouldRejectAccessWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/course"))
                .andExpect(status().isUnauthorized());
    }

    // ✅ Caso 2: Acceso con usuario autenticado
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldAllowAccessWithAuthentication() throws Exception {
        Mockito.when(courseService.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk());
    }

    // 🚫 Caso 3: Usuario sin rol ADMIN intenta eliminar curso
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldRejectDeleteForNonAdmin() throws Exception {
        mockMvc.perform(delete("/api/course/1"))
                .andExpect(status().isForbidden());
    }

    // ✅ Caso 4: Usuario con rol ADMIN puede eliminar curso
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldAllowDeleteForAdmin() throws Exception {
        Course course = new Course(1L, "Matemáticas", "Profesor X");
        Mockito.when(courseService.findById(1L)).thenReturn(course);

        mockMvc.perform(delete("/api/course/1"))
                .andExpect(status().isOk());
    }
}
