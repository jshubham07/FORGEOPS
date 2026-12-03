package com.shubham.forgeops.asset.application.dto;

import java.time.LocalDate;

public record UpdateAssetCommand(String name, String manufacturer, String modelNumber, String serialNumber,
                                 String department, String factoryLocation, LocalDate purchaseDate,
                                 LocalDate installationDate, LocalDate warrantyExpiryDate, String description)
{
}
