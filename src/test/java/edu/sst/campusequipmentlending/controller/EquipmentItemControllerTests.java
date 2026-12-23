package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.AfterEach;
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
class EquipmentItemControllerTests {

    private static final long UNKNOWN_ID = 999_999;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private LendingDeskProfileRepository profiles;

    @Autowired
    private EquipmentItemRepository items;

    private Long mediaId;
    private Long workshopId;
    private Long cameraId;

    @BeforeEach
    void createDesksAndCamera() {
        profiles.deleteAll();
        LendingDeskProfile media = profiles.save(new LendingDeskProfile("Media Lab Lending Desk",
                "media-desk@example.test", "Camera and audio equipment", Set.of("media")));
        mediaId = media.getId();
        workshopId = profiles.save(new LendingDeskProfile("Workshop Desk",
                "workshop@example.test", "Toolkits", Set.of("tools"))).getId();
        cameraId = items.save(new EquipmentItem("Camera CAM-014", "Mirrorless camera kit with battery and bag",
                Set.of("camera", "Video"), media)).getId();
    }

    /** Items go first because they refer to profiles, which other tests also clear. */
    @AfterEach
    void deleteItems() {
        items.deleteAll();
    }

    @Test
    void createReturns201WithTheStoredListing() throws Exception {
        String body = toolkit(workshopId);

        send(post("/api/listings"), body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(content().json(body));
    }

    @Test
    void responseContainsOnlyDtoFields() throws Exception {
        mvc.perform(get("/api/listings/{id}", cameraId))
                .andExpect(status().isOk())
                .andExpect(content().json(camera("Camera CAM-014", mediaId), JsonCompareMode.STRICT));
    }

    @Test
    void findAllReturnsEveryListing() throws Exception {
        mvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + camera("Camera CAM-014", mediaId) + "]", JsonCompareMode.STRICT));
    }

    @Test
    void findAllReturnsAnEmptyArrayWhenThereAreNoListings() throws Exception {
        items.deleteAll();

        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(content().string("[]"));
    }

    @Test
    void replaceChangesEveryFieldButNeverTheId() throws Exception {
        String body = toolkit(workshopId);

        send(put("/api/listings/{id}", cameraId), body.replace("{\"name\"", "{\"id\": 12345, \"name\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cameraId));

        mvc.perform(get("/api/listings/{id}", cameraId)).andExpect(content().json(body));
    }

    @Test
    void replaceRequiresTheFullState() throws Exception {
        send(put("/api/listings/{id}", cameraId), "{\"name\": \"Only a name\"}").andExpect(status().isBadRequest());
    }

    @Test
    void patchingOneFieldPreservesTheRest() throws Exception {
        send(patch("/api/listings/{id}", cameraId), "{\"name\": \"Camera CAM-015\"}").andExpect(status().isOk());

        mvc.perform(get("/api/listings/{id}", cameraId))
                .andExpect(content().json(camera("Camera CAM-015", mediaId), JsonCompareMode.STRICT));
    }

    @Test
    void patchCanMoveAListingToAnotherDesk() throws Exception {
        send(patch("/api/listings/{id}", cameraId), "{\"ownerId\": %d}".formatted(workshopId))
                .andExpect(status().isOk())
                .andExpect(content().json(camera("Camera CAM-014", workshopId), JsonCompareMode.STRICT));

        mvc.perform(get("/api/listings/by-owner/{id}", mediaId)).andExpect(content().string("[]"));
    }

    @Test
    void patchTreatsExplicitNullAsNotSupplied() throws Exception {
        send(patch("/api/listings/{id}", cameraId),
                "{\"name\": null, \"description\": null, \"tags\": null, \"ownerId\": null}")
                .andExpect(status().isOk())
                .andExpect(content().json(camera("Camera CAM-014", mediaId), JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\": \" \"}",
            "{\"description\": \"\"}",
            "{\"tags\": [null]}",
            "{\"ownerId\": \"abc\"}"})
    void patchRejectsInvalidValues(String body) throws Exception {
        send(patch("/api/listings/{id}", cameraId), body).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{not json",
            "{\"name\": \"\", \"description\": \"d\", \"tags\": [], \"ownerId\": 1}",
            "{\"name\": \"n\", \"description\": \"d\", \"tags\": []}",
            "{\"name\": \"n\", \"description\": \"d\", \"ownerId\": 1}"})
    void createRejectsInvalidInput(String body) throws Exception {
        send(post("/api/listings"), body).andExpect(status().isBadRequest());
    }

    @Test
    void searchIgnoresCaseAndMatchesOnlyCompleteTags() throws Exception {
        mvc.perform(get("/api/listings/search").param("tag", "CAMERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(cameraId));
        mvc.perform(get("/api/listings/search").param("tag", "cam"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void searchRequiresATag() throws Exception {
        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search").param("tag", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void ownerLookupReturnsOnlyThatOwnersListings() throws Exception {
        send(post("/api/listings"), toolkit(workshopId)).andExpect(status().isCreated());

        mvc.perform(get("/api/listings/by-owner/{id}", mediaId))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + camera("Camera CAM-014", mediaId) + "]", JsonCompareMode.STRICT));
    }

    @Test
    void ownerLookupSeparatesAnOwnerWithoutListingsFromAnUnknownOwner() throws Exception {
        mvc.perform(get("/api/listings/by-owner/{id}", workshopId))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
        mvc.perform(get("/api/listings/by-owner/{id}", UNKNOWN_ID)).andExpect(status().isNotFound());
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mvc.perform(get("/api/listings/{id}", UNKNOWN_ID)).andExpect(status().isNotFound());
        send(put("/api/listings/{id}", UNKNOWN_ID), toolkit(mediaId)).andExpect(status().isNotFound());
        send(patch("/api/listings/{id}", UNKNOWN_ID), "{\"name\": \"x\"}").andExpect(status().isNotFound());
    }

    @Test
    void unknownOwnerReturns404AndChangesNothing() throws Exception {
        send(post("/api/listings"), toolkit(UNKNOWN_ID)).andExpect(status().isNotFound());
        send(put("/api/listings/{id}", cameraId), toolkit(UNKNOWN_ID)).andExpect(status().isNotFound());
        send(patch("/api/listings/{id}", cameraId), "{\"name\": \"x\", \"ownerId\": %d}".formatted(UNKNOWN_ID))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/listings"))
                .andExpect(content().json("[" + camera("Camera CAM-014", mediaId) + "]", JsonCompareMode.STRICT));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String toolkit(long ownerId) {
        return """
                {"name": "Toolkit TK-001", "description": "Screwdrivers and pliers", "tags": ["tools"], "ownerId": %d}
                """.formatted(ownerId);
    }

    private String camera(String name, long ownerId) {
        return """
                {"id": %d, "name": "%s", "description": "Mirrorless camera kit with battery and bag",
                 "tags": ["Video", "camera"], "ownerId": %d}
                """.formatted(cameraId, name, ownerId);
    }
}
