package ir.guru.reservation.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Import(RestExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(TestController.class)
class RestExceptionHandlerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldHandleValidationException() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("test.validation.required"))
                .andExpect(jsonPath("$.field").value("value"));
    }

    @Test
    void shouldHandleHttpResponseRuntimeException() throws Exception {
        mockMvc.perform(get("/test/http-response"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("reservation.error.userNotFound"))
                .andExpect(jsonPath("$.message").value("User not found for username: john.doe"))
                .andExpect(jsonPath("$.field").doesNotExist());
    }

    @Test
    void shouldHandleGenericException() throws Exception {
        mockMvc.perform(get("/test/generic"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.field").doesNotExist());
    }


}

@RestController
@RequestMapping("/test")
class TestController {

    @PostMapping("/validation")
    void validation(@Valid @RequestBody final ValidationRequest request) {
        // Method intentionally left blank; validation triggers handler
    }

    @GetMapping("/http-response")
    void httpResponse() {
        throw HttpResponseRuntimeException.badRequest("reservation.error.userNotFound", "john.doe");
    }

    @GetMapping("/generic")
    void generic() {
        throw new IllegalStateException("boom");
    }
}
 record ValidationRequest(
        @JsonProperty("value") @NotBlank(message = "test.validation.required") String value) {}
