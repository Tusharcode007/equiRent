package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.TreeSet;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository items;
    private final LendingDeskProfileRepository profiles;

    public EquipmentItemService(EquipmentItemRepository items, LendingDeskProfileRepository profiles) {
        this.items = items;
        this.profiles = profiles;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = getOwner(request.ownerId());
        return toResponse(items.save(
                new EquipmentItem(request.name(), request.description(), request.tags(), owner)));
    }

    public List<EquipmentItemResponse> findAll() {
        return toResponses(items.findAll(Sort.by("id")));
    }

    public EquipmentItemResponse findById(Long id) {
        return toResponse(getItem(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = getItem(id);
        item.setOwner(getOwner(request.ownerId()));
        item.setName(request.name());
        item.setDescription(request.description());
        item.setTags(request.tags());
        return toResponse(items.save(item));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = getItem(id);
        if (request.ownerId() != null) {
            item.setOwner(getOwner(request.ownerId()));
        }
        if (request.name() != null) {
            item.setName(request.name());
        }
        if (request.description() != null) {
            item.setDescription(request.description());
        }
        if (request.tags() != null) {
            item.setTags(request.tags());
        }
        return toResponse(items.save(item));
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        return toResponses(items.findDistinctByTag(tag.strip()));
    }

    /** An unknown owner is an error, while a known owner without items has an empty list. */
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profiles.existsById(ownerId)) {
            throw ownerNotFound(ownerId);
        }
        return toResponses(items.findByOwner_Id(ownerId));
    }

    private EquipmentItem getItem(Long id) {
        return items.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing " + id + " not found"));
    }

    private LendingDeskProfile getOwner(Long ownerId) {
        return profiles.findById(ownerId).orElseThrow(() -> ownerNotFound(ownerId));
    }

    private ResponseStatusException ownerNotFound(Long ownerId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner " + ownerId + " not found");
    }

    private List<EquipmentItemResponse> toResponses(List<EquipmentItem> found) {
        return found.stream().map(this::toResponse).toList();
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        return new EquipmentItemResponse(item.getId(), item.getName(), item.getDescription(),
                new TreeSet<>(item.getTags()), item.getOwner().getId());
    }
}
