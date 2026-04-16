package com.example.facilitymanager.service;

import com.example.facilitymanager.model.entity.Device;
import com.example.facilitymanager.model.enums.DeviceStatus;
import com.example.facilitymanager.repository.DeviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    public List<Device> findAll() {
        return deviceRepository.findAll();
    }

    public Device findById(Integer id) {
        return deviceRepository.findById(id).orElse(null);
    }

    public List<Device> findByRoomId(Integer roomId) {
        return deviceRepository.findByRoomId(roomId);
    }

    public Device save(Device device) {
        return deviceRepository.save(device);
    }

    public void deleteById(Integer id) {
        deviceRepository.deleteById(id);
    }

    public void updateStatus(Integer deviceId, DeviceStatus status) {
        Device device = findById(deviceId);
        if (device != null) {
            device.setStatus(status);
            deviceRepository.save(device);
        }
    }

    public long countAll(){
        return deviceRepository.count() ;
    }
}