package rizkigunawan.spring.restful.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.user.UserUpdateRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper mapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }
    
    void setUserData() {
        User user = User.builder()
                .username("Rizki123")
                .password(BCrypt.hashpw("!Rizki123", BCrypt.gensalt()))
                .name("Rizki Gunawan")
                .build();
        
        userRepository.save(user);
    }

    @Test
    @Order(1)
    void testUpdateCurrentUserSuccess() throws Exception {
        setUserData();

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginUserRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());

            UserUpdateRequest updateUserRequest = UserUpdateRequest.builder()
                    .name("Name Updated")
                    .password("!Newpass123")
                    .build();

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", value.data().token())
                    .content(mapper.writeValueAsString(updateUserRequest))
            ).andExpectAll(
                status().isOk()
            );
        });
    }

    @Test
    @Order(2)
    void testUpdateCurrentUserNameSuccess() throws Exception {
        setUserData();

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginUserRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());

            UserUpdateRequest updateUserRequest = UserUpdateRequest.builder()
                    .name("Name Updated")
                    .build();

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", value.data().token())
                    .content(mapper.writeValueAsString(updateUserRequest))
            ).andExpectAll(
                status().isOk()
            );
        });
    }

    @Test
    @Order(3)
    void testUpdateCurrentUserPasswordSuccess() throws Exception {
        setUserData();

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginUserRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());

            UserUpdateRequest updateUserRequest = UserUpdateRequest.builder()
                    .password("!Newpass123")
                    .build();

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", value.data().token())
                    .content(mapper.writeValueAsString(updateUserRequest))
            ).andExpectAll(
                status().isOk()
            );
        });
    }

    @Test
    @Order(4)
    void testUpdateCurrentUserWithEmptyBodySuccess() throws Exception {
        setUserData();

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginUserRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());

            UserUpdateRequest updateUserRequest = UserUpdateRequest.builder()
                    .build();

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", value.data().token())
                    .content(mapper.writeValueAsString(updateUserRequest))
            ).andExpectAll(
                status().isOk()
            );
        });
    }

    @Test
    @Order(5)
    void testUpdateCurrentUserInvalidInput() throws Exception {
        setUserData();

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginUserRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());

            UserUpdateRequest updateUserRequest = UserUpdateRequest.builder()
                    .password("wrongpasswordpattern")
                    .name("")
                    .build();

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", value.data().token())
                    .content(mapper.writeValueAsString(updateUserRequest))
            ).andExpectAll(
                status().isBadRequest()
            ).andDo(currentUserResult -> {
                ApiResponse<Void> response = mapper.readValue(currentUserResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(response.message());
                assertNotNull(response.errors());
                assertNotNull(response.errors().get("password"));
                assertFalse(response.errors().get("password").isEmpty());
                assertNotNull(response.errors().get("name"));
                assertFalse(response.errors().get("name").isEmpty());
            });
        });
    }

    @Test
    @Order(6)
    void testUpdateUserNoHeader() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isOk()
        ).andDo(loginResult -> {
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(7)
    void testGetCurrentUserInvalidToken() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isOk()
        ).andDo(loginResult -> {
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());

            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(8)
    void testGetCurrentUserExpiredToken() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isOk()
        ).andDo(loginResult -> {
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());

            User user = userRepository.findById(request.username()).orElse(null);

            assertNotNull(user);

            // Waktu kedaluwarsa token menjadi 1 hari kurang dari saat ini (kemarin).
            user.setTokenExpiredAt(System.currentTimeMillis() - Duration.ofDays(1).toMillis());

            userRepository.save(user);
            
            mockMvc.perform(
                patch("/api/users/current")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

}
