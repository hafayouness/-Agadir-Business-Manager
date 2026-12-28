package com.businessmanager.dto.stock;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record StockAdjustmentRequest(

        @NotNull UUID productId,

        @NotNull @Min(0) Integer expectedStock,

        @NotNull @Min(0) Integer countedStock,

        @NotBlank @Size(max = 255) String reason

) {}