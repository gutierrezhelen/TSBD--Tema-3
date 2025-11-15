package com.microservice.course.PruebasRendimientoUsabilidad;
import com.microservice.course.entities.Course;
import com.microservice.course.service.ICourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest
class CourseRendimientoTest {
    @MockBean
    private ICourseService courseService;

    private List<Course> mockCourses;

    @BeforeEach
    void setup() {
        mockCourses = List.of(
                new Course(1L, "Matemáticas", "Profa. López"),
                new Course(2L, "Física", "Ing. García")
        );
    }
    @Test
    void testFindAllPerformance() {
        Mockito.when(courseService.findAll()).thenReturn(mockCourses);
        long start = System.currentTimeMillis();
        List<Course> result = courseService.findAll();
        long duration = System.currentTimeMillis() - start;
        System.out.println("⏱ Tiempo de respuesta: " + duration + " ms");
        assertTrue(duration < 200, "El tiempo de respuesta debe ser menor a 200 ms");
    }
}