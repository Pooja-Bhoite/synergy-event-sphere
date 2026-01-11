package com.amdocs.ses.controller;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.model.User;
import com.amdocs.ses.service.BookingService;
import com.amdocs.ses.service.EventService;
import com.amdocs.ses.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AttendeeControllerTest {

    @InjectMocks
    private AttendeeController attendeeController;

    @Mock
    private UserService userService;

    @Mock
    private EventService eventService;

    @Mock
    private BookingService bookingService;

    @Mock
    private Model model;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Test for showing attendee dashboard with valid ID
    @Test
    public void testShowAttendeeDashboard_validId() {
        Long validUserId = 1L; // Assume this is a valid user ID
        User user = new User();
        user.setUserId(validUserId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");
        when(userService.findUserById(validUserId)).thenReturn(user);

        String viewName = attendeeController.showAttendeeDashboard(validUserId, model);

        assertEquals("attendee-dashboard", viewName);
        verify(model).addAttribute("attendeeName", "John Doe");
        verify(model).addAttribute("attendeeId", validUserId);
    }

    // Test for showing attendee dashboard with invalid ID
    @Test
    public void testShowAttendeeDashboard_invalidId() {
        Long invalidUserId = 999L; // Non-existent user ID
        when(userService.findUserById(invalidUserId)).thenThrow(new RuntimeException("User not found"));

        String viewName = attendeeController.showAttendeeDashboard(invalidUserId, model);

        assertEquals("error", viewName);
        verify(model).addAttribute("message", "Attendee not found!");
    }

    // Test for listing events with valid attendee
    @Test
    public void testListEvents_validAttendee() {
        Long userId = 1L;
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");
        when(userService.findUserById(userId)).thenReturn(user);

        List<Event> events = new ArrayList<>();
        Event event = new Event();
        event.setEventId(1);
        event.setEventName("Tech Conference");
        event.setEventLocation("New York");
        event.setEventDate(null);
        events.add(event);
        when(eventService.getEvents()).thenReturn(events);

        String viewName = attendeeController.listEvents(userId, model);

        assertEquals("eventList", viewName);
        verify(model).addAttribute("id", userId);
        verify(model).addAttribute("events", events);
    }

    // Test for booking an event successfully
    @Test
    public void testBookEvent_success() {
        Long userId = 1L;
        int eventId = 1;
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");

        Event event = new Event();
        event.setEventId(eventId);
        event.setEventName("Tech Conference");
        event.setEventLocation("New York");
        event.setEventDate(null);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setStatus(Booking.Status.BOOKED);

        when(userService.findUserById(userId)).thenReturn(user);
        when(eventService.getEventById(eventId)).thenReturn(event);
        when(bookingService.bookEvent(user, event)).thenReturn(booking);

        String viewName = attendeeController.bookEvent(userId, eventId, model);

        assertEquals("bookingConfirmation", viewName);
        verify(model).addAttribute("booking", booking);
        verify(model).addAttribute("event", event);
        verify(model).addAttribute("attendeeName", "John Doe");
    }

    // Test for booking an event with invalid user or event
    @Test
    public void testBookEvent_invalidUserOrEvent() {
        Long userId = 1L;
        int invalidEventId = 999; // Invalid event ID
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");

        when(userService.findUserById(userId)).thenReturn(user);
        when(eventService.getEventById(invalidEventId)).thenThrow(new RuntimeException("Event not found"));

        String viewName = attendeeController.bookEvent(userId, invalidEventId, model);

        assertEquals("error", viewName);
        verify(model).addAttribute("message", "Booking failed!");
    }

    // Test for showing booked events
    @Test
    public void testShowBookedEvents() {
        Long userId = 1L;
        List<Event> bookedEvents = new ArrayList<>();
        Event event = new Event();
        event.setEventId(1);
        event.setEventName("Tech Conference");
        event.setEventLocation("New York");
        event.setEventDate(null);
        bookedEvents.add(event);
        when(bookingService.getBookingsByUserId(userId)).thenReturn(bookedEvents);

        String viewName = attendeeController.showBookedEvents(userId, model);

        assertEquals("myBooking", viewName);
        verify(model).addAttribute("events", bookedEvents);
        verify(model).addAttribute("attendeeId", userId);
    }

    // Test for cancelling a booking successfully
    @Test
    public void testCancelBooking_success() {
        Long userId = 1L;
        int eventId = 1;
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");

        Event event = new Event();
        event.setEventId(eventId);
        event.setEventName("Tech Conference");
        event.setEventLocation("New York");
        event.setEventDate(null);

        when(userService.findUserById(userId)).thenReturn(user);
        when(eventService.getEventById(eventId)).thenReturn(event);
        doNothing().when(bookingService).cancelBooking(user, event);

        String viewName = attendeeController.cancelBooking(userId, eventId, model);

        assertEquals("bookingCancellation", viewName);
        verify(model).addAttribute("event", event);
        verify(model).addAttribute("attendeeName", "John Doe");
    }

    // Test for cancelling a booking with invalid user or event
    @Test
    public void testCancelBooking_invalidUserOrEvent() {
        Long userId = 1L;
        int eventId = 999; // Invalid event ID
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");

        when(userService.findUserById(userId)).thenReturn(user);
        when(eventService.getEventById(eventId)).thenThrow(new RuntimeException("Event not found"));

        String viewName = attendeeController.cancelBooking(userId, eventId, model);

        assertEquals("error", viewName);
        verify(model).addAttribute("message", "An error occurred while cancelling the booking.");
    }

    // Test for handling booking cancellation failure (no booking found)
    @Test
    public void testCancelBooking_failure() {
        Long userId = 1L;
        int eventId = 1;
        User user = new User();
        user.setUserId(userId);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setRole("attendee");

        Event event = new Event();
        event.setEventId(eventId);
        event.setEventName("Tech Conference");
        event.setEventLocation("New York");
        event.setEventDate(null);

        when(userService.findUserById(userId)).thenReturn(user);
        when(eventService.getEventById(eventId)).thenReturn(event);
        doThrow(new NoSuchElementException("No booking found")).when(bookingService).cancelBooking(user, event);

        String viewName = attendeeController.cancelBooking(userId, eventId, model);

        assertEquals("error", viewName);
        verify(model).addAttribute("message", "No booking found");
    }
}
