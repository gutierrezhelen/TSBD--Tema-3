package com.microservice.student.PruebasUnitarias;

import com.microservice.student.controller.StudentController;
import com.microservice.student.entities.Student;
import com.microservice.student.service.IStudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    @Mock
    private IStudentService studentService; // Simulamos la capa de servicio

    @InjectMocks
    private StudentController studentController; // Inyectamos el mock en el controlador

    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Inicializa los mocks

        student1 = new Student(1L, "Juan", "Pérez", "juan@example.com", 100L);
        student2 = new Student(2L, "Ana", "López", "ana@example.com", 100L);
    }

    // ✅ Test para GET /all
    @Test
    void testFindAllStudents() {
        when(studentService.findAll()).thenReturn(Arrays.asList(student1, student2));

        ResponseEntity<List<Student>> response = studentController.findAllStudent();

        assertEquals(2, response.getBody().size());
        assertEquals("Juan", response.getBody().get(0).getName());
        verify(studentService, times(1)).findAll(); // Se llamó una vez al servicio
    }

    // ✅ Test para GET /search/{id}
    @Test
    void testFindById() {
        when(studentService.findById(1L)).thenReturn(student1);

        ResponseEntity<Student> response = studentController.findById(1L);

        assertEquals("Juan", response.getBody().getName());
        verify(studentService).findById(1L);
    }

    // ✅ Test para POST /create
    @Test
    void testSaveStudent() {
        doNothing().when(studentService).save(student1);

        studentController.saveStudent(student1);

        verify(studentService, times(1)).save(student1);
    }

    // ✅ Test para PUT /update/{id}
    @Test
    void testUpdateStudent_Success() {
        when(studentService.findById(1L)).thenReturn(student1);
        doNothing().when(studentService).save(any(Student.class));

        Student updated = new Student(1L, "Juanito", "Pérez", "juanito@example.com", 101L);
        ResponseEntity<?> response = studentController.updateStudent(1L, updated);

        assertEquals("Estudiante actualizado correctamente", response.getBody());
        verify(studentService, times(1)).save(any(Student.class));
    }

    // ❌ Test para PUT /update/{id} cuando no existe
    @Test
    void testUpdateStudent_NotFound() {
        when(studentService.findById(99L)).thenReturn(null);

        ResponseEntity<?> response = studentController.updateStudent(99L, student1);

        assertEquals("Estudiante no encontrado", response.getBody());
        assertEquals(404, response.getStatusCodeValue());
    }

    // ✅ Test para DELETE /delete/{id}
    @Test
    void testDeleteStudent_Success() {
        when(studentService.findById(1L)).thenReturn(student1);
        doNothing().when(studentService).deleteById(1L);

        ResponseEntity<?> response = studentController.deleteStudent(1L);

        assertEquals("Estudiante eliminado correctamente", response.getBody());
        verify(studentService, times(1)).deleteById(1L);
    }

    // ❌ Test para DELETE /delete/{id} cuando no existe
    @Test
    void testDeleteStudent_NotFound() {
        when(studentService.findById(99L)).thenReturn(null);

        ResponseEntity<?> response = studentController.deleteStudent(99L);

        assertEquals("Estudiante no encontrado", response.getBody());
        assertEquals(404, response.getStatusCodeValue());
    }

    // ✅ Test para GET /search-by-course/{idCourse}
    @Test
    void testFindByCourseId() {
        when(studentService.findByIdCourse(100L)).thenReturn(Arrays.asList(student1, student2));

        ResponseEntity<List<Student>> response = studentController.findByIdCourse(100L);

        assertEquals(2, response.getBody().size());
        verify(studentService).findByIdCourse(100L);
    }
}
