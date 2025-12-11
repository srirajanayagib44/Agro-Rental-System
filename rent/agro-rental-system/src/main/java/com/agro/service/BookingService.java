package com.agro.service;
import com.agro.model.Booking;
import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EquipmentService equipmentService;

    public Booking createBooking(User user, Equipment equipment, Booking booking) throws Exception {
        if (!equipment.getAvailable()) {
            throw new Exception("Equipment is not available");
        }
        // Prevent owners from booking their own equipment
        if (equipment.getOwner() != null && equipment.getOwner().getId().equals(user.getId())) {
            logger.warn("User {} attempted to book their own equipment {}", user.getId(), equipment.getId());
            throw new Exception("Owners cannot book their own equipment");
        }
        if (booking.getStartDate().isBefore(java.time.LocalDate.now())) {
            throw new Exception("Start date cannot be in the past");
        }
        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new Exception("End date must be after start date");
        }
        long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate());
        if (days <= 0) {
            throw new Exception("End date must be after start date");
        }
        BigDecimal totalAmount = equipment.getRentPrice().multiply(BigDecimal.valueOf(days));
        booking.setTotalAmount(totalAmount);
        booking.setUser(user);
        booking.setEquipment(equipment);
        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getBookingsByEquipment(Long equipmentId) {
        return bookingRepository.findByEquipmentId(equipmentId);
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public Booking updateBookingStatus(Long id, Booking.Status status) throws Exception {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus(status);
            return bookingRepository.save(booking);
        }
        throw new Exception("Booking not found");
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsByOwner(Long ownerId) {
        return bookingRepository.findByEquipmentOwnerId(ownerId);
    }
}
