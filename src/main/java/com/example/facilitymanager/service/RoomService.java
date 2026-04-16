package com.example.facilitymanager.service;

import com.example.facilitymanager.model.entity.Room;
import com.example.facilitymanager.model.enums.RoomStatus;
import com.example.facilitymanager.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    public Optional<Room> findById(Integer id) {
        return roomRepository.findById(id);
    }

    public List<Room> findByFloorId(Integer floorId) {
        return roomRepository.findByFloorId(floorId);
    }

    public Room save(Room room) {
        if (room.getFloor() != null && room.getRoomCode() != null) {
            Optional<Room> existing = roomRepository.findByFloorIdAndRoomCode(room.getFloor().getId(), room.getRoomCode());
            if (existing.isPresent()) {
                // Nếu là thêm mới HOẶC là cập nhật nhưng ID khác nhau
                if (room.getId() == null || !existing.get().getId().equals(room.getId())) {
                    throw new RuntimeException("Mã phòng đã tồn tại trong tầng này.");
                }
            }
        }
        return roomRepository.save(room);
    }

    public void deleteById(Integer id) {
        roomRepository.deleteById(id);
    }

    public boolean existsByFloorIdAndRoomCode(Integer floorId, String roomCode) {
        return roomRepository.existsByFloorIdAndRoomCode(floorId, roomCode);
    }

    public long countByStatus(RoomStatus status){
        return roomRepository.countByStatus(status) ;
    }

    public void updateStatus(Integer roomId, RoomStatus status) {
        Room room = findById(roomId).orElse(null);
        if (room != null) {
            room.setStatus(status);
            roomRepository.save(room);
        }
    }
}