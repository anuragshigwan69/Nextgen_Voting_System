package com.nextgen.voting.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.repository.*;
import com.nextgen.voting.service.ElectionService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;

/**
 * Starts the whole Spring Boot app against an in-memory H2 database and gives every test
 * a clean database plus helpers for logging in.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTestBase.TestConfig.class)
public abstract class IntegrationTestBase {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        CapturingOtpSender capturingOtpSender() {
            return new CapturingOtpSender();
        }
    }

    protected static final String ADMIN_USERNAME = "admin";
    protected static final String ADMIN_PASSWORD = "ChangeMe@123";
    protected static final String STUDENT_PASSWORD = "Secret@123";

    @Autowired protected MockMvc mvc;
    @Autowired protected CapturingOtpSender otpSender;
    @Autowired protected VoteRepository voteRepository;
    @Autowired protected CandidateRepository candidateRepository;
    @Autowired protected PositionRepository positionRepository;
    @Autowired protected StudentRepository studentRepository;
    @Autowired protected OtpTokenRepository otpTokenRepository;
    @Autowired protected ElectionService electionService;

    @BeforeEach
    void cleanDatabase() {
        voteRepository.deleteAllInBatch();
        candidateRepository.deleteAllInBatch();
        positionRepository.deleteAllInBatch();
        otpTokenRepository.deleteAllInBatch();
        studentRepository.deleteAllInBatch();
        electionService.reset();
        otpSender.clear();
    }

    // ---------- request helpers ----------

    protected ResultActions postJson(String url, String json) throws Exception {
        return postJson(url, json, null);
    }

    protected ResultActions postJson(String url, String json, String token) throws Exception {
        return mvc.perform(withToken(post(url).contentType(MediaType.APPLICATION_JSON).content(json), token));
    }

    protected static <B extends AbstractMockHttpServletRequestBuilder<B>> B withToken(B request, String token) {
        return token == null ? request : request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    protected static String read(ResultActions result, String jsonPath) throws Exception {
        Object value = JsonPath.read(result.andReturn().getResponse().getContentAsString(), jsonPath);
        return String.valueOf(value);
    }

    // ---------- login helpers ----------

    protected String adminToken() throws Exception {
        ResultActions result = postJson("/api/auth/admin/login",
                """
                {"username": "%s", "password": "%s"}
                """.formatted(ADMIN_USERNAME, ADMIN_PASSWORD))
                .andExpect(status().isOk());
        return read(result, "$.token");
    }

    protected ResultActions register(String zprn, String email) throws Exception {
        return postJson("/api/auth/register",
                """
                {"name": "Test Student", "zprn": "%s", "email": "%s",
                 "className": "TE", "division": "a", "password": "%s"}
                """.formatted(zprn, email, STUDENT_PASSWORD));
    }

    protected void registerAndVerify(String zprn, String email) throws Exception {
        register(zprn, email).andExpect(status().isOk());
        postJson("/api/auth/register/verify",
                """
                {"email": "%s", "otp": "%s"}
                """.formatted(email, otpSender.lastCode(email, OtpPurpose.REGISTER)))
                .andExpect(status().isOk());
    }

    protected String studentToken(String zprn, String email) throws Exception {
        registerAndVerify(zprn, email);
        return loginWithOtp(zprn, email, STUDENT_PASSWORD);
    }

    protected String loginWithOtp(String zprn, String email, String password) throws Exception {
        postJson("/api/auth/login",
                """
                {"zprn": "%s", "password": "%s"}
                """.formatted(zprn, password))
                .andExpect(status().isOk());
        ResultActions result = postJson("/api/auth/login/verify",
                """
                {"zprn": "%s", "otp": "%s"}
                """.formatted(zprn, otpSender.lastCode(email, OtpPurpose.LOGIN)))
                .andExpect(status().isOk());
        return read(result, "$.token");
    }
}
