package com.example.facilitymanager.repository;

import com.example.facilitymanager.model.entity.Room;
import com.example.facilitymanager.model.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {
    List<Room> findByFloorId(Integer floorId);
    boolean existsByFloorIdAndRoomCode(Integer floorId, String roomCode);
    java.util.Optional<Room> findByFloorIdAndRoomCode(Integer floorId, String roomCode);
    List<Room> findByStatus(RoomStatus status);

    long countByStatus(RoomStatus status) ;
}