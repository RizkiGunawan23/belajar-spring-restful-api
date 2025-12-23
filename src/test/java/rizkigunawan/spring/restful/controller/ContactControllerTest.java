package rizkigunawan.spring.restful.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Duration;
import java.util.ArrayList;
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

import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactCreationRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactUpdateRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.repository.ContactRepository;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ContactControllerTest {

    @Autowired  
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper mapper;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        contactRepository.deleteAll();
    }
    
    void setUserData() {
        User user = User.builder()
                .username("Rizki123")
                .password(BCrypt.hashpw("!Rizki123", BCrypt.gensalt()))
                .name("Rizki Gunawan")
                .build();
        
        userRepository.save(user);
    }

    Contact setContactData() {
        User user = userRepository.findById("Rizki123").orElse(null);
        
        Contact contact = Contact.builder()
                .firstName("Rizki")
                .lastName("Gunawan")
                .email("rizkigunawan@mail.com")
                .phoneNumber("081234567980")
                .user(user)
                .build();
        
        return contactRepository.save(contact);
    }
    
    void setContactsData() {
        User user = userRepository.findById("Rizki123").orElse(null);

        List<Contact> contacts = new ArrayList<>();

        for (int i = 1; i <= 100; i++) {
            Contact contact = Contact.builder()
                    .firstName("Rizki" + i)
                    .lastName("Gunawan" + i)
                    .email("rizkigunawan" + i + "@mail.com")
                    .phoneNumber("0812" + 34567980 + i)
                    .user(user)
                    .build();

            contacts.add(contact);
        }
        
        contactRepository.saveAll(contacts);
    }

    @Test
    @Order(1)
    void testCreateContactSuccess() throws Exception {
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
        ).andDo(loginResult -> {
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());

            ContactCreationRequest contactRequest = ContactCreationRequest.builder()
                    .firstName("Rizki")
                    .lastName("Gunawan")
                    .email("rizkigunawan@mail.com")
                    .phoneNumber("081234567890")
                    .build();

            mockMvc.perform(
                post("/api/contacts")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .content(mapper.writeValueAsString(contactRequest))
            ).andExpectAll(
                status().isCreated()
            ).andExpect(createContactResult -> {
                ApiResponse<ContactResponse> createContactResponse = mapper.readValue(createContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(createContactResponse);
                assertNotNull(createContactResponse.data().contactId());
                assertNotNull(createContactResponse.data().firstName());
                assertNotNull(createContactResponse.data().lastName());
                assertNotNull(createContactResponse.data().email());
                assertNotNull(createContactResponse.data().phoneNumber());
            });
        });
    }

    @Test
    @Order(2)
    void testCreateContactInvalidValue() throws Exception {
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
        ).andDo(loginResult -> {
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());

            ContactCreationRequest contactRequest = ContactCreationRequest.builder()
                    .firstName(" ".repeat(101))
                    .lastName(" ".repeat(101))
                    .email(" ".repeat(101))
                    .phoneNumber(" ".repeat(101))
                    .build();

            mockMvc.perform(
                post("/api/contacts")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .content(mapper.writeValueAsString(contactRequest))
            ).andExpectAll(
                status().isBadRequest()
            ).andExpect(createContactResult -> {
                ApiResponse<Void> createContactResponse = mapper.readValue(createContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(createContactResponse);
                assertNotNull(createContactResponse.message());
                assertNotNull(createContactResponse.errors());
                assertNotNull(createContactResponse.errors().get("firstName"));
                assertFalse(createContactResponse.errors().get("firstName").isEmpty());
                assertNotNull(createContactResponse.errors().get("lastName"));
                assertFalse(createContactResponse.errors().get("lastName").isEmpty());
                assertNotNull(createContactResponse.errors().get("email"));
                assertFalse(createContactResponse.errors().get("email").isEmpty());
                assertNotNull(createContactResponse.errors().get("phoneNumber"));
                assertFalse(createContactResponse.errors().get("phoneNumber").isEmpty());
            });
        });
    }

    @Test
    @Order(3)
    void testCreateContactNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                post("/api/contacts")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(4)
    void testCreateContactInvalidToken() throws Exception {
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
                post("/api/contacts")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(5)
    void testCreateContactExpiredToken() throws Exception {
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
                post("/api/contacts")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(6)
    void testGetContactSuccess() throws Exception {
        setUserData();
        Contact contact = setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                get("/api/contacts/" + contact.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isOk()
            ).andExpect(getContactResult -> {
                ApiResponse<ContactResponse> getContactResponse = mapper.readValue(getContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(getContactResponse);
                assertNotNull(getContactResponse.data().contactId());
                assertNotNull(getContactResponse.data().firstName());
                assertNotNull(getContactResponse.data().lastName());
                assertNotNull(getContactResponse.data().email());
                assertNotNull(getContactResponse.data().phoneNumber());
            });
        });
    }

    @Test
    @Order(7)
    void testGetContactNotFound() throws Exception {
        setUserData();
        setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                get("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isNotFound()
            );
        });
    }

    @Test
    @Order(8)
    void testGetContactNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(9)
    void testGetContactInvalidToken() throws Exception {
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
                get("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(10)
    void testGetContactExpiredToken() throws Exception {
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
                get("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(11)
    void testUpdateContactSuccess() throws Exception {
        setUserData();
        Contact contact = setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());

            ContactUpdateRequest contactRequest = ContactUpdateRequest.builder()
                    .contactId(contact.getId().toString())
                    .firstName("Rizki Updated")
                    .lastName("Gunawan Updated")
                    .email("rizkigunawanupdated@mail.com")
                    .phoneNumber("081234567891")
                    .build();

            mockMvc.perform(
                put("/api/contacts/" + contact.getId())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .content(mapper.writeValueAsString(contactRequest))
            ).andExpectAll(
                status().isOk()
            ).andExpect(createContactResult -> {
                ApiResponse<ContactResponse> updateContactResponse = mapper.readValue(createContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(updateContactResponse);
                assertNotNull(updateContactResponse.data().contactId());
                assertNotNull(updateContactResponse.data().firstName());
                assertNotNull(updateContactResponse.data().lastName());
                assertNotNull(updateContactResponse.data().email());
                assertNotNull(updateContactResponse.data().phoneNumber());
            });
        });
    }

    @Test
    @Order(12)
    void testUpdateContactNotFound() throws Exception {
        setUserData();
        Contact contact = setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());

            ContactUpdateRequest contactRequest = ContactUpdateRequest.builder()
                    .contactId(contact.getId().toString())
                    .firstName("Rizki Updated")
                    .lastName("Gunawan Updated")
                    .email("rizkigunawanupdated@mail.com")
                    .phoneNumber("081234567891")
                    .build();

            mockMvc.perform(
                put("/api/contacts/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .content(mapper.writeValueAsString(contactRequest))
            ).andExpectAll(
                status().isNotFound()
            );
        });
    }

    @Test
    @Order(13)
    void testUpdateContactNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                put("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(14)
    void testUpdateContactInvalidToken() throws Exception {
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
                put("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(15)
    void testUpdateContactExpiredToken() throws Exception {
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
                put("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(16)
    void testDeleteContactSuccess() throws Exception {
        setUserData();
        Contact contact = setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                delete("/api/contacts/" + contact.getId())
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isNoContent()
            );
        });
    }

    @Test
    @Order(17)
    void testDeleteContactNotFound() throws Exception {
        setUserData();
        setContactData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                delete("/api/contacts/" + UUID.randomUUID())
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isNotFound()
            );
        });
    }

    @Test
    @Order(18)
    void testDeleteContactNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                delete("/api/contacts/" + UUID.randomUUID())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(19)
    void testDeleteContactInvalidToken() throws Exception {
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
                delete("/api/contacts/" + UUID.randomUUID())
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(20)
    void testDeleteContactExpiredToken() throws Exception {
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
                delete("/api/contacts/" + UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(21)
    void testSearchContactsPartialSuccess() throws Exception {
        setUserData();
        setContactsData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .param("page", "0")
                    .param("size", "10")
            ).andExpectAll(
                status().isOk()
            ).andExpect(searchContactResult -> {
                ApiResponse<ContactSearchResponse> searchContactsResponse = mapper.readValue(searchContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(searchContactsResponse);
                assertNotNull(searchContactsResponse.message());
                assertNotNull(searchContactsResponse.data());
                assertNotNull(searchContactsResponse.data().elements());
                assertTrue(searchContactsResponse.data().elements().size() == 10);
                assertNotNull(searchContactsResponse.data().totalPages());
                assertTrue(searchContactsResponse.data().totalPages() == 10);
                assertNotNull(searchContactsResponse.data().totalElements());
                assertTrue(searchContactsResponse.data().totalElements() == 100);
                assertNotNull(searchContactsResponse.data().numberOfElements());
                assertTrue(searchContactsResponse.data().numberOfElements() == 10);
                assertNotNull(searchContactsResponse.data().pageNumber());
                assertTrue(searchContactsResponse.data().pageNumber() == 0);
                assertNotNull(searchContactsResponse.data().pageSize());
                assertTrue(searchContactsResponse.data().pageSize() == 10);
                assertNotNull(searchContactsResponse.data().isFirst());
                assertTrue(searchContactsResponse.data().isFirst());
                assertNotNull(searchContactsResponse.data().isLast());
                assertFalse(searchContactsResponse.data().isLast());
                assertNotNull(searchContactsResponse.data().hasPrevious());
                assertFalse(searchContactsResponse.data().hasPrevious());
                assertNotNull(searchContactsResponse.data().hasNext());
                assertTrue(searchContactsResponse.data().hasNext());
            });
        });
    }

    @Test
    @Order(22)
    void testSearchContactsFullSuccess() throws Exception {
        setUserData();
        setContactsData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
                    .param("name", "1")
                    .param("email", "2@")
                    .param("phoneNumber", "79")
                    .param("page", "0")
                    .param("size", "10")
            ).andExpectAll(
                status().isOk()
            ).andExpect(searchContactResult -> {
                ApiResponse<ContactSearchResponse> searchContactsResponse = mapper.readValue(searchContactResult.getResponse().getContentAsString(), new TypeReference<>() {});

                assertNotNull(searchContactsResponse);
                assertNotNull(searchContactsResponse.message());
                assertNotNull(searchContactsResponse.data());
                assertNotNull(searchContactsResponse.data().elements());
                assertEquals(1, searchContactsResponse.data().elements().size());
                assertNotNull(searchContactsResponse.data().totalPages());
                assertEquals(1, searchContactsResponse.data().totalPages());
                assertNotNull(searchContactsResponse.data().totalElements());
                assertEquals(1, searchContactsResponse.data().totalElements());
                assertNotNull(searchContactsResponse.data().numberOfElements());
                assertEquals(1, searchContactsResponse.data().numberOfElements());
                assertNotNull(searchContactsResponse.data().pageNumber());
                assertEquals(0, searchContactsResponse.data().pageNumber());
                assertNotNull(searchContactsResponse.data().pageSize());
                assertEquals(10, searchContactsResponse.data().pageSize());
                assertNotNull(searchContactsResponse.data().isFirst());
                assertTrue(searchContactsResponse.data().isFirst());
                assertNotNull(searchContactsResponse.data().isLast());
                assertTrue(searchContactsResponse.data().isLast());
                assertNotNull(searchContactsResponse.data().hasPrevious());
                assertFalse(searchContactsResponse.data().hasPrevious());
                assertNotNull(searchContactsResponse.data().hasNext());
                assertFalse(searchContactsResponse.data().hasNext());
            });
        });
    }

    @Test
    @Order(23)
    void testSearchContactsInvalidInput() throws Exception {
        setUserData();
        setContactsData();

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
            ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

            assertNotNull(loginResponse.message());
            assertNotNull(loginResponse.data());
            assertNotNull(loginResponse.data().token());
            assertNotNull(loginResponse.data().expiredAt());            

            mockMvc.perform(
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", loginResponse.data().token())
            ).andExpectAll(
                status().isBadRequest()
            );
        });
    }

    @Test
    @Order(24)
    void testSearchContactsNoHeader() throws Exception {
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
        ).andDo(loginResult -> {
            mockMvc.perform(
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(25)
    void testSearchContactsInvalidToken() throws Exception {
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
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(26)
    void testSearchContactsExpiredToken() throws Exception {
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
                get("/api/contacts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }
    
}
