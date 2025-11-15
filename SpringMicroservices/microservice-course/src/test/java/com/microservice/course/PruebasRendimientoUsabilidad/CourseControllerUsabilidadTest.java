package com.microservice.course.PruebasRendimientoUsabilidad;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.course.controller.CourseController;
import com.microservice.course.entities.Course;
import com.microservice.course.service.ICourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(CourseController.class)
class CourseControllerUsabilidadTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ICourseService courseService;
    @Autowired
    private ObjectMapper objectMapper;
    private Course course;
    @BeforeEach
    void setup() {
        course = new Course(1L, "Matemáticas", "Profa. López");
    }
    @Test
    void testFindAllCourses() throws Exception {
        Mockito.when(courseService.findAll()).thenReturn(List.of(course));
        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Matemáticas"))
                .andExpect(jsonPath("$[0].teacher").value("Profa. López"));
    }
    @Test
    void testCreateCourse() throws Exception {
        Mockito.when(courseService.save(Mockito.any(Course.class))).thenReturn(course);
        mockMvc.perform(post("/api/course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Matemáticas"));
    }

    @Test
    void testFindById_NotFound() throws Exception {
        Mockito.when(courseService.findById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/course/99"))
                .andExpect(status().isNotFound());
    }
}
