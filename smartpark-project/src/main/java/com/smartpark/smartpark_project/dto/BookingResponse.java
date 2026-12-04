
package com.smartpark.smartpark_project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        String bookingReference,
        Long userId,
        Long slotId,
        String slotNumber,
        Long parkingAreaId,
        String parkingAreaName,
        String parkingAreaAddress,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
}
