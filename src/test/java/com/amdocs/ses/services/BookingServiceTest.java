package com.amdocs.ses.services;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.User;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.repository.BookingRepository;
import com.amdocs.ses.repository.EventRepository;
import com.amdocs.ses.service.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class BookingServiceTest {

    @InjectMocks
    private BookingService bookingService; // The service you're testing

    @Mock
    private BookingRepository bookingRepository; // Mocked repository
    
    @Mock
    private EventRepository eventRepository; // Mock the event repository

    private User user;
    private Event event;
    private Booking booking;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks

        // Mock user and event
        user = new User();
        user.setUserId(1L); // set any needed properties
        
        event = new Event();
        event.setEventId(1); // set any needed properties
        
        booking = new Booking();
        booking.setBookingId(1); // set any needed properties
        booking.setUser(user);
        booking.setEvent(event);
    }

    @Test
    public void testCancelBooking_Success() {

        when(bookingRepository.findBookingByUserAndEvent(user.getUserId(), event.getEventId()))
            .thenReturn(Optional.of(booking)); // Return a booking

        when(bookingRepository.deleteBookingByUserAndEvent(user.getUserId(), event.getEventId()))
            .thenReturn(1); // Simulating successful deletion

        // Call the method
        bookingService.cancelBooking(user, event);

        // Verify that the delete method was called once
        verify(bookingRepository, times(1)).deleteBookingByUserAndEvent(user.getUserId(), event.getEventId());
    }

    @Test
    public void testCancelBooking_NoBookingFound() {
        // Setup the mock behavior to return an empty Optional (no booking found)
        when(bookingRepository.findBookingByUserAndEvent(user.getUserId(), event.getEventId()))
            .thenReturn(Optional.empty());

        // Call the method and expect an exception
        assertThrows(NoSuchElementException.class, () -> bookingService.cancelBooking(user, event));
    }
}
