package com.smartpark.smartpark_project.dto;

public record ParkingSlotResponse(
        Long id,
        String slotNumber,
        String vehicleType,
        Integer floor,
        String status,
        Long parkingAreaId
) {}