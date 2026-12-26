package com.civicfix.complaint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank @Pattern(regexp = "PENDING|IN_PROGRESS|RESOLVED",
                message = "Status must be PENDING, IN_PROGRESS, or RESOLVED") String status
) {}
