package com.example.facilitymanager.repository;

import com.example.facilitymanager.model.entity.Booking;
import com.example.facilitymanager.model.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByUserId(Integer userId);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByRoomId(Integer roomId);

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.status IN ('PENDING', 'APPROVED') " +
            "AND (b.startTime < :endTime AND b.endTime > :startTime)")
    List<Booking> findConflicting(@Param("roomId") Integer roomId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);
}