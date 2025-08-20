package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.marketSpace.id = :marketSpaceId AND (b.status = 'PENDING' OR b.status = 'APPROVED')")
    List<Booking> findPendingOrApprovedByMarketSpaceId(@Param("marketSpaceId") Long marketSpaceId);

    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b WHERE b.marketSpace.id = :marketSpaceId")
    int sumBookedQuantityByMarketSpace(Long marketSpaceId);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b WHERE b.marketSpace.id = :marketSpaceId AND b.space_number = :spaceNumber AND b.status <> :status")
    boolean existsByMarketSpaceIdAndSpace_numberAndStatusNot(@Param("marketSpaceId") Long marketSpaceId, @Param("spaceNumber") Integer spaceNumber, @Param("status") String status);
}