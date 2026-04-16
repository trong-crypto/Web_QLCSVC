package com.example.facilitymanager.service;

import com.example.facilitymanager.model.entity.Device;
import com.example.facilitymanager.model.entity.DeviceReport;
import com.example.facilitymanager.model.entity.Room;
import com.example.facilitymanager.model.entity.User;
import com.example.facilitymanager.model.enums.DeviceStatus;
import com.example.facilitymanager.model.enums.ReportStatus;
import com.example.facilitymanager.model.enums.RoomStatus;
import com.example.facilitymanager.repository.DeviceReportRepository;
import com.example.facilitymanager.repository.DeviceRepository;
import com.example.facilitymanager.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeviceReportService {

    @Autowired
    private DeviceReportRepository deviceReportRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private RoomRepository roomRepository;

    public List<DeviceReport> findAll() {
        return deviceReportRepository.findAll();
    }


    public List<DeviceReport> findByUser(Integer userId) {
        return deviceReportRepository.findByUserId(userId);
    }

    public List<DeviceReport> findAllPending() {
        return deviceReportRepository.findByStatus(ReportStatus.PENDING);
    }

    public DeviceReport findById(Integer id) {
        return deviceReportRepository.findById(id).orElse(null);
    }

    public DeviceReport save(DeviceReport report) {
        return deviceReportRepository.save(report);
    }

    @Transactional
    public void createReport(User user, Integer deviceId, String description) {
        Device device = deviceRepository.findById(deviceId).orElse(null);
        if (device == null) return;

        DeviceReport report = new DeviceReport();
        report.setUser(user);
        report.setDevice(device);
        report.setDescription(description);
        report.setStatus(ReportStatus.PENDING);
        deviceReportRepository.save(report);

        // Update device status to PENDING_REPAIR
        device.setStatus(DeviceStatus.PENDING_REPAIR);
        deviceRepository.save(device);
    }

    @Transactional
    public void resolveReport(Integer reportId, String adminNote, DeviceStatus newDeviceStatus, RoomStatus newRoomStatus) {
        DeviceReport report = deviceReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy báo cáo ID: " + reportId));

        // Cập nhật thiết bị
        Device device = report.getDevice();
        device.setStatus(newDeviceStatus);
        deviceRepository.save(device);

        // Cập nhật phòng
        Room room = device.getRoom();
        if (newRoomStatus != null) {
            room.setStatus(newRoomStatus);
            roomRepository.save(room);
        }

        // Cập nhật báo cáo
        report.setAdminNote(adminNote);
        report.setStatus(ReportStatus.RESOLVED);
        deviceReportRepository.save(report);

        // Log để kiểm tra
        System.out.println("Đã cập nhật: device status = " + device.getStatus() + ", room status = " + room.getStatus() + ", report status = RESOLVED");
    }
}