package com.amdocs.ses.service;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.repository.EventRepository;
import com.amdocs.ses.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;
    
    @Autowired 
    private BookingRepository bookingRepository;
    
    // Save or update an event
    public void saveEvent(Event event) {
        eventRepository.save(event);
    }

    public List<Event> getEventsByUserId(Long userId) {
        List<Event> events = eventRepository.findByUserId(userId);
        if (events == null || events.isEmpty()) {
            System.out.println("No events found for userId: " + userId);
        }
        return events;
    }


    // Get an event by ID
    public Event getEventById(int eventId) {
        return eventRepository.findById(eventId).orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // Delete event by ID
    public void deleteEvent(int eventId) {
        eventRepository.deleteById(eventId);
    }
    
 // Search for events based on dynamic parameters (name, date, location)
    public List<Event> searchEvents(Long userId, String eventName, LocalDateTime eventDate, String eventLocation) {
        // If no search parameters are provided, return all events for the user
        if (eventName == null && eventDate == null && eventLocation == null) {
            return eventRepository.findByUserId(userId);
        }

        // If the event name is not null, filter by event name
        if (eventName != null && !eventName.isEmpty()) {
            return eventRepository.findByUserIdAndEventNameContainingIgnoreCase(userId, eventName);
        }

        // If the event date is not null, filter by event date
        if (eventDate != null) {
            return eventRepository.findByUserIdAndEventDate(userId, eventDate);
        }

        // If the event location is not null, filter by event location
        if (eventLocation != null && !eventLocation.isEmpty()) {
            return eventRepository.findByUserIdAndEventLocationContainingIgnoreCase(userId, eventLocation);
        }

        // Default case: return all events
        return eventRepository.findByUserId(userId);
    }
    
    
    //get all the events 
    public List<Event> getEvents() {
        List<Event> events = eventRepository.findAll();
        if (events == null || events.isEmpty()) {
            System.out.println("No events found!");
        }
        return events;
    }
    
    // Method to fetch attendees for a given event
    public List<Map<String, Object>> getAttendeesForEvent(int eventId) {
        return bookingRepository.findAttendeesForEvent(eventId);
    }
}
