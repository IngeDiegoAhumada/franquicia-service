package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateBranchNameRequest(
        @NotBlank @Size(max = 120) String name
) {
}