package com.example.facilitymanager.repository;

import com.example.facilitymanager.model.entity.DeviceReport;
import com.example.facilitymanager.model.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceReportRepository extends JpaRepository<DeviceReport, Integer> {
    List<DeviceReport> findByUserId(Integer userId);
    List<DeviceReport> findByStatus(ReportStatus status);
    List<DeviceReport> findByDeviceId(Integer deviceId);
}