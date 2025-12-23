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

import lombok.extern.slf4j.Slf4j;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.auth.RegistrationRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.model.response.UserResponse;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@Slf4j
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthControllerTest {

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
    void testRegisterSuccess() throws Exception {
        RegistrationRequest request = RegistrationRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .name("Rizki Gunawan")
                .build();
        
        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/register")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isCreated()
        ).andDo(result -> {
            ApiResponse<Void> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
        });
    }
    
    @Test
    @Order(2)
    void testRegisterDuplicate() throws Exception {
        setUserData();

        RegistrationRequest request = RegistrationRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .name("Rizki Gunawan")
                .build();
        
        String requestString = mapper.writeValueAsString(request);
        
        mockMvc.perform(
            post("/api/auth/register")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isConflict()
        ).andDo(result -> {
            ApiResponse<Void> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
        });
    }

    @Test
    @Order(3)
    void testRegisterInvalidInput() throws Exception {
        RegistrationRequest request = RegistrationRequest.builder()
                .username(" ".repeat(100))
                .password(" ".repeat(100))
                .name(" ".repeat(100))
                .build();
        
        String requestString = mapper.writeValueAsString(request);
    
        mockMvc.perform(
            post("/api/auth/register")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isBadRequest()
        ).andDo(result -> {
            ApiResponse<Void> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.errors());
            assertNotNull(value.errors().get("username"));
            assertFalse(value.errors().get("username").isEmpty());
            assertNotNull(value.errors().get("password"));
            assertFalse(value.errors().get("password").isEmpty());
            assertNotNull(value.errors().get("name"));
            assertFalse(value.errors().get("name").isEmpty());
        });
    }

    @Test
    @Order(4)
    void testLoginSuccess() throws Exception {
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
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.data());
            assertNotNull(value.data().token());
            assertNotNull(value.data().expiredAt());
        });
    }

    @Test
    @Order(5)
    void testLoginInvalidInput() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("")
                .password("")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isBadRequest()
        ).andDo(result -> {
            ApiResponse<TokenResponse> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
            assertNotNull(value.errors());
            assertNotNull(value.errors().get("username"));
            assertFalse(value.errors().get("username").isEmpty());
            assertNotNull(value.errors().get("password"));
            assertFalse(value.errors().get("password").isEmpty());
        });
    }
    
    @Test
    @Order(6)
    void testLoginUsernameNotFound() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("Wrong Username")
                .password("!Rizki123")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isUnauthorized()
        ).andDo(result -> {
            ApiResponse<Void> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
        });
    }

    @Test
    @Order(7)
    void testLoginPasswordIncorrect() throws Exception {
        setUserData();

        LoginRequest request = LoginRequest.builder()
                .username("Rizki123")
                .password("Wrong Password")
                .build();

        String requestString = mapper.writeValueAsString(request);

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestString)
        ).andExpectAll(
            status().isUnauthorized()
        ).andDo(result -> {
            ApiResponse<Void> value = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(value.message());
        });
    }

    @Test
    @Order(8)
    void testGetCurrentUserSuccess() throws Exception {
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
                get("/api/auth/current")
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andDo(currentUserResult -> {
                ApiResponse<UserResponse> currentUserResponse = mapper.readValue(currentUserResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(currentUserResponse.message());
                assertNotNull(currentUserResponse.data());
                assertNotNull(currentUserResponse.data().username());
                assertNotNull(currentUserResponse.data().name());
            });
        });
    }

    @Test
    @Order(9)
    void testGetCurrentUserNoHeader() throws Exception {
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
                get("/api/auth/current")
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(10)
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
                get("/api/auth/current")
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(11)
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
                get("/api/auth/current")
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(12)
    void testLogoutSuccess() throws Exception {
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

            mockMvc.perform(
                post("/api/auth/logout")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isOk()
            );
        });
    }

    @Test
    @Order(13)
    void testLogoutNoHeader() throws Exception {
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

            mockMvc.perform(
                post("/api/auth/logout")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(14)
    void testLogoutInvalidToken() throws Exception {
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

            mockMvc.perform(
                post("/api/auth/logout")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(15)
    void testLogoutExpiredTokenButTokenStillRemovedFromDatabase() throws Exception {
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
                post("/api/auth/logout")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }
    
}
