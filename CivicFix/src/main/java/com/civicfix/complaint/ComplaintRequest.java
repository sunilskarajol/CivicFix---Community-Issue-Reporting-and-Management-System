package com.civicfix.complaint;

import jakarta.validation.constraints.*;

public record ComplaintRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Pattern(regexp = "Road Damage|Garbage|Streetlight|Water Leakage|Drainage|Other",
                message = "Choose a valid category") String category,
        @NotBlank @Size(max = 1000) String description,
        @NotBlank @Size(max = 180) String location,
        @NotBlank @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Severity must be LOW, MEDIUM, or HIGH") String severity,
        @NotNull @Min(1) @Max(100000) Integer affectedPeople
) {}
