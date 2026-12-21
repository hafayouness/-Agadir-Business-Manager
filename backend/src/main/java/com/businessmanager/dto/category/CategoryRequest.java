package com.businessmanager.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    String name,

    @Size(max = 255)
    String description

) {}