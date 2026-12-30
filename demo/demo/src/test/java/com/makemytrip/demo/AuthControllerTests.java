package com.makemytrip.demo;

import com.makemytrip.demo.models.Users;
import com.makemytrip.demo.repositaries.UserRepositary;
import com.makemytrip.demo.services.JwtService;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AuthControllerTests.TestAdminController.class)
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private MongoClient mongoClient;

    @MockitoBean
    private UserRepositary userRepositary;

    private final Map<String, Users> usersById = new ConcurrentHashMap<>();

    @BeforeEach
    void setUpInMemoryRepo() {
        usersById.clear();

        when(userRepositary.findFirstByEmailIgnoreCase(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            return usersById.values().stream()
                    .filter(u -> u.getEmail() != null && email.equalsIgnoreCase(u.getEmail()))
                    .findFirst()
                    .orElse(null);
        });

        when(userRepositary.findById(anyString())).thenAnswer(invocation -> {
            String id = invocation.getArgument(0);
            return Optional.ofNullable(usersById.get(id));
        });

        when(userRepositary.save(any(Users.class))).thenAnswer(invocation -> {
            Users user = invocation.getArgument(0);
            if (user.get_id() == null || user.get_id().isBlank()) {
                user.set_id(UUID.randomUUID().toString());
            }
            usersById.put(user.get_id(), user);
            return user;
        });
    }

    @Test
    void signupReturnsCreatedWithIdUserRoleAndNoPassword() throws Exception {
        String body = """
                {
                  "firstname": "Asha",
                  "lastname": "Patel",
                  "email": "Asha.Patel@Example.com",
                  "password": "Password123!",
                  "phoneNumber": "9876543210",
                  "role": "ADMIN"
                }
                """;

        MvcResult result = mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("asha.patel@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        assertNoPasswordLeak(result.getResponse().getContentAsString());
    }

    @Test
    void signupDuplicateEmailReturnsConflict() throws Exception {
        String firstBody = """
                {
                  "firstname": "Asha",
                  "email": "asha@example.com",
                  "password": "Password123!"
                }
                """;
        String duplicateBody = """
                {
                  "firstname": "Asha Two",
                  "email": "ASHA@Example.com",
                  "password": "Password123!"
                }
                """;

        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("An account with this email already exists"));
    }

    @Test
    void signupDuplicateKeyExceptionReturnsConflict() throws Exception {
        when(userRepositary.save(any(Users.class)))
                .thenThrow(new DuplicateKeyException("duplicate email index"));

        String body = """
                {
                  "firstname": "Asha",
                  "email": "race@example.com",
                  "password": "Password123!"
                }
                """;

        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("An account with this email already exists"));
    }

    @Test
    void signupValidationErrorsReturnBadRequest() throws Exception {
        String body = """
                {
                  "firstname": "",
                  "email": "not-an-email",
                  "password": "short"
                }
                """;

        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.firstname").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.email").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.password").isNotEmpty());
    }

    @Test
    void loginWithCorrectCredentialsReturnsJwtAndNoPassword() throws Exception {
        signupSampleUser();

        String loginBody = """
                {
                  "email": "ASHA@Example.com",
                  "password": "Password123!"
                }
                """;

        MvcResult result = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(3600))
                .andExpect(jsonPath("$.user.id").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("asha@example.com"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andReturn();

        assertNoPasswordLeak(result.getResponse().getContentAsString());
    }

    @Test
    void loginWrongPasswordAndUnknownEmailReturnSameUnauthorizedMessage() throws Exception {
        signupSampleUser();

        String wrongPasswordBody = """
                {
                  "email": "asha@example.com",
                  "password": "WrongPassword!"
                }
                """;
        String unknownEmailBody = """
                {
                  "email": "nobody@example.com",
                  "password": "Password123!"
                }
                """;

        MvcResult wrongPw = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPasswordBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andReturn();

        MvcResult unknownEmail = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownEmailBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andReturn();

        String wrongPwMsg = objectMapper.readTree(wrongPw.getResponse().getContentAsString())
                .get("message").asString();
        String unknownEmailMsg = objectMapper.readTree(unknownEmail.getResponse().getContentAsString())
                .get("message").asString();

        assertThat(wrongPwMsg).isEqualTo("Invalid email or password");
        assertThat(unknownEmailMsg).isEqualTo(wrongPwMsg);
    }

    @Test
    void meRequiresValidTokenAndReturnsUserWithoutPassword() throws Exception {
        mockMvc.perform(get("/user/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication required"));

        String token = signupAndLoginForToken();

        MvcResult result = mockMvc.perform(get("/user/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        assertNoPasswordLeak(result.getResponse().getContentAsString());
    }

    @Test
    void adminEndpointEnforcesRole() throws Exception {
        mockMvc.perform(get("/admin/test"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        String userToken = signupAndLoginForToken();
        mockMvc.perform(get("/admin/test")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        Users admin = new Users("admin-id-1", "Site", "Admin", "admin@example.com", "hashed", "ADMIN", null);
        String adminToken = jwtService.generateToken(admin);
        mockMvc.perform(get("/admin/test")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void corsAllowsConfiguredOriginAndBlocksOtherOrigins() throws Exception {
        mockMvc.perform(options("/user/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

        mockMvc.perform(options("/user/login")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownPageAndWrongContentTypeKeepTheirOwnStatus() throws Exception {
        mockMvc.perform(get("/flights/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void passwordOver72BytesReturnsBadRequest() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "firstname", "Asha", "email", "long@example.com", "password", "\u20B9".repeat(30)));

        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password is too long"));
    }

    @Test
    void rootEndpointRemainsPublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    private void signupSampleUser() throws Exception {
        String body = """
                {
                  "firstname": "Asha",
                  "lastname": "Patel",
                  "email": "asha@example.com",
                  "password": "Password123!"
                }
                """;
        mockMvc.perform(post("/user/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    private String signupAndLoginForToken() throws Exception {
        signupSampleUser();
        String loginBody = """
                {
                  "email": "asha@example.com",
                  "password": "Password123!"
                }
                """;
        MvcResult result = mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asString();
    }

    private void assertNoPasswordLeak(String responseBody) {
        assertThat(responseBody.toLowerCase()).doesNotContain("password");
        assertThat(responseBody).doesNotContain("$2a$").doesNotContain("$2b$").doesNotContain("$2y$");
    }

    @TestConfiguration
    static class TestAdminController {
        @RestController
        static class AdminTestEndpoint {
            @GetMapping("/admin/test")
            public String adminOnly() {
                return "ok";
            }
        }
    }
}
