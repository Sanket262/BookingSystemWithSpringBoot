
package com.example.repository;

import com.example.entity.*;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    

	  // USER: list reservations of a specific user
    Page<Reservation> findByUser(AppUser user, Pageable pageable);

    // ADMIN: filter by status and price range
    Page<Reservation> findByStatusAndPriceBetween(ReservationStatus status,
                                                  java.math.BigDecimal min,
                                                  java.math.BigDecimal max,
                                                  Pageable pageable);

    // Overlapping reservation check
    List<Reservation> findByResourceIdAndStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            Long resourceId,
            ReservationStatus status,
            Instant endTime,
            Instant startTime
    );
}