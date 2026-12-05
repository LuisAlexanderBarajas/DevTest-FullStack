package com.katamid.backend.config;

import com.katamid.backend.assessment.controller.CodeRunnerController;
import com.katamid.backend.assessment.service.CodeRunnerService;
import com.katamid.backend.auth.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CodeRunnerController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CodeRunnerService codeRunnerService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser(roles = "CANDIDATE")
    void deberiaPermitirAccesoACandidateSiTieneRolAdecuado() throws Exception {
        mockMvc.perform(post("/api/v1/code-runner/run")
                        .contentType("application/json")
                        .content("{}"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deberiaDenegarAccesoACandidateSiEsAdmin() throws Exception {
        mockMvc.perform(post("/api/v1/code-runner/run")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deberiaPermitirHealthSinAutenticacion() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(result -> assertTrue(result.getResponse().getStatus() != 401
                        && result.getResponse().getStatus() != 403));
    }

    @Test
    void deberiaProtegerMetricsSinAutenticacion() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(result -> assertTrue(result.getResponse().getStatus() == 401
                        || result.getResponse().getStatus() == 403));
    }
}