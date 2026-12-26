package com.bankingsystem.controller;

import com.bankingsystem.dto.AdminDtos;
import com.bankingsystem.service.AdminService;
import com.bankingsystem.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAuthorizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @org.springframework.boot.test.mock.mockito.MockBean
    private AdminService adminService;

    @Test
    void regularUserCannotLockAnotherUser() throws Exception {
        String token = jwtUtil.generateToken("4", "USER");

        mockMvc.perform(put("/api/admin/users/1/lock")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locked\":true}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access Denied"))
                .andExpect(jsonPath("$.status").value(403));
    }

            @Test
            void regularUserCannotAccessDashboard() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/admin/dashboard")
                    .header("Authorization", "Bearer " + jwtUtil.generateToken("4", "USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access Denied"))
                .andExpect(jsonPath("$.status").value(403));
            }

            @Test
            void adminCanAccessDashboardAndLockUser() throws Exception {
            when(adminService.stats()).thenReturn(new AdminDtos.Stats(1, 1, 1, new java.math.BigDecimal("100.0"), 0, 0));
            when(adminService.setLocked(any(String.class), any(Boolean.class), any())).thenReturn(new AdminDtos.UserSummary(
                2L, "User", "user@example.com", com.bankingsystem.model.Role.USER, true, null));
            String token = jwtUtil.generateToken("1", "SUPER_ADMIN");

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/admin/dashboard")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/admin/users/2/lock")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"locked\":true}"))
                .andExpect(status().isOk());
            }
}
