package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class LendingDeskProfileRepositoryTests {

    @Autowired
    private LendingDeskProfileRepository profiles;

    @Test
    void savingGeneratesAnId() {
        assertThat(save("media-desk@example.test", "media").getId()).isNotNull();
    }

    @Test
    void findsEmailIgnoringCase() {
        LendingDeskProfile saved = save("Media-Desk@Example.test", "media");

        assertThat(profiles.findByEmailIgnoreCase("MEDIA-DESK@example.TEST")).contains(saved);
        assertThat(profiles.findByEmailIgnoreCase("other@example.test")).isEmpty();
    }

    @Test
    void databaseRejectsEmailsThatDifferOnlyByCase() {
        save("media-desk@example.test", "media");

        assertThatThrownBy(() -> save("MEDIA-DESK@example.test", "audio"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void tagSearchIgnoresCaseAndReturnsEachProfileOnce() {
        LendingDeskProfile saved = save("media-desk@example.test", "media", "Media", "audio");

        assertThat(profiles.findDistinctByTag("mEdIa")).containsExactly(saved);
    }

    @Test
    void tagSearchMatchesOnlyCompleteTags() {
        save("media-desk@example.test", "media");

        assertThat(profiles.findDistinctByTag("med")).isEmpty();
        assertThat(profiles.findDistinctByTag("%")).isEmpty();
    }

    private LendingDeskProfile save(String email, String... tags) {
        return profiles.saveAndFlush(
                new LendingDeskProfile("Media Lab Lending Desk", email, "Camera and audio equipment", Set.of(tags)));
    }
}
