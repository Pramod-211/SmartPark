
package com.smartpark.smartpark_project.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smartpark.smartpark_project.repository.BookingRepository;
import com.smartpark.smartpark_project.repository.ParkingSlotRepository;
import com.smartpark.smartpark_project.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ParkingSlotRepository parkingSlotRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void testClassLoads() {
        assertNotNull(bookingService);
    }
}
	