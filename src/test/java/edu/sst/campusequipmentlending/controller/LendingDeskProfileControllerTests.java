package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LendingDeskProfileControllerTests {

    private static final long UNKNOWN_ID = 999_999;

    private static final String VALID_BODY = """
            {"name": "Workshop Desk", "email": "workshop@example.test", "description": "Toolkits", "tags": ["tools"]}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private LendingDeskProfileRepository profiles;

    private Long mediaId;

    @BeforeEach
    void createMediaDesk() {
        profiles.deleteAll();
        mediaId = profiles.save(new LendingDeskProfile("Media Lab Lending Desk", "media-desk@example.test",
                "Camera and audio equipment", Set.of("media", "Audio"))).getId();
    }

    @Test
    void createReturns201WithTheStoredProfile() throws Exception {
        send(post("/api/profiles"), VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(content().json(VALID_BODY));
    }

    @Test
    void responseContainsOnlyDtoFields() throws Exception {
        mvc.perform(get("/api/profiles/{id}", mediaId))
                .andExpect(status().isOk())
                .andExpect(content().json(mediaDesk("Media Lab Lending Desk"), JsonCompareMode.STRICT));
    }

    @Test
    void findAllReturnsEveryProfile() throws Exception {
        mvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + mediaDesk("Media Lab Lending Desk") + "]", JsonCompareMode.STRICT));
    }

    @Test
    void findAllReturnsAnEmptyArrayWhenThereAreNoProfiles() throws Exception {
        profiles.deleteAll();

        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(content().string("[]"));
    }

    @Test
    void replaceChangesEveryFieldButNeverTheId() throws Exception {
        send(put("/api/profiles/{id}", mediaId), VALID_BODY.replace("{\"name\"", "{\"id\": 12345, \"name\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mediaId));

        mvc.perform(get("/api/profiles/{id}", mediaId)).andExpect(content().json(VALID_BODY));
    }

    @Test
    void replaceCanKeepItsOwnEmail() throws Exception {
        send(put("/api/profiles/{id}", mediaId),
                VALID_BODY.replace("workshop@example.test", "Media-Desk@example.test"))
                .andExpect(status().isOk());
    }

    @Test
    void replaceRequiresTheFullState() throws Exception {
        send(put("/api/profiles/{id}", mediaId), "{\"name\": \"Only a name\"}").andExpect(status().isBadRequest());
    }

    @Test
    void patchingOneFieldPreservesTheRest() throws Exception {
        send(patch("/api/profiles/{id}", mediaId), "{\"name\": \"Renamed Desk\"}").andExpect(status().isOk());

        mvc.perform(get("/api/profiles/{id}", mediaId))
                .andExpect(content().json(mediaDesk("Renamed Desk"), JsonCompareMode.STRICT));
    }

    @Test
    void patchTreatsExplicitNullAsNotSupplied() throws Exception {
        send(patch("/api/profiles/{id}", mediaId),
                "{\"name\": null, \"email\": null, \"description\": null, \"tags\": null}")
                .andExpect(status().isOk())
                .andExpect(content().json(mediaDesk("Media Lab Lending Desk"), JsonCompareMode.STRICT));
    }

    @Test
    void patchReplacesTheWholeTagSet() throws Exception {
        send(patch("/api/profiles/{id}", mediaId), "{\"tags\": [\"video\"]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("video"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\": \" \"}",
            "{\"email\": \"\"}",
            "{\"email\": \"not-an-email\"}",
            "{\"description\": \"\"}",
            "{\"tags\": [\" \"]}",
            "{\"tags\": [null]}"})
    void patchRejectsInvalidValues(String body) throws Exception {
        send(patch("/api/profiles/{id}", mediaId), body).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{not json",
            "{\"name\": \"\", \"email\": \"a@example.test\", \"description\": \"d\", \"tags\": []}",
            "{\"name\": \"n\", \"email\": \"not-an-email\", \"description\": \"d\", \"tags\": []}",
            "{\"name\": \"n\", \"email\": \"a@example.test\", \"description\": \"d\"}",
            "{\"name\": \"n\", \"email\": \"a@example.test\", \"description\": \"d\", \"tags\": [\"\"]}"})
    void createRejectsInvalidInput(String body) throws Exception {
        send(post("/api/profiles"), body).andExpect(status().isBadRequest());
    }

    @Test
    void searchIgnoresCaseAndSurroundingSpaces() throws Exception {
        mvc.perform(get("/api/profiles/search").param("tag", " mEdIa "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(mediaId));
    }

    @Test
    void searchFindsTagsThatWereSubmittedWithSpaces() throws Exception {
        send(post("/api/profiles"), VALID_BODY.replace("\"tools\"", "\" tools \"")).andExpect(status().isCreated());

        mvc.perform(get("/api/profiles/search").param("tag", "tools"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void searchWithoutMatchesReturnsAnEmptyArray() throws Exception {
        mvc.perform(get("/api/profiles/search").param("tag", "med"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void searchRequiresATag() throws Exception {
        mvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mvc.perform(get("/api/profiles/{id}", UNKNOWN_ID)).andExpect(status().isNotFound());
        send(put("/api/profiles/{id}", UNKNOWN_ID), VALID_BODY).andExpect(status().isNotFound());
        send(patch("/api/profiles/{id}", UNKNOWN_ID), "{\"name\": \"x\"}").andExpect(status().isNotFound());
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mvc.perform(get("/api/profiles/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void duplicateEmailReturns409AndChangesNothing() throws Exception {
        String takenEmail = VALID_BODY.replace("workshop@example.test", "MEDIA-DESK@example.test");
        Long otherId = profiles.save(new LendingDeskProfile(
                "Other Desk", "other@example.test", "Other", Set.of("other"))).getId();

        send(post("/api/profiles"), takenEmail).andExpect(status().isConflict());
        send(put("/api/profiles/{id}", otherId), takenEmail).andExpect(status().isConflict());
        send(patch("/api/profiles/{id}", otherId), "{\"name\": \"x\", \"email\": \"media-desk@example.test\"}")
                .andExpect(status().isConflict());

        mvc.perform(get("/api/profiles/{id}", otherId))
                .andExpect(jsonPath("$.name").value("Other Desk"))
                .andExpect(jsonPath("$.email").value("other@example.test"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String mediaDesk(String name) {
        return """
                {"id": %d, "name": "%s", "email": "media-desk@example.test",
                 "description": "Camera and audio equipment", "tags": ["Audio", "media"]}
                """.formatted(mediaId, name);
    }
}
