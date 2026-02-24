package com.enterprise.lims.controller;

import com.enterprise.lims.dto.request.LoginRequest;
import com.enterprise.lims.dto.request.RegisterRequest;
import com.enterprise.lims.dto.response.AuthResponse;
import com.enterprise.lims.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AuthController
 * Tests authentication endpoints including login, registration, token management
 */
@WebMvcTest(AuthController.class)
@DisplayName("Auth Controller Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setUsername("johndoe");
        loginRequest.setPassword("SecurePass123!");

        Set<String> roles = new HashSet<>();
        roles.add("ROLE_ADMIN");

        registerRequest = RegisterRequest.builder()
                .username("johndoe")
                .email("john.doe@example.com")
                .password("SecurePass123!")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .employeeId("EMP001")
                .department("IT")
                .roles(roles)
                .build();

        authResponse = AuthResponse.builder()
                .token("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token")
                .type("Bearer")
                .username("johndoe")
                .email("john.doe@example.com")
                .roles(roles)
                .build();
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void shouldLoginSuccessfullyWithValidCredentials() throws Exception {
        // Given
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")))
                .andExpect(jsonPath("$.username", is("johndoe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should return 400 when login request is invalid")
    void shouldReturn400WhenLoginRequestIsInvalid() throws Exception {
        // Given
        LoginRequest invalidRequest = new LoginRequest();
        // Missing username and password

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should return 401 when credentials are invalid")
    void shouldReturn401WhenCredentialsAreInvalid() throws Exception {
        // Given
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isUnauthorized());

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should register user successfully when admin authenticated")
    void shouldRegisterUserSuccessfullyWhenAdminAuthenticated() throws Exception {
        // Given
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        // When/Then
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username", is("johndoe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to register user")
    void shouldReturn403WhenNonAdminTriesToRegisterUser() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andDo(print())
                .andExpect(status().isForbidden());

        verify(authService, never()).register(any(RegisterRequest.class));
    }

    @Test
    @WithMockUser
    @DisplayName("Should refresh token successfully when valid token provided")
    void shouldRefreshTokenSuccessfullyWhenValidTokenProvided() throws Exception {
        // Given
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        when(authService.refreshToken(anyString())).thenReturn(authResponse);

        // When/Then
        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")));

        verify(authService).refreshToken(token);
    }

    @Test
    @WithMockUser
    @DisplayName("Should return 400 when Authorization header is missing during token refresh")
    void shouldReturn400WhenAuthorizationHeaderMissingDuringTokenRefresh() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).refreshToken(anyString());
    }

    @Test
    @WithMockUser
    @DisplayName("Should logout successfully")
    void shouldLogoutSuccessfully() throws Exception {
        // Given
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        when(authService.getUsernameFromToken(anyString())).thenReturn("johndoe");
        doNothing().when(authService).logout(anyString());

        // When/Then
        mockMvc.perform(post("/api/auth/logout")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Logged out successfully")));

        verify(authService).getUsernameFromToken(token);
        verify(authService).logout(token);
    }

    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() throws Exception {
        // Given
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        when(authService.validateToken(anyString())).thenReturn(true);
        when(authService.getUsernameFromToken(anyString())).thenReturn("johndoe");

        // When/Then
        mockMvc.perform(post("/api/auth/validate")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.valid", is(true)))
                .andExpect(jsonPath("$.username", is("johndoe")));

        verify(authService).validateToken(token);
        verify(authService).getUsernameFromToken(token);
    }

    @Test
    @DisplayName("Should return invalid when token is not valid")
    void shouldReturnInvalidWhenTokenIsNotValid() throws Exception {
        // Given
        String token = "invalid.token";
        when(authService.validateToken(anyString())).thenReturn(false);

        // When/Then
        mockMvc.perform(post("/api/auth/validate")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.username").doesNotExist());

        verify(authService).validateToken(token);
        verify(authService, never()).getUsernameFromToken(anyString());
    }

    @Test
    @WithMockUser
    @DisplayName("Should change password successfully")
    void shouldChangePasswordSuccessfully() throws Exception {
        // Given
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        String changePasswordJson = """
                {
                    "oldPassword": "OldPass123!",
                    "newPassword": "NewPass123!"
                }
                """;

        when(authService.getUsernameFromToken(anyString())).thenReturn("johndoe");
        doNothing().when(authService).changePassword(anyString(), anyString(), anyString());

        // When/Then
        mockMvc.perform(post("/api/auth/change-password")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Password changed successfully")));

        verify(authService).getUsernameFromToken(token);
        verify(authService).changePassword(eq("johndoe"), eq("OldPass123!"), eq("NewPass123!"));
    }

    @Test
    @WithMockUser
    @DisplayName("Should return 400 when new password is too short")
    void shouldReturn400WhenNewPasswordIsTooShort() throws Exception {
        // Given
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        String changePasswordJson = """
                {
                    "oldPassword": "OldPass123!",
                    "newPassword": "short"
                }
                """;

        // When/Then
        mockMvc.perform(post("/api/auth/change-password")
                        .with(csrf())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).changePassword(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should request password reset successfully")
    void shouldRequestPasswordResetSuccessfully() throws Exception {
        // Given
        String email = "john.doe@example.com";
        doNothing().when(authService).requestPasswordReset(anyString());

        // When/Then
        mockMvc.perform(post("/api/auth/forgot-password")
                        .with(csrf())
                        .param("email", email))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Password reset link sent")));

        verify(authService).requestPasswordReset(email);
    }

    @Test
    @DisplayName("Should return 400 when email is invalid for password reset")
    void shouldReturn400WhenEmailIsInvalidForPasswordReset() throws Exception {
        // Given
        String invalidEmail = "invalid-email";

        // When/Then
        mockMvc.perform(post("/api/auth/forgot-password")
                        .with(csrf())
                        .param("email", invalidEmail))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).requestPasswordReset(anyString());
    }

    @Test
    @DisplayName("Should reset password successfully with valid token")
    void shouldResetPasswordSuccessfullyWithValidToken() throws Exception {
        // Given
        String resetPasswordJson = """
                {
                    "token": "reset-token-12345",
                    "newPassword": "NewSecurePass123!"
                }
                """;

        doNothing().when(authService).resetPassword(anyString(), anyString());

        // When/Then
        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetPasswordJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Password reset successfully")));

        verify(authService).resetPassword(eq("reset-token-12345"), eq("NewSecurePass123!"));
    }

    @Test
    @DisplayName("Should return 400 when reset token is missing")
    void shouldReturn400WhenResetTokenIsMissing() throws Exception {
        // Given
        String resetPasswordJson = """
                {
                    "token": "",
                    "newPassword": "NewSecurePass123!"
                }
                """;

        // When/Then
        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetPasswordJson))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).resetPassword(anyString(), anyString());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should unlock account successfully when admin authenticated")
    void shouldUnlockAccountSuccessfullyWhenAdminAuthenticated() throws Exception {
        // Given
        String username = "johndoe";
        doNothing().when(authService).unlockAccount(anyString());

        // When/Then
        mockMvc.perform(post("/api/auth/unlock-account/{username}", username)
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Account unlocked successfully")));

        verify(authService).unlockAccount(username);
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Should return 403 when non-admin tries to unlock account")
    void shouldReturn403WhenNonAdminTriesToUnlockAccount() throws Exception {
        // Given
        String username = "johndoe";

        // When/Then
        mockMvc.perform(post("/api/auth/unlock-account/{username}", username)
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isForbidden());

        verify(authService, never()).unlockAccount(anyString());
    }

    @Test
    @DisplayName("Should handle missing CSRF token appropriately")
    void shouldHandleMissingCsrfTokenAppropriately() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isForbidden());

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should handle malformed JSON in request body")
    void shouldHandleMalformedJsonInRequestBody() throws Exception {
        // Given
        String malformedJson = "{invalid json}";

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    @WithMockUser
    @DisplayName("Should handle invalid Authorization header format")
    void shouldHandleInvalidAuthorizationHeaderFormat() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .header("Authorization", "InvalidFormat token"))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).refreshToken(anyString());
    }

    @Test
    @DisplayName("Should validate request content type")
    void shouldValidateRequestContentType() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isUnsupportedMediaType());

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    @WithMockUser
    @DisplayName("Should handle empty Authorization header")
    void shouldHandleEmptyAuthorizationHeader() throws Exception {
        // When/Then
        mockMvc.perform(post("/api/auth/logout")
                        .with(csrf())
                        .header("Authorization", ""))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(authService, never()).logout(anyString());
    }
}
