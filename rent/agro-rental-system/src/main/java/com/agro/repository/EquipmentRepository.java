package com.agro.repository;

import com.agro.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByAvailableTrue();
    List<Equipment> findByOwnerId(Long ownerId);
}
