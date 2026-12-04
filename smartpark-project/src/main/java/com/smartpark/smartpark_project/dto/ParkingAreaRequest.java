package com.smartpark.smartpark_project.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ParkingAreaRequest(

        @NotBlank(message = "Parking area name is required")
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        String city,

        Double latitude,

        Double longitude,

        @NotNull(message = "Total slots are required")
        @Positive(message = "Total slots must be greater than zero")
        Integer totalSlots,

        @NotNull(message = "Price per hour is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Price per hour must be greater than zero")
        BigDecimal pricePerHour,

        @NotNull(message = "Opening time is required")
        LocalTime openingTime,

        @NotNull(message = "Closing time is required")
        LocalTime closingTime
) {
}