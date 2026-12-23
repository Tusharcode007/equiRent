package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts the application twice against the same database file, using the real (non-test) settings. */
class PersistenceAcrossRestartTests {

    @TempDir
    private Path directory;

    @Test
    void recordsAndTheirRelationshipSurviveARestart() {
        Long deskId;
        try (ConfigurableApplicationContext firstRun = start()) {
            LendingDeskProfile desk = firstRun.getBean(LendingDeskProfileRepository.class).save(new LendingDeskProfile(
                    "Media Lab Lending Desk", "media-desk@example.test", "Camera and audio equipment", Set.of("media")));
            firstRun.getBean(EquipmentItemRepository.class).save(new EquipmentItem(
                    "Camera CAM-014", "Mirrorless camera kit with battery and bag", Set.of("camera"), desk));
            deskId = desk.getId();
        }

        try (ConfigurableApplicationContext secondRun = start()) {
            EquipmentItemRepository items = secondRun.getBean(EquipmentItemRepository.class);

            assertThat(secondRun.getBean(LendingDeskProfileRepository.class).findDistinctByTag("media"))
                    .extracting(LendingDeskProfile::getId).containsExactly(deskId);
            assertThat(items.findDistinctByTag("camera"))
                    .extracting(EquipmentItem::getName).containsExactly("Camera CAM-014");
            assertThat(items.findByOwner_Id(deskId)).hasSize(1);
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(CampusEquipmentLendingApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + directory.resolve("lending"));
    }
}
