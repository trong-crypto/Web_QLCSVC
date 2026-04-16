package com.example.facilitymanager.service;

import com.example.facilitymanager.model.DTO.FloorDTO;
import com.example.facilitymanager.model.entity.Floor;
import com.example.facilitymanager.repository.FloorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FloorService {

    @Autowired
    private FloorRepository floorRepository;

    public List<Floor> findAll() {
        return floorRepository.findAll();
    }

    public Optional<Floor> findById(Integer id) {
        return floorRepository.findById(id);
    }

    public List<Floor> findByBuildingId(Integer buildingId) {
        return floorRepository.findByBuildingId(buildingId);
    }

    public Floor save(Floor floor) {
        return floorRepository.save(floor);
    }

    public void deleteById(Integer id) {
        floorRepository.deleteById(id);
    }

    public boolean existsByBuildingIdAndFloorNumber(Integer buildingId, Integer floorNumber) {
        return floorRepository.existsByBuildingIdAndFloorNumber(buildingId, floorNumber);
    }

}