package com.example.facilitymanager.repository;

import com.example.facilitymanager.model.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Integer> {
    Optional<Building> findByCode(String code);
    boolean existsByCode(String code);
}