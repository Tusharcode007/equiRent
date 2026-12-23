package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class EquipmentItemRepositoryTests {

    @Autowired
    private LendingDeskProfileRepository profiles;

    @Autowired
    private EquipmentItemRepository items;

    private LendingDeskProfile mediaDesk;

    @BeforeEach
    void createDesk() {
        mediaDesk = profiles.save(new LendingDeskProfile(
                "Media Lab Lending Desk", "media-desk@example.test", "Camera and audio equipment", Set.of("media")));
    }

    @Test
    void oneProfileCanOwnSeveralItems() {
        LendingDeskProfile otherDesk = profiles.save(new LendingDeskProfile(
                "Workshop Desk", "workshop@example.test", "Toolkits", Set.of("tools")));
        EquipmentItem camera = save("Camera CAM-014", mediaDesk, "camera");
        EquipmentItem microphone = save("Microphone MIC-002", mediaDesk, "audio");
        save("Toolkit TK-001", otherDesk, "tools");

        assertThat(items.findByOwner_Id(mediaDesk.getId())).containsExactlyInAnyOrder(camera, microphone);
    }

    @Test
    void ownerWithoutItemsHasAnEmptyList() {
        assertThat(items.findByOwner_Id(mediaDesk.getId())).isEmpty();
    }

    @Test
    void itemWithoutAnOwnerIsRejected() {
        assertThatThrownBy(() -> save("Camera CAM-014", null, "camera"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void tagSearchIgnoresCaseAndReturnsEachItemOnce() {
        EquipmentItem camera = save("Camera CAM-014", mediaDesk, "camera", "Camera");

        assertThat(items.findDistinctByTag("CAMERA")).containsExactly(camera);
        assertThat(items.findDistinctByTag("cam")).isEmpty();
    }

    private EquipmentItem save(String name, LendingDeskProfile owner, String... tags) {
        return items.saveAndFlush(
                new EquipmentItem(name, "Mirrorless camera kit with battery and bag", Set.of(tags), owner));
    }
}
