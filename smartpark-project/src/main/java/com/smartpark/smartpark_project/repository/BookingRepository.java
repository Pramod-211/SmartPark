package com.smartpark.smartpark_project.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartpark.smartpark_project.entity.Booking;
import com.smartpark.smartpark_project.entity.BookingStatus;
import com.smartpark.smartpark_project.entity.ParkingSlot;
import com.smartpark.smartpark_project.entity.User;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserOrderByCreatedAtDesc(User user);

    List<Booking> findBySlotOrderByStartTimeAsc(ParkingSlot slot);

    boolean existsByBookingReference(String bookingReference);

    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.slot = :slot
          AND b.status IN :statuses
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    boolean existsOverlappingBooking(
            @Param("slot") ParkingSlot slot,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<BookingStatus> statuses
    );
    
   Optional<Booking> findByIdAndUser(Long id,User user);
   
   @Query("""
		    SELECT b
		    FROM Booking b
		    JOIN b.slot s
		    JOIN s.parkingArea p
		    WHERE p.owner = :owner
		    ORDER BY b.createdAt DESC
		""")
		List<Booking> findByParkingAreaOwnerOrderByCreatedAtDesc(
		        @Param("owner") User owner
		);
   
   List<Booking> findByStatusAndPaymentExpiresAtBefore(
	        BookingStatus status,
	        LocalDateTime time
	);
   
   @Modifying
   @Query("""
       UPDATE Booking b
       SET b.status = :expiredStatus
       WHERE b.slot.id = :slotId
         AND b.status = :pendingStatus
         AND b.paymentExpiresAt <= :now
   """)
   int expireOverdueBookingsForSlot(
           @Param("slotId") Long slotId,
           @Param("pendingStatus") BookingStatus pendingStatus,
           @Param("expiredStatus") BookingStatus expiredStatus,
           @Param("now") LocalDateTime now
   );
   
   @Query("""
		    SELECT COUNT(b) > 0
		    FROM Booking b
		    JOIN b.slot s
		    WHERE s.parkingArea.id = :parkingAreaId
		      AND b.status IN :statuses
		      AND b.endTime > :now
		""")
		boolean existsActiveBookingsForParkingArea(
		        @Param("parkingAreaId") Long parkingAreaId,
		        @Param("statuses") List<BookingStatus> statuses,
		        @Param("now") LocalDateTime now
		);
   
}