package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.TreeSet;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profiles;

    public LendingDeskProfileService(LendingDeskProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        requireEmailAvailable(request.email(), null);
        return save(new LendingDeskProfile(request.name(), request.email(), request.description(), request.tags()));
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profiles.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = getProfile(id);
        requireEmailAvailable(request.email(), id);
        profile.setName(request.name());
        profile.setEmail(request.email());
        profile.setDescription(request.description());
        profile.setTags(request.tags());
        return save(profile);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = getProfile(id);
        // Checked before any setter runs, because the lookup would flush pending changes.
        if (request.email() != null) {
            requireEmailAvailable(request.email(), id);
            profile.setEmail(request.email());
        }
        if (request.name() != null) {
            profile.setName(request.name());
        }
        if (request.description() != null) {
            profile.setDescription(request.description());
        }
        if (request.tags() != null) {
            profile.setTags(request.tags());
        }
        return save(profile);
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        return profiles.findDistinctByTag(tag.strip()).stream().map(this::toResponse).toList();
    }

    private LendingDeskProfile getProfile(Long id) {
        return profiles.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile " + id + " not found"));
    }

    private void requireEmailAvailable(String email, Long currentId) {
        profiles.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw emailConflict(null);
                });
    }

    private LendingDeskProfileResponse save(LendingDeskProfile profile) {
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            // Another request took the email after the check above. It is the only constraint
            // that validated input can still violate.
            throw emailConflict(e);
        }
    }

    private ResponseStatusException emailConflict(Throwable cause) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use", cause);
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), new TreeSet<>(profile.getTags()));
    }
}
