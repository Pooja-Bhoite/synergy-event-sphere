package com.amdocs.ses.service;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.model.User;
import com.amdocs.ses.repository.BookingRepository;
import com.amdocs.ses.repository.EventRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EventRepository eventRepository;

    public Booking bookEvent(User user, Event event) {
        // Create a new booking record
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setStatus(Booking.Status.BOOKED);
        
        // Save the booking
        booking = bookingRepository.save(booking);

        // Increment the no_of_attendees for the event
        event.setNoOfAttendees(event.getNoOfAttendees() + 1);
        eventRepository.save(event);

        return booking;
    }
    
    public void cancelBooking(User user, Event event) {
        int rowsDeleted = bookingRepository.deleteBookingByUserAndEvent(user.getUserId(), event.getEventId());
        event.setNoOfAttendees(event.getNoOfAttendees() - 1);
        eventRepository.save(event);
        
        if (rowsDeleted == 0) {
            throw new NoSuchElementException("No booking found for the user and event with userId: " 
                    + user.getUserId() + " and eventId: " + event.getEventId());
        }
    }

    public List<Event> getBookingsByUserId(Long userId) {
        return bookingRepository.findEventsByUserId(userId);
    }
    
    public List<Booking> getBookingsByEventId(int eventId) {
        return bookingRepository.findByEvent_EventId(eventId);
    }
    
    
}
