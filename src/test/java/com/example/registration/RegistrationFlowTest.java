package com.example.registration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Runs the real application, security included, against an in-memory database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class RegistrationFlowTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void registersSignsInAndSignsOut() throws Exception {
        register("flow@example.com", "secret123")
                .andExpect(status().isCreated())
                .andExpect(content().string(not(containsString("password"))));

        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", "Flow@Example.com").param("password", "secret123"))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("flow@example.com")));

        mvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me")).andExpect(status().isNoContent());
    }

    @Test
    void rejectsADuplicateEmail() throws Exception {
        register("twice@example.com", "secret123").andExpect(status().isCreated());
        register("TWICE@example.com", "secret123").andExpect(status().isConflict());
    }

    @Test
    void rejectsAWeakPassword() throws Exception {
        register("weak@example.com", "short")
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("\"password\"")));
    }

    @Test
    void rejectsAWrongPassword() throws Exception {
        register("wrong@example.com", "secret123").andExpect(status().isCreated());
        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", "wrong@example.com").param("password", "secret124"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAPostWithoutACsrfToken() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    private ResultActions register(String email, String password) throws Exception {
        String body = "{\"firstName\":\"Asha\",\"lastName\":\"Rao\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\"}";
        return mvc.perform(post("/api/users").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
