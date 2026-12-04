package com.smartpark.smartpark_project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ParkingAreaResponse(

        Long id,
        String name,
        String address,
        String city,
        Double latitude,
        Double longitude,
        Integer totalSlots,
        BigDecimal pricePerHour,
        LocalTime openingTime,
        LocalTime closingTime,
        String status,
        Long ownerId,
        LocalDateTime createdAt

) {
}