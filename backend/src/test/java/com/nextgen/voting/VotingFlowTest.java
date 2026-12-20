package com.nextgen.voting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nextgen.voting.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

class VotingFlowTest extends IntegrationTestBase {

    private String admin;

    @BeforeEach
    void loginAdmin() throws Exception {
        admin = adminToken();
    }

    private long addPosition(String name) throws Exception {
        ResultActions r = postJson("/api/admin/positions", """
                {"name": "%s"}
                """.formatted(name), admin).andExpect(status().isCreated());
        return Long.parseLong(read(r, "$.id"));
    }

    private long addCandidate(String name, long positionId) throws Exception {
        ResultActions r = mvc.perform(withToken(multipart("/api/admin/candidates")
                        .param("name", name)
                        .param("positionId", String.valueOf(positionId))
                        .param("description", "Manifesto"), admin))
                .andExpect(status().isCreated());
        return Long.parseLong(read(r, "$.id"));
    }

    private ResultActions vote(String token, long candidateId) throws Exception {
        return postJson("/api/student/votes", """
                {"candidateId": %d}
                """.formatted(candidateId), token);
    }

    private void startElection() throws Exception {
        postJson("/api/admin/election/start", "{}", admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void studentVotesOnceAndResultsAreCounted() throws Exception {
        long president = addPosition("President");
        long rahul = addCandidate("Rahul", president);
        addCandidate("Priya", president);
        startElection();
        String student = studentToken("Z1", "s1@example.com");

        vote(student, rahul).andExpect(status().isCreated());

        mvc.perform(withToken(get("/api/student/me"), student))
                .andExpect(jsonPath("$.votedPositionIds[0]").value(president));
        mvc.perform(withToken(get("/api/admin/results"), admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].positionName").value("President"))
                .andExpect(jsonPath("$[0].totalVotes").value(1))
                .andExpect(jsonPath("$[0].candidates[0].name").value("Rahul"))
                .andExpect(jsonPath("$[0].candidates[0].votes").value(1))
                .andExpect(jsonPath("$[0].candidates[1].votes").value(0));
    }

    @Test
    void secondVoteForSamePositionIsRejected() throws Exception {
        long president = addPosition("President");
        long rahul = addCandidate("Rahul", president);
        long priya = addCandidate("Priya", president);
        startElection();
        String student = studentToken("Z1", "s1@example.com");

        vote(student, rahul).andExpect(status().isCreated());
        vote(student, priya)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("You have already voted for President."));
    }

    @Test
    void studentCanVoteOnceInEachPosition() throws Exception {
        long president = addPosition("President");
        long secretary = addPosition("Secretary");
        long a = addCandidate("A", president);
        long b = addCandidate("B", secretary);
        startElection();
        String student = studentToken("Z1", "s1@example.com");

        vote(student, a).andExpect(status().isCreated());
        vote(student, b).andExpect(status().isCreated());
    }

    @Test
    void votingIsRefusedWhileElectionIsStopped() throws Exception {
        long candidate = addCandidate("Rahul", addPosition("President"));
        String student = studentToken("Z1", "s1@example.com");

        vote(student, candidate)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Voting is closed right now."));
    }

    @Test
    void electionCannotStartWithoutCandidates() throws Exception {
        postJson("/api/admin/election/start", "{}", admin).andExpect(status().isConflict());
    }

    @Test
    void resetDeletesAllVotes() throws Exception {
        long candidate = addCandidate("Rahul", addPosition("President"));
        startElection();
        vote(studentToken("Z1", "s1@example.com"), candidate).andExpect(status().isCreated());

        postJson("/api/admin/election/reset", "{}", admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
        mvc.perform(withToken(get("/api/admin/results"), admin))
                .andExpect(jsonPath("$[0].totalVotes").value(0));
    }

    @Test
    void candidatesCannotBeDeletedDuringAnActiveElection() throws Exception {
        long candidate = addCandidate("Rahul", addPosition("President"));
        startElection();
        mvc.perform(withToken(delete("/api/admin/candidates/" + candidate), admin))
                .andExpect(status().isConflict());
    }

    @Test
    void candidatePhotoMustBeAnImage() throws Exception {
        long president = addPosition("President");
        MockMultipartFile notAnImage = new MockMultipartFile("photo", "virus.exe", "application/octet-stream", new byte[]{1, 2, 3});
        mvc.perform(withToken(multipart("/api/admin/candidates").file(notAnImage)
                        .param("name", "Rahul").param("positionId", String.valueOf(president)), admin))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ballotIsPublic() throws Exception {
        addCandidate("Rahul", addPosition("President"));
        mvc.perform(get("/api/public/ballot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].candidates[0].name").value("Rahul"));
    }

    @Test
    void adminApiNeedsAnAdminToken() throws Exception {
        String student = studentToken("Z1", "s1@example.com");
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
        mvc.perform(withToken(get("/api/admin/stats"), student)).andExpect(status().isForbidden());
        mvc.perform(withToken(get("/api/admin/stats"), "not-a-real-token")).andExpect(status().isUnauthorized());
        mvc.perform(withToken(get("/api/admin/stats"), admin)).andExpect(status().isOk());
    }

    @Test
    void studentApiNeedsAStudentToken() throws Exception {
        mvc.perform(withToken(get("/api/student/me"), admin)).andExpect(status().isForbidden());
    }

    @Test
    void removingAClassDeletesItsStudents() throws Exception {
        registerAndVerify("Z1", "s1@example.com");
        registerAndVerify("Z2", "s2@example.com");
        mvc.perform(withToken(delete("/api/admin/students").param("className", "TE").param("division", "A"), admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(2));
    }
}
