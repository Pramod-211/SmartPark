package com.smartpark.smartpark_project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.ParkingSlot;
import com.smartpark.smartpark_project.entity.SlotStatus;

import jakarta.persistence.LockModeType;

public interface ParkingSlotRepository
        extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findByParkingArea(ParkingArea parkingArea);

    List<ParkingSlot> findByParkingAreaAndStatus(
            ParkingArea parkingArea,
            SlotStatus status
    );

    boolean existsByParkingAreaAndSlotNumber(
            ParkingArea parkingArea,
            String slotNumber
    );
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ParkingSlot s WHERE s.id = :slotId")
    Optional<ParkingSlot> findByIdForUpdate(
            @Param("slotId") Long slotId
    );
}