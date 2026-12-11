package com.ticket.system.repository;

import com.ticket.system.model.Booking;
import com.ticket.system.enums.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser_IdOrderByBookedAtDesc(Long userId);

    List<Booking> findByUser_IdAndStatus(
            Long userId,
            BookingStatus status
    );

    Optional<Booking> findByIdAndUser_Id(
            Long bookingId,
            Long userId
    );

    List<Booking> findByEvent_Id(Long eventId);

    boolean existsByEvent_Id(Long eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId")
    Optional<Booking> findByIdForUpdate(@Param("bookingId") Long bookingId);
}
