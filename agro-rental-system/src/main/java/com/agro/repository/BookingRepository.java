package com.agro.repository;

import com.agro.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByEquipmentId(Long equipmentId);

    @Query("SELECT b FROM Booking b WHERE b.equipment.owner.id = :ownerId")
    List<Booking> findByEquipmentOwnerId(Long ownerId);
}
