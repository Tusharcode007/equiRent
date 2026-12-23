package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** A field that is missing or explicitly null is left unchanged. Supplied text must not be blank. */
public record LendingDeskProfilePatchRequest(
        @Pattern(regexp = NOT_BLANK, message = "must not be blank") @Size(max = 255) String name,
        @Pattern(regexp = NOT_BLANK, message = "must not be blank") @Email @Size(max = 255) String email,
        @Pattern(regexp = NOT_BLANK, message = "must not be blank") @Size(max = 1000) String description,
        Set<@NotBlank @Size(max = 255) String> tags) {

    private static final String NOT_BLANK = "(?s).*\\S.*";
}
