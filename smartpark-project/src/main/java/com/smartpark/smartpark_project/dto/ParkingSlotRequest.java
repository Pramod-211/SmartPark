package com.smartpark.smartpark_project.dto;

import com.smartpark.smartpark_project.entity.VehicleType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParkingSlotRequest(

        @NotBlank(message = "Slot number is required")
        String slotNumber,

        @NotNull(message = "Vehicle type is required")
        VehicleType vehicleType,

        Integer floor
) {}