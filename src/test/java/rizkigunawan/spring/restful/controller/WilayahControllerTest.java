package rizkigunawan.spring.restful.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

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
import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WilayahControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper mapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .username("Rizki123")
                .password(BCrypt.hashpw("!Rizki123", BCrypt.gensalt()))
                .name("Rizki Gunawan")
                .build();

        userRepository.save(user);
    }

    @Test
    @Order(1)
    void testGetProvinces() throws Exception {
        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(userLoginRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(userLoginResult -> {
            ApiResponse<TokenResponse> userLoginResponse = mapper.readValue(userLoginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            mockMvc.perform(
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", userLoginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andExpect(provincesResult -> {
                ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(provincesResponse);
                assertNotNull(provincesResponse.data());
                assertTrue(provincesResponse.data().size() != 0);
            });
        });
    }

    @Test
    @Order(2)
    void testGetProvincesNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(3)
    void testGetProvincesInvalidToken() throws Exception {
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
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(4)
    void testGetProvincesExpiredToken() throws Exception {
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
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(5)
    void testGetCities() throws Exception {
        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(userLoginRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(userLoginResult -> {
            ApiResponse<TokenResponse> userLoginResponse = mapper.readValue(userLoginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            mockMvc.perform(
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", userLoginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andDo(provincesResult -> {
                ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(provincesResponse);
                assertNotNull(provincesResponse.data());
                assertTrue(provincesResponse.data().size() != 0);

                mockMvc.perform(
                    get("/api/wilayah/cities/" + provincesResponse.data().getFirst().code())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", userLoginResponse.data().token())
                ).andExpectAll(
                    status().isOk()
                ).andDo(citiesResult -> {
                    ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                    assertNotNull(citiesResponse);
                    assertNotNull(citiesResponse.data());
                    assertTrue(citiesResponse.data().size() != 0);
                });
            });
        });
    }

    @Test
    @Order(6)
    void testGetCitiesNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/wilayah/cities/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(7)
    void testGetCitiesInvalidToken() throws Exception {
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
                get("/api/wilayah/cities/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(8)
    void testGetCitiesExpiredToken() throws Exception {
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
                get("/api/wilayah/cities/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(9)
    void testGetDistricts() throws Exception {
        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(userLoginRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(userLoginResult -> {
            ApiResponse<TokenResponse> userLoginResponse = mapper.readValue(userLoginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            mockMvc.perform(
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", userLoginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andDo(provincesResult -> {
                ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(provincesResponse);
                assertNotNull(provincesResponse.data());
                assertTrue(provincesResponse.data().size() != 0);

                mockMvc.perform(
                    get("/api/wilayah/cities/" + provincesResponse.data().getFirst().code())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", userLoginResponse.data().token())
                ).andExpectAll(
                    status().isOk()
                ).andDo(citiesResult -> {
                    ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                    assertNotNull(citiesResponse);
                    assertNotNull(citiesResponse.data());
                    assertTrue(citiesResponse.data().size() != 0);

                    mockMvc.perform(
                        get("/api/wilayah/districts/" + citiesResponse.data().getFirst().code())
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", userLoginResponse.data().token())
                    ).andExpectAll(
                        status().isOk()
                    ).andDo(districtsResult -> {
                        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<>() {});

                        assertNotNull(districtsResponse);
                        assertNotNull(districtsResponse.data());
                        assertTrue(districtsResponse.data().size() != 0);
                    });
                });
            });
        });
    }

    @Test
    @Order(10)
    void testGetDistrictsNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/wilayah/districts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(11)
    void testGetDistrictsInvalidToken() throws Exception {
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
                get("/api/wilayah/districts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(12)
    void testGetDistrictsExpiredToken() throws Exception {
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
                get("/api/wilayah/districts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(13)
    void testGetSubdistricts() throws Exception {
        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        mockMvc.perform(
            post("/api/auth/login")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(userLoginRequest))
        ).andExpectAll(
            status().isOk()
        ).andDo(userLoginResult -> {
            ApiResponse<TokenResponse> userLoginResponse = mapper.readValue(userLoginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            mockMvc.perform(
                get("/api/wilayah/provinces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", userLoginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andDo(provincesResult -> {
                ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(provincesResponse);
                assertNotNull(provincesResponse.data());
                assertTrue(provincesResponse.data().size() != 0);

                mockMvc.perform(
                    get("/api/wilayah/cities/" + provincesResponse.data().getFirst().code())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", userLoginResponse.data().token())
                ).andExpectAll(
                    status().isOk()
                ).andDo(citiesResult -> {
                    ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<>() {});

                    assertNotNull(citiesResponse);
                    assertNotNull(citiesResponse.data());
                    assertTrue(citiesResponse.data().size() != 0);

                    mockMvc.perform(
                        get("/api/wilayah/districts/" + citiesResponse.data().getFirst().code())
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", userLoginResponse.data().token())
                    ).andExpectAll(
                        status().isOk()
                    ).andDo(districtsResult -> {
                        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<>() {});

                        assertNotNull(districtsResponse);
                        assertNotNull(districtsResponse.data());
                        assertTrue(districtsResponse.data().size() != 0);

                        mockMvc.perform(
                            get("/api/wilayah/subdistricts/" + districtsResponse.data().getFirst().code())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", userLoginResponse.data().token())
                        ).andExpectAll(
                            status().isOk()
                        ).andDo(subdistrictsResult -> {
                            ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<>() {});

                            assertNotNull(subdistrictsResponse);
                            assertNotNull(subdistrictsResponse.data());
                            assertTrue(subdistrictsResponse.data().size() != 0);
                        });
                    });
                });
            });
        });
    }

    @Test
    @Order(14)
    void testGetSubdistrictsNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/wilayah/subdistricts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(15)
    void testGetSubdistrictsInvalidToken() throws Exception {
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
                get("/api/wilayah/subdistricts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(16)
    void testGetSubdistrictsExpiredToken() throws Exception {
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
                get("/api/wilayah/subdistricts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

}
