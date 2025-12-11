package com.agro.service;

import com.agro.model.Booking;
import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void ownerCannotBookTheirOwnEquipment() {
        User owner = new User();
        owner.setId(1L);
        owner.setEmail("owner@example.com");

        Equipment equipment = new Equipment();
        equipment.setId(10L);
        equipment.setOwner(owner);
        equipment.setAvailable(true);
        equipment.setRentPrice(new BigDecimal("100.00"));

        Booking booking = new Booking();
        booking.setStartDate(LocalDate.now().plusDays(1));
        booking.setEndDate(LocalDate.now().plusDays(3));

        assertThrows(Exception.class, () -> bookingService.createBooking(owner, equipment, booking));

        // Ensure repository.save was never called
        verifyNoInteractions(bookingRepository);
    }
}
