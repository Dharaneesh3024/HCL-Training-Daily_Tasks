package studentquality;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService service;

    @Test
    void getReturnsTheStudentAsJson() throws Exception {
        when(service.getStudent(1L)).thenReturn(new Student(1L, "Arun", 78, "A"));

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Arun"))
                .andExpect(jsonPath("$.marks").value(78))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    void getReturns404WhenStudentDoesNotExist() throws Exception {
        when(service.getStudent(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Student with id 99 was not found"));
    }

    @Test
    void listReturnsAllStudents() throws Exception {
        when(service.getAll()).thenReturn(List.of(
                new Student(1L, "Arun", 78, "A"),
                new Student(2L, "Divya", 50, "B")));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Divya"));
    }

    @Test
    void postCreatesStudentAndReturns201WithLocation() throws Exception {
        when(service.register("Divya", 50)).thenReturn(new Student(4L, "Divya", 50, "B"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Divya\",\"marks\":50}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/students/4"))
                .andExpect(jsonPath("$.grade").value("B"));
    }

    @Test
    void postWithBlankNameReturns400AndSkipsTheService() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"marks\":50}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("name is required"));

        verifyNoInteractions(service);
    }

    @Test
    void postWithMarksAboveHundredReturns400() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Eswar\",\"marks\":101}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.marks").value("marks cannot be more than 100"));

        verifyNoInteractions(service);
    }

    @Test
    void postWithMissingMarksReturns400() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Eswar\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.marks").value("marks is required"));
    }
}
