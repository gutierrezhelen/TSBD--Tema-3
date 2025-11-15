package com.microservice.student.PruebasRendimientoUsabilidad;
import com.microservice.student.controller.StudentController;
import com.microservice.student.entities.Student;
import com.microservice.student.service.IStudentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc
public class StudentControllerUsabilidadTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private IStudentService studentService;
    @Test
    void shouldReturnClearMessageWhenStudentNotFound() throws Exception {
        Mockito.when(studentService.findById(999L)).thenReturn(null);
        mockMvc.perform(put("/api/student/update/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Pedro",
                                  "lastName": "NoExiste",
                                  "email": "pedro@example.com",
                                  "courseId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Estudiante no encontrado"));
    }
    @Test
    void shouldReturnReadableResponseForGetAll() throws Exception {
        mockMvc.perform(get("/api/student/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
