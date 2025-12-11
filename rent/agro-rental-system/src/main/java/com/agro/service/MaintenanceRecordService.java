package com.agro.service;

import com.agro.model.MaintenanceRecord;
import com.agro.repository.MaintenanceRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MaintenanceRecordService {

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    public MaintenanceRecord addMaintenanceRecord(MaintenanceRecord record) {
        return maintenanceRecordRepository.save(record);
    }

    public List<MaintenanceRecord> getMaintenanceRecordsByEquipment(Long equipmentId) {
        return maintenanceRecordRepository.findByEquipmentId(equipmentId);
    }

    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return maintenanceRecordRepository.findAll();
    }
}
