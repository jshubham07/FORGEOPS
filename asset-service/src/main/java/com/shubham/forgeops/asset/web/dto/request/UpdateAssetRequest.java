package com.shubham.forgeops.asset.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateAssetRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 160) String manufacturer,
        @Size(max = 120) String modelNumber,
        @Size(max = 200) String serialNumber,
        @NotBlank @Size(max = 120) String department,
        @NotBlank @Size(max = 180) String factoryLocation,
        @PastOrPresent LocalDate purchaseDate,
        @PastOrPresent LocalDate installationDate,
        LocalDate warrantyExpiryDate,
        @Size(max = 4000) String description
)
{
}
