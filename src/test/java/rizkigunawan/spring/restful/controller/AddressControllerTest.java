package rizkigunawan.spring.restful.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import lombok.SneakyThrows;
import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;
import rizkigunawan.spring.restful.model.request.address.AddressCreationRequest;
import rizkigunawan.spring.restful.model.request.address.AddressUpdateRequest;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.response.AddressResponse;
import rizkigunawan.spring.restful.model.response.AddressSearchResponse;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.repository.AddressRepository;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AddressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper mapper;

    private final Random random = new Random();

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Transactional
    @SneakyThrows
    private void setData(boolean isWithAddress) {
        User user = setUserData();
        
        userRepository.save(user);

        String token;

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username(user.getUsername())
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

        token = loginResponse.data().token();

        List<Contact> contacts = setContactData(user);

        user.setContacts(contacts);

        if (isWithAddress) {
            contacts.forEach(contact -> {
                List<Address> addresses = setAddressData(token, contact);
                contact.setAddresses(addresses);
            });
        }

        userRepository.save(user);
    }

    private User setUserData() {
        return User.builder()
                .username("Rizki123")
                .password(BCrypt.hashpw("!Rizki123", BCrypt.gensalt()))
                .name("Rizki Gunawan")
                .build();
    }

    private List<Contact> setContactData(User user) {
        List<Contact> contacts = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            Contact contact = Contact.builder()
                    .firstName("Rizki-" + i)
                    .lastName("Gunawan-" + i)
                    .email("rizkigunawan" + i + "@mail.com")
                    .phoneNumber("081234567" + 890 + i)
                    .user(user)
                    .build();

            contacts.add(contact);
        }

        return contacts;
    }

    private List<Address> setAddressData(String token, Contact contact) {
        ApiResponse<List<WilayahResponse>> provincesResponse = null;
        ApiResponse<List<WilayahResponse>> citiesResponse = null;
        ApiResponse<List<WilayahResponse>> districtsResponse = null;
        ApiResponse<List<WilayahResponse>> subdistrictsResponse = null;

        String provinceCode;
        String cityCode;
        String districtCode;

        String subdistrictName;

        List<Address> addresses = new ArrayList<>();

        for (int i = 1; i <= 2; i++) {
            try {
                MvcResult provincesResult = mockMvc
                        .perform(
                            get("/api/wilayah/provinces")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", token)
                        ).andExpectAll(
                            status().isOk()
                        ).andReturn();
                
                provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});
            } catch (Exception e) {
                fail("Fail when getting provinces data.");
            }

            byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
            provinceCode = provincesResponse.data().get(provinceIndex).code();
            try {
                MvcResult citiesResult = mockMvc
                        .perform(
                            get("/api/wilayah/cities/" + provinceCode)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", token)
                        ).andExpectAll(
                            status().isOk()
                        ).andReturn();

                citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});
            } catch (Exception e) {
                fail("Fail when getting cities data.");
            }

            byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
            cityCode = citiesResponse.data().get(cityIndex).code();
            try {
                MvcResult districtsResult = mockMvc
                        .perform(
                            get("/api/wilayah/districts/" + cityCode)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", token)
                        ).andExpectAll(
                            status().isOk()
                        ).andReturn();

                districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});
            } catch (Exception e) {
                fail("Fail when getting districts data.");
            }

            byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
            districtCode = districtsResponse.data().get(districtIndex).code();
            try {
                MvcResult subdistrictsResult = mockMvc
                        .perform(
                            get("/api/wilayah/subdistricts/" + districtCode)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", token)
                        ).andExpectAll(
                            status().isOk()
                        ).andReturn();

                subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});
            } catch (Exception e) {
                fail("Fail when getting subdistricts data.");
            }

            byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
            subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).code();

            Address address = Address.builder()
                    .street("Jalan " + subdistrictName + i)
                    .subdistrict(subdistrictsResponse.data().get(subdistrictIndex).name())
                    .district(districtsResponse.data().get(districtIndex).name())
                    .city(citiesResponse.data().get(cityIndex).name())
                    .province(provincesResponse.data().get(provinceIndex).name())
                    .postalCode("4xxx" + i)
                    .contact(contact)
                    .build();
            
            addresses.add(address);
        }

        return addresses;
    }

    private UUID getRandomAddressId(UUID contactId) {
        List<Address> addresses = addressRepository.findAllByContact_Id(contactId);

        return addresses.get(random.nextInt(addresses.size())).getId();
    }

    @Test
    @Order(1)
    @SneakyThrows
    void testCreateAddressSuccess() {
        setData(false);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        MvcResult provincesResult = mockMvc
                .perform(
                    get("/api/wilayah/provinces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();
        
        ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

        byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
        String provinceCode = provincesResponse.data().get(provinceIndex).code();

        MvcResult citiesResult = mockMvc
                .perform(
                    get("/api/wilayah/cities/" + provinceCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
        String cityCode = citiesResponse.data().get(cityIndex).code();

        MvcResult districtsResult = mockMvc
                .perform(
                    get("/api/wilayah/districts/" + cityCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
        String districtCode = districtsResponse.data().get(districtIndex).code();

        MvcResult subdistrictsResult = mockMvc
                .perform(
                    get("/api/wilayah/subdistricts/" + districtCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
        String subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).name();

        AddressCreationRequest addressCreationRequest = AddressCreationRequest.builder()
                .contactId(contactId.toString())
                .street("Jalan Kemakmuran")
                .subdistrict(subdistrictName)
                .district(districtsResponse.data().get(districtIndex).name())
                .city(citiesResponse.data().get(cityIndex).name())
                .province(provincesResponse.data().get(provinceIndex).name())
                .postalCode(String.valueOf(40_000 + random.nextInt(10_000)))
                .build();

        mockMvc.perform(
            post("/api/contacts/" + contactId + "/addresses")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressCreationRequest))
        ).andExpectAll(
            status().isOk()
        );
    }

    @Test
    @Order(2)
    @SneakyThrows
    void testCreateAddressInvalidValue() {
        setData(false);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        MvcResult provincesResult = mockMvc
                .perform(
                    get("/api/wilayah/provinces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();
        
        ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

        byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
        String provinceCode = provincesResponse.data().get(provinceIndex).code();

        MvcResult citiesResult = mockMvc
                .perform(
                    get("/api/wilayah/cities/" + provinceCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
        String cityCode = citiesResponse.data().get(cityIndex).code();

        MvcResult districtsResult = mockMvc
                .perform(
                    get("/api/wilayah/districts/" + cityCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
        String districtCode = districtsResponse.data().get(districtIndex).code();

        MvcResult subdistrictsResult = mockMvc
                .perform(
                    get("/api/wilayah/subdistricts/" + districtCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
        String subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).name();

        AddressCreationRequest addressCreationRequest = AddressCreationRequest.builder()
                .contactId(contactId.toString())
                .street("Jalan Kemakmuran")
                .subdistrict(subdistrictName)
                .district(districtsResponse.data().get(districtIndex).name())
                .city(citiesResponse.data().get(cityIndex).name())
                .province(null)
                .postalCode(String.valueOf(40_000 + random.nextInt(10_000)))
                .build();

        mockMvc.perform(
            post("/api/contacts/" + contactId + "/addresses")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressCreationRequest))
        ).andExpectAll(
            status().isBadRequest()
        );
    }

    @Test
    @Order(3)
    @SneakyThrows
    void testCreateAddressNoHeader() {
        setData(false);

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
                post("/api/contacts/UUID.randomUUID()/addresses")
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(4)
    @SneakyThrows
    void testCreateAddressInvalidToken() {
        setData(false);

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
                post("/api/contacts/UUID.randomUUID()/addresses")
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
    @SneakyThrows
    void testCreateAddressExpiredToken() {
        setData(false);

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
                post("/api/contacts/UUID.randomUUID()/addresses")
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
    @SneakyThrows
    void testGetAddressSuccess() {
        setData(true);

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(loginUserRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(loginResponse.message());
        assertNotNull(loginResponse.data());
        assertNotNull(loginResponse.data().token());
        assertNotNull(loginResponse.data().expiredAt());           

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", loginResponse.data().token())
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> getContactsResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(getContactsResponse.message());
        assertNotNull(getContactsResponse.data());
        assertTrue(getContactsResponse.data().elements().size() != 0);

        ContactResponse contactResponse = getContactsResponse.data().elements().get(random.nextInt(getContactsResponse.data().elements().size()));

        UUID addressId = getRandomAddressId(contactResponse.contactId());

        MvcResult getAddressResult = mockMvc.perform(
            get("/api/contacts/" + contactResponse.contactId() + "/addresses/" + addressId)
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", loginResponse.data().token())
        ).andExpectAll(
            status().isOk()
        ).andReturn();

        ApiResponse<AddressResponse> getAddressResponse = mapper.readValue(getAddressResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(getAddressResponse);
        assertNotNull(getAddressResponse.data().addressId());
        assertNotNull(getAddressResponse.data().street());
        assertNotNull(getAddressResponse.data().subdistrict());
        assertNotNull(getAddressResponse.data().district());
        assertNotNull(getAddressResponse.data().city());
        assertNotNull(getAddressResponse.data().province());
        assertNotNull(getAddressResponse.data().postalCode());
    }

    @Test
    @Order(7)
    @SneakyThrows
    void testGetAddressNotFound() {
        setData(true);

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(loginUserRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(loginResponse.message());
        assertNotNull(loginResponse.data());
        assertNotNull(loginResponse.data().token());
        assertNotNull(loginResponse.data().expiredAt());           

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", loginResponse.data().token())
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> getContactsResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(getContactsResponse.message());
        assertNotNull(getContactsResponse.data());
        assertTrue(getContactsResponse.data().elements().size() != 0);

        ContactResponse contactResponse = getContactsResponse.data().elements().get(random.nextInt(getContactsResponse.data().elements().size()));

        mockMvc.perform(
            get("/api/contacts/" + contactResponse.contactId() + "/addresses/" + UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", loginResponse.data().token())
        ).andExpectAll(
            status().isNotFound()
        );

        mockMvc.perform(
            get("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", loginResponse.data().token())
        ).andExpectAll(
            status().isNotFound()
        );
    }

    @Test
    @Order(8)
    @SneakyThrows
    void testGetAddressNoHeader() {
        setData(false);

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
                get("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(9)
    @SneakyThrows
    void testGetAddressInvalidToken() {
        setData(false);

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
                get("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(10)
    @SneakyThrows
    void testGetContactExpiredToken() {
        setData(false);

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
                get("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(11)
    @SneakyThrows
    void testUpdateAddressSuccess() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        MvcResult provincesResult = mockMvc
                .perform(
                    get("/api/wilayah/provinces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();
        
        ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

        byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
        String provinceCode = provincesResponse.data().get(provinceIndex).code();

        MvcResult citiesResult = mockMvc
                .perform(
                    get("/api/wilayah/cities/" + provinceCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
        String cityCode = citiesResponse.data().get(cityIndex).code();

        MvcResult districtsResult = mockMvc
                .perform(
                    get("/api/wilayah/districts/" + cityCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
        String districtCode = districtsResponse.data().get(districtIndex).code();

        MvcResult subdistrictsResult = mockMvc
                .perform(
                    get("/api/wilayah/subdistricts/" + districtCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
        String subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).name();

        AddressUpdateRequest addressUpdateRequest = AddressUpdateRequest.builder()
                .street("Jalan Kemakmuran Edit")
                .subdistrict(subdistrictName + "Edit")
                .district(districtsResponse.data().get(districtIndex).name() + "Edit")
                .city(citiesResponse.data().get(cityIndex).name() + "Edit")
                .province(provincesResponse.data().get(provinceIndex).name() + "Edit")
                .postalCode(String.valueOf(40_000 + random.nextInt(10_000)) + "Edit")
                .build();

        UUID addressId = getRandomAddressId(contactId);

        mockMvc.perform(
            put("/api/contacts/" + contactId + "/addresses/" + addressId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressUpdateRequest))
        ).andExpectAll(
            status().isOk()
        );
    }

    @Test
    @Order(12)
    @SneakyThrows
    void testUpdateAddressInvalidValue() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        MvcResult provincesResult = mockMvc
                .perform(
                    get("/api/wilayah/provinces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();
        
        ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

        byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
        String provinceCode = provincesResponse.data().get(provinceIndex).code();

        MvcResult citiesResult = mockMvc
                .perform(
                    get("/api/wilayah/cities/" + provinceCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
        String cityCode = citiesResponse.data().get(cityIndex).code();

        MvcResult districtsResult = mockMvc
                .perform(
                    get("/api/wilayah/districts/" + cityCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
        String districtCode = districtsResponse.data().get(districtIndex).code();

        MvcResult subdistrictsResult = mockMvc
                .perform(
                    get("/api/wilayah/subdistricts/" + districtCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
        String subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).name();

        AddressUpdateRequest addressUpdateRequest = AddressUpdateRequest.builder()
                .street("Jalan Kemakmuran Edit")
                .subdistrict(subdistrictName + "Edit")
                .district(districtsResponse.data().get(districtIndex).name() + "Edit")
                .city(citiesResponse.data().get(cityIndex).name() + "Edit")
                .postalCode(String.valueOf(40_000 + random.nextInt(10_000)) + "Edit")
                .build();

        UUID addressId = getRandomAddressId(contactId);

        mockMvc.perform(
            put("/api/contacts/" + contactId + "/addresses/" + addressId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressUpdateRequest))
        ).andExpectAll(
            status().isBadRequest()
        );
    }

    @Test
    @Order(13)
    @SneakyThrows
    void testUpdateAddressNotFound() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        MvcResult provincesResult = mockMvc
                .perform(
                    get("/api/wilayah/provinces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();
        
        ApiResponse<List<WilayahResponse>> provincesResponse = mapper.readValue(provincesResult.getResponse().getContentAsString(), new TypeReference<>() {});

        byte provinceIndex = (byte) random.nextInt(provincesResponse.data().size());
        String provinceCode = provincesResponse.data().get(provinceIndex).code();

        MvcResult citiesResult = mockMvc
                .perform(
                    get("/api/wilayah/cities/" + provinceCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> citiesResponse = mapper.readValue(citiesResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte cityIndex = (byte) random.nextInt(citiesResponse.data().size());
        String cityCode = citiesResponse.data().get(cityIndex).code();

        MvcResult districtsResult = mockMvc
                .perform(
                    get("/api/wilayah/districts/" + cityCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> districtsResponse = mapper.readValue(districtsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte districtIndex = (byte) random.nextInt(districtsResponse.data().size());
        String districtCode = districtsResponse.data().get(districtIndex).code();

        MvcResult subdistrictsResult = mockMvc
                .perform(
                    get("/api/wilayah/subdistricts/" + districtCode)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<List<WilayahResponse>> subdistrictsResponse = mapper.readValue(subdistrictsResult.getResponse().getContentAsString(), new TypeReference<ApiResponse<List<WilayahResponse>>>() {});

        byte subdistrictIndex = (byte) random.nextInt(subdistrictsResponse.data().size());
        String subdistrictName = subdistrictsResponse.data().get(subdistrictIndex).name();

        AddressUpdateRequest addressUpdateRequest = AddressUpdateRequest.builder()
                .street("Jalan Kemakmuran Edit")
                .subdistrict(subdistrictName + "Edit")
                .district(districtsResponse.data().get(districtIndex).name() + "Edit")
                .city(citiesResponse.data().get(cityIndex).name() + "Edit")
                .province(provincesResponse.data().get(provinceIndex).name() + "Edit")
                .postalCode(String.valueOf(40_000 + random.nextInt(10_000)) + "Edit")
                .build();

        mockMvc.perform(
            put("/api/contacts/" + contactId + "/addresses/" + UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressUpdateRequest))
        ).andExpectAll(
            status().isNotFound()
        );

        mockMvc.perform(
            put("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", token)
                .content(mapper.writeValueAsString(addressUpdateRequest))
        ).andExpectAll(
            status().isNotFound()
        );
    }

    @Test
    @Order(14)
    @SneakyThrows
    void testUpdateAddressNoHeader() {
        setData(false);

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
                put("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(15)
    @SneakyThrows
    void testUpdateAddressInvalidToken() {
        setData(false);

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
                put("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(16)
    @SneakyThrows
    void testUpdateAddressExpiredToken() {
        setData(false);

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
                put("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }
    @Test
    @Order(17)
    @SneakyThrows
    void testDeleteAddressSuccess() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();
        UUID addressId = getRandomAddressId(contactId);

        mockMvc.perform(
            delete("/api/contacts/" + contactId + "/addresses/" + addressId)
                .header("Authorization", token)
        ).andExpectAll(
            status().isNoContent()
        );
    }

    @Test
    @Order(18)
    @SneakyThrows
    void testDeleteAddressInvalidValue() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        mockMvc.perform(
            delete("/api/contacts/" + "invalid-uuid" + "/addresses/" + "invalid-uuid")
                .header("Authorization", token)
        ).andExpectAll(
            status().isBadRequest()
        );
    }

    @Test
    @Order(19)
    @SneakyThrows
    void testDeleteAddressNotFound() {
        setData(true);

        LoginRequest userLoginRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(userLoginRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});
        String token = loginResponse.data().token();

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", token)
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> contactSearchResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});
        UUID contactId = contactSearchResponse.data().elements().getFirst().contactId();

        mockMvc.perform(
            delete("/api/contacts/" + contactId + "/addresses/" + UUID.randomUUID())
                .header("Authorization", token)
        ).andExpectAll(
            status().isNotFound()
        );

        mockMvc.perform(
            delete("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                .header("Authorization", token)
        ).andExpectAll(
            status().isNotFound()
        );
    }

    @Test
    @Order(20)
    @SneakyThrows
    void testDeleteAddressNoHeader() {
        setData(false);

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
                delete("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(21)
    @SneakyThrows
    void testDeleteAddressInvalidToken() {
        setData(false);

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
                delete("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(22)
    @SneakyThrows
    void testDeleteAddressExpiredToken() {
        setData(false);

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
                delete("/api/contacts/" + UUID.randomUUID() + "/addresses/" + UUID.randomUUID())
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(23)
    @SneakyThrows
    void testSearchAddressesSuccess() {
        setData(true);

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(loginUserRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(loginResponse.message());
        assertNotNull(loginResponse.data());
        assertNotNull(loginResponse.data().token());
        assertNotNull(loginResponse.data().expiredAt());           

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", loginResponse.data().token())
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> getContactsResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(getContactsResponse.message());
        assertNotNull(getContactsResponse.data());
        assertTrue(getContactsResponse.data().elements().size() != 0);

        ContactResponse contactResponse = getContactsResponse.data().elements().get(random.nextInt(getContactsResponse.data().elements().size()));

        MvcResult addressSearchResult = mockMvc.perform(
            get("/api/contacts/" + contactResponse.contactId() + "/addresses")
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", loginResponse.data().token())
                .param("page", "0")
                .param("size", "200")
        ).andExpectAll(
            status().isOk()
        ).andReturn();

        ApiResponse<AddressSearchResponse> addressSearchResponse = mapper.readValue(addressSearchResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(addressSearchResponse);
        assertNotNull(addressSearchResponse.message());
        assertNotNull(addressSearchResponse.data());
        assertNotNull(addressSearchResponse.data().elements());
        assertTrue(addressSearchResponse.data().elements().size() != 0);
        assertNotNull(addressSearchResponse.data().totalPages());
        assertTrue(addressSearchResponse.data().totalPages() != 0);
        assertNotNull(addressSearchResponse.data().totalElements());
        assertTrue(addressSearchResponse.data().totalElements() != 0);
        assertNotNull(addressSearchResponse.data().numberOfElements());
        assertTrue(addressSearchResponse.data().numberOfElements() != 0);
        assertNotNull(addressSearchResponse.data().pageNumber());
        assertTrue(addressSearchResponse.data().pageNumber() == 0);
        assertNotNull(addressSearchResponse.data().pageSize());
        assertTrue(addressSearchResponse.data().pageSize() != 0);
        assertNotNull(addressSearchResponse.data().isFirst());
        assertTrue(addressSearchResponse.data().isFirst());
        assertNotNull(addressSearchResponse.data().isLast());
        assertTrue(addressSearchResponse.data().isLast());
        assertNotNull(addressSearchResponse.data().hasPrevious());
        assertFalse(addressSearchResponse.data().hasPrevious());
        assertNotNull(addressSearchResponse.data().hasNext());
        assertFalse(addressSearchResponse.data().hasNext());
    }

    @Test
    @Order(24)
    @SneakyThrows
    void testSearchAddressesInvalidInput() {
        setData(false);

        LoginRequest loginUserRequest = LoginRequest.builder()
                .username("Rizki123")
                .password("!Rizki123")
                .build();

        MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(loginUserRequest))
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<TokenResponse> loginResponse = mapper.readValue(loginResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(loginResponse.message());
        assertNotNull(loginResponse.data());
        assertNotNull(loginResponse.data().token());
        assertNotNull(loginResponse.data().expiredAt());           

        MvcResult getContactsResult = mockMvc.perform(
                    get("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", loginResponse.data().token())
                        .param("page", "0")
                        .param("size", "200")
                ).andExpectAll(
                    status().isOk()
                ).andReturn();

        ApiResponse<ContactSearchResponse> getContactsResponse = mapper.readValue(getContactsResult.getResponse().getContentAsString(), new TypeReference<>() {});

        assertNotNull(getContactsResponse.message());
        assertNotNull(getContactsResponse.data());
        assertTrue(getContactsResponse.data().elements().size() != 0);

        mockMvc.perform(
            get("/api/contacts/random-id/addresses")
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", loginResponse.data().token())
                .param("page", "test")
                .param("size", "test")
        ).andExpectAll(
            status().isBadRequest()
        );
    }

    @Test
    @Order(25)
    @SneakyThrows
    void testSearchAddressesNoHeader() {
        setData(false);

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
                get("/api/contacts/random-id/addresses")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(26)
    @SneakyThrows
    void testSearchContactsInvalidToken() {
        setData(false);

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
                get("/api/contacts/random-id/addresses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "invalid-token")
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

    @Test
    @Order(27)
    @SneakyThrows
    void testSearchContactsExpiredToken() {
        setData(false);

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
                get("/api/contacts/random-id/addresses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", user.getToken())
            ).andExpectAll(
                status().isUnauthorized()
            );
        });
    }

}
