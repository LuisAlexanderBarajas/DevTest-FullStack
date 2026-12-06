package com.katamid.backend.config;

import com.katamid.backend.assessment.controller.CodeRunnerController;
import com.katamid.backend.evaluation.controller.EvaluationController;
import com.katamid.backend.assessment.service.CodeRunnerService;
import com.katamid.backend.evaluation.service.EvaluationService;
import com.katamid.backend.auth.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CodeRunnerController.class, EvaluationController.class})
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CodeRunnerService codeRunnerService;

    @MockitoBean
    private EvaluationService evaluationService;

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

        @Test
        @WithMockUser(roles = "CANDIDATE")
        void deberiaProtegerPodiumGeneralYPorEvaluacionParaAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/evaluations/podium"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/evaluations/podium/1"))
            .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        void deberiaPermitirPodiumGeneralYPorEvaluacionAlAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/evaluations/podium"))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/evaluations/podium/1"))
            .andExpect(status().isOk());
        }

        @Test
        void deberiaPermitirTraceIdEnCorsYExponerloEnRespuestas() throws Exception {
        mockMvc.perform(options("/api/v1/auth/login")
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "x-trace-id"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Headers", containsString("x-trace-id")));

        mockMvc.perform(get("/actuator/health").header("Origin", "http://localhost:4200"))
            .andExpect(header().string("Access-Control-Expose-Headers", containsString("X-Trace-Id")));
        }
}