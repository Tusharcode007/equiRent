package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record LendingDeskProfileResponse(Long id, String name, String email, String description, Set<String> tags) {
}
