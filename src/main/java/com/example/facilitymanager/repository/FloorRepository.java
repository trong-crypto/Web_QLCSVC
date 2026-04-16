package com.example.facilitymanager.repository;

import com.example.facilitymanager.model.DTO.FloorDTO;
import com.example.facilitymanager.model.entity.Building;
import com.example.facilitymanager.model.entity.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FloorRepository extends JpaRepository<Floor, Integer> {
    List<Floor> findByBuildingId(Integer buildingId);
    boolean existsByBuildingIdAndFloorNumber(Integer buildingId, Integer floorNumber);

}