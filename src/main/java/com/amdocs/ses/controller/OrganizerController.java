package com.amdocs.ses.controller;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.model.User;
import com.amdocs.ses.service.BookingService;
import com.amdocs.ses.service.EventService;
import com.amdocs.ses.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class OrganizerController {

    @Autowired
    private EventService eventService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private BookingService bookingService;  // Inject the BookingService

    // Show the organizer dashboard
    @GetMapping("/organizer-dashboard/{id}")
    public String showOrganizerDashboard(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        model.addAttribute("organizerName", user.getName());
        return "organizer-dashboard";
    }

    @GetMapping("/organizer-dashboard/{id}/create-event")
    public String showCreateEventForm(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        model.addAttribute("id", id);
        model.addAttribute("event", new Event());
        return "create-event";
    }

    @PostMapping("/organizer-dashboard/{id}/save-event")
    public String saveEvent(@PathVariable Long id, @ModelAttribute("event") Event event, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        event.setUserId(id);
        eventService.saveEvent(event);
        model.addAttribute("message", "Event created successfully!");

        return "redirect:/organizer-dashboard/" + id;
    }

    @GetMapping("/organizer-dashboard/{id}/events")
    public String listEvents(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        model.addAttribute("events", eventService.getEventsByUserId(id));
        return "events";
    }

    // New Mapping: /manage-events
    @GetMapping("/organizer-dashboard/{id}/manage-events")
    public String manageEvents(@PathVariable Long id, Model model) {
        // Ensure the user is an organizer
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        // Fetch events for the user
        List<Event> events = eventService.getEventsByUserId(id);
        if (events == null || events.isEmpty()) {
            // Handle empty list case
            model.addAttribute("message", "No events available.");
        } else {
            model.addAttribute("events", events);
        }

        return "manage-events";  // View that lists events with edit/delete options
    }


    // Edit Event - Show event details for editing
    @GetMapping("/organizer-dashboard/{id}/edit-event/{eventId}")
    public String editEventForm(@PathVariable Long id, @PathVariable int eventId, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        Event event = eventService.getEventById(eventId);
        model.addAttribute("event", event);
        model.addAttribute("id", id);
        return "edit-event";  // View for editing the event
    }

    @PostMapping("/organizer-dashboard/{id}/update-event/{eventId}")
    public String updateEvent(@PathVariable Long id, @PathVariable int eventId, @ModelAttribute("event") Event event, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        // Fetch the event by eventId to update it
        Event existingEvent = eventService.getEventById(eventId);
        if (existingEvent == null) {
            return "error";  // Event not found, handle this scenario
        }

        // Make sure the event belongs to the correct organizer
        if (!existingEvent.getUserId().equals(id)) {
            return "error";  // The event doesn't belong to this user
        }

        // Update the event (You can directly update the fields because the @ModelAttribute is binding the form fields)
        existingEvent.setEventName(event.getEventName());
        existingEvent.setEventDate(event.getEventDate());
        existingEvent.setEventLocation(event.getEventLocation());
        existingEvent.setEventCapacity(event.getEventCapacity());

        // Save the updated event
        eventService.saveEvent(existingEvent);

        // Redirect to the events page after update
        return "redirect:/organizer-dashboard/" + id + "/manage-events";
    }


    // Delete Event
    @GetMapping("/organizer-dashboard/{id}/delete-event/{eventId}")
    public String deleteEvent(@PathVariable Long id, @PathVariable int eventId) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        eventService.deleteEvent(eventId);  // Call service to delete the event
        return "redirect:/organizer-dashboard/" + id + "/manage-events";  // Redirect to manage-events page after deletion
    }
    
    @GetMapping("/organizer-dashboard/{id}/search-event")
    public String showSearchEventForm(@PathVariable Long id, Model model) {
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        // Add an empty event object to the model to bind form data
        model.addAttribute("id", id);
        model.addAttribute("event", new Event());
        return "search-event";  // Return to the search event page
    }

    @PostMapping("/organizer-dashboard/{id}/search-event")
    public String searchEvent(@PathVariable Long id,
                              @ModelAttribute("event") Event event,
                              Model model) {

        // Ensure the user is an organizer
        User user = userService.findUserById(id);
        if (!"organizer".equals(user.getRole())) {
            return "error";
        }

        // Handle the search criteria
        String eventName = event.getEventName();
        LocalDateTime eventDate = event.getEventDate();
        String eventLocation = event.getEventLocation();

        // Find events based on the search parameters
        List<Event> events = eventService.searchEvents(id, eventName, eventDate, eventLocation);

        // Add results to the model
        model.addAttribute("events", events);
        model.addAttribute("id", id);
        return "search-event"; // View to display the results
    }
    
    @GetMapping("/organizer-dashboard/{id}/view-attendees/{eventId}")
    public String viewAttendees(@PathVariable Long id, @PathVariable int eventId, Model model) {
        try {
            // Ensure the user is an organizer
            User user = userService.findUserById(id);
            if (user == null || !"organizer".equals(user.getRole())) {
                model.addAttribute("error", "You do not have permission to view this page.");
                return "error";  // Return error page if the user is not an organizer or does not exist
            }

            // Fetch the event to check if it exists
            Event event = eventService.getEventById(eventId);
            if (event == null) {
                model.addAttribute("error", "Event not found.");
                return "error";  // Return error if the event does not exist
            }

            // Fetch the attendees using the service
            List<Map<String, Object>> attendees = eventService.getAttendeesForEvent(eventId);

            if (attendees.isEmpty()) {
                model.addAttribute("message", "No attendees found for this event.");
            } else {
                model.addAttribute("attendees", attendees);
            }

            model.addAttribute("id", id);  // Pass the organizer's ID for navigation
            model.addAttribute("event", event);  // Pass the event details
            return "view-attendees";  // Return the view-attendees page
        } catch (Exception e) {
            // Log the error for debugging
            e.printStackTrace();
            model.addAttribute("error", "An unexpected error occurred: " + e.getMessage());
            return "error";  // Return error page with exception message
        }
    }

}
