package com.smartpark.smartpark_project.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.ParkingAreaStatus;
import com.smartpark.smartpark_project.entity.User;

public interface ParkingAreaRepository extends JpaRepository<ParkingArea, Long> {

    List<ParkingArea> findByCityIgnoreCase(String city);

    List<ParkingArea> findByOwner(User owner);

    List<ParkingArea> findByStatus(ParkingAreaStatus status);
    
    Page<ParkingArea> findByCityIgnoreCase(
            String city,
            Pageable pageable
    );
    Page<ParkingArea> findByCityIgnoreCaseAndPricePerHourBetween(
            String city,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );
}