package com.example.facilitymanager.service;

import com.example.facilitymanager.model.entity.Booking;
import com.example.facilitymanager.model.entity.Room;
import com.example.facilitymanager.model.entity.User;
import com.example.facilitymanager.model.enums.BookingStatus;
import com.example.facilitymanager.model.enums.RoomStatus;
import com.example.facilitymanager.repository.BookingRepository;
import com.example.facilitymanager.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public List<Booking> findByUser(Integer userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> findByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }

    public Booking findById(Integer id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public Booking save(Booking booking) {
        return bookingRepository.save(booking);
    }

    public boolean isConflict(Integer roomId, LocalDateTime startTime, LocalDateTime endTime) {
        return !bookingRepository.findConflicting(roomId, startTime, endTime).isEmpty();
    }

    @Transactional
    public String createBooking(User user, Integer roomId, String purpose,
                                LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            return "End time must be after start time";
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            return "Cannot book past time";
        }

        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            return "Room not found";
        }
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            return "Room is not available for booking";
        }
        if (isConflict(roomId, startTime, endTime)) {
            return "Room already booked for this time slot (pending or approved)";
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setPurpose(purpose);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        bookingRepository.save(booking);

        room.setStatus(RoomStatus.PENDING);
        roomRepository.save(room);

        return null; // success
    }

    @Transactional
    public void updateStatus(Integer bookingId, BookingStatus newStatus, String rejectionReason) {
        Booking booking = findById(bookingId);
        if (booking == null) return;

        booking.setStatus(newStatus);
        if (rejectionReason != null && newStatus == BookingStatus.REJECTED) {
            booking.setPurpose(rejectionReason); // Or set a dedicated field
        }
        bookingRepository.save(booking);

        Room room = booking.getRoom();
        if (newStatus == BookingStatus.APPROVED) {
            room.setStatus(RoomStatus.IN_USE);
        } else if (newStatus == BookingStatus.REJECTED || newStatus == BookingStatus.CANCELLED) {
            room.setStatus(RoomStatus.AVAILABLE);
        }
        roomRepository.save(room);
    }

    @Transactional
    public void cancelBooking(Integer bookingId, Integer userId) {
        Booking booking = findById(bookingId);
        if (booking != null && booking.getUser().getId().equals(userId) && booking.getStatus() == BookingStatus.PENDING) {
            updateStatus(bookingId, BookingStatus.CANCELLED, null);
        }
    }
}