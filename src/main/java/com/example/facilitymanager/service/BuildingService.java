package com.example.facilitymanager.service;

import com.example.facilitymanager.model.entity.Building;
import com.example.facilitymanager.repository.BuildingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;

    public List<Building> findAll() {
        return buildingRepository.findAll();
    }

    public Optional<Building> findById(Integer id) {
        return buildingRepository.findById(id);
    }

    public Building save(Building building) {
        return buildingRepository.save(building);
    }

    public void deleteById(Integer id) {
        buildingRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return buildingRepository.existsByCode(code);
    }
}