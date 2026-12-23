package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class LendingDeskProfileController {

    private final LendingDeskProfileService service;

    public LendingDeskProfileController(LendingDeskProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LendingDeskProfileResponse create(@Valid @RequestBody LendingDeskProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<LendingDeskProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LendingDeskProfileResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public LendingDeskProfileResponse replace(@PathVariable Long id,
                                              @Valid @RequestBody LendingDeskProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public LendingDeskProfileResponse patch(@PathVariable Long id,
                                            @Valid @RequestBody LendingDeskProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public List<LendingDeskProfileResponse> searchByTag(@RequestParam @NotBlank String tag) {
        return service.searchByTag(tag);
    }
}
