
package com.smartpark.smartpark_project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smartpark.smartpark_project.dto.ParkingAreaRequest;
import com.smartpark.smartpark_project.dto.ParkingAreaResponse;
import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.User;
import com.smartpark.smartpark_project.repository.ParkingAreaRepository;
import com.smartpark.smartpark_project.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ParkingAreaServiceTest {

    @Mock
    private ParkingAreaRepository parkingAreaRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ParkingAreaService parkingAreaService;

    @Test
    void createParkingArea_whenOwnerExists_returnsCreatedArea() {

        // Arrange: prepare the test data
        User owner = User.builder()
                .id(1L)
                .build();

        ParkingAreaRequest request = new ParkingAreaRequest(
                "SmartPark Kengeri",
                "Kengeri Main Road",
                "Bengaluru",
                12.90,
                77.48,
                20,
                new BigDecimal("40.00"),
                LocalTime.of(6, 0),
                LocalTime.of(22, 0)
        );

        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(owner));

        when(parkingAreaRepository.save(any(ParkingArea.class)))
                .thenAnswer(invocation -> {
                    ParkingArea area = invocation.getArgument(0);
                    area.setId(101L);
                    return area;
                });

        // Act: execute the service method
        ParkingAreaResponse response =
                parkingAreaService.createParkingArea(
                        request, "owner@example.com");

        // Assert: verify the result
        assertNotNull(response);
        assertEquals(101L, response.id());
        assertEquals("SmartPark Kengeri", response.name());
        assertEquals("Bengaluru", response.city());
        assertEquals(new BigDecimal("40.00"), response.pricePerHour());
        assertEquals("ACTIVE", response.status());
        assertEquals(1L, response.ownerId());

        verify(userRepository).findByEmail("owner@example.com");
        verify(parkingAreaRepository).save(any(ParkingArea.class));
    }
}
