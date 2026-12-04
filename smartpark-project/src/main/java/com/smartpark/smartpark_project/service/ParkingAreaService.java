package com.smartpark.smartpark_project.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.smartpark_project.dto.ParkingAreaRequest;
import com.smartpark.smartpark_project.dto.ParkingAreaResponse;
import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.ParkingAreaStatus;
import com.smartpark.smartpark_project.entity.User;
import com.smartpark.smartpark_project.exception.ResourceNotFoundException;
import com.smartpark.smartpark_project.repository.ParkingAreaRepository;
import com.smartpark.smartpark_project.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingAreaService {

    private final ParkingAreaRepository parkingAreaRepository;
    private final UserRepository userRepository;

    @Transactional
    public ParkingAreaResponse createParkingArea(
            ParkingAreaRequest request,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Owner not found"));

        ParkingArea parkingArea = ParkingArea.builder()
                .name(request.name())
                .address(request.address())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .totalSlots(request.totalSlots())
                .pricePerHour(request.pricePerHour())
                .openingTime(request.openingTime())
                .closingTime(request.closingTime())
                .status(ParkingAreaStatus.ACTIVE)
                .owner(owner)
                .build();

        ParkingArea savedParkingArea =
                parkingAreaRepository.save(parkingArea);

        return mapToResponse(savedParkingArea);
    }

    @Transactional(readOnly = true)
    public List<ParkingAreaResponse> getAllParkingAreas() {

        return parkingAreaRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<ParkingAreaResponse> getMyParkingAreas(String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Owner not found"));

        return parkingAreaRepository.findByOwner(owner)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParkingAreaResponse getParkingAreaById(Long id) {

        ParkingArea parkingArea = parkingAreaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parking area not found with id: " + id));

        return mapToResponse(parkingArea);
    }

    @Transactional(readOnly = true)
    public List<ParkingAreaResponse> getParkingAreasByCity(
            String city) {

        return parkingAreaRepository
                .findByCityIgnoreCase(city)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public Page<ParkingAreaResponse> getParkingAreasByCity(
            String city,
            Pageable pageable) {

        return parkingAreaRepository
        			.findByCityIgnoreCase(city, pageable)
                .map(this::mapToResponse);
    }	
    @Transactional(readOnly = true)
    public Page<ParkingAreaResponse> searchParkingAreas(
            String city,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        if (minPrice == null || maxPrice == null
                || minPrice.signum() < 0
                || maxPrice.compareTo(minPrice) < 0) {
            throw new IllegalArgumentException(
                    "Invalid price range");
        }

        return parkingAreaRepository
                .findByCityIgnoreCaseAndPricePerHourBetween(
                        city, minPrice, maxPrice, pageable)
                .map(this::mapToResponse);
    }
    @Transactional
    public ParkingAreaResponse updateParkingArea(
            Long id,
            ParkingAreaRequest request,
            String ownerEmail) {

        ParkingArea parkingArea = getOwnedParkingArea(id, ownerEmail);

        parkingArea.setName(request.name());
        parkingArea.setAddress(request.address());
        parkingArea.setCity(request.city());
        parkingArea.setLatitude(request.latitude());
        parkingArea.setLongitude(request.longitude());
        parkingArea.setPricePerHour(request.pricePerHour());
        parkingArea.setOpeningTime(request.openingTime());
        parkingArea.setClosingTime(request.closingTime());

        // Do not silently change the slot capacity here.
        // Existing slots must be managed separately.

        return mapToResponse(parkingArea);
    }

    @Transactional
    public ParkingAreaResponse updateParkingAreaStatus(
            Long id,
            ParkingAreaStatus status,
            String ownerEmail) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Parking area status is required");
        }

        ParkingArea parkingArea = getOwnedParkingArea(id, ownerEmail);
        parkingArea.setStatus(status);

        return mapToResponse(parkingArea);
    }

    private ParkingArea getOwnedParkingArea(
            Long id,
            String ownerEmail) {

        ParkingArea parkingArea = parkingAreaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parking area not found with id: " + id));

        if (!parkingArea.getOwner().getEmail().equals(ownerEmail)) {
            // Avoid revealing another owner's parking area.
            throw new ResourceNotFoundException(
                    "Parking area not found with id: " + id);
        }

        return parkingArea;
    }



    private ParkingAreaResponse mapToResponse(
            ParkingArea parkingArea) {

        return new ParkingAreaResponse(
                parkingArea.getId(),
                parkingArea.getName(),
                parkingArea.getAddress(),
                parkingArea.getCity(),
                parkingArea.getLatitude(),
                parkingArea.getLongitude(),
                parkingArea.getTotalSlots(),
                parkingArea.getPricePerHour(),
                parkingArea.getOpeningTime(),
                parkingArea.getClosingTime(),
                parkingArea.getStatus().name(),
                parkingArea.getOwner().getId(),
                parkingArea.getCreatedAt()
        );
    }
}