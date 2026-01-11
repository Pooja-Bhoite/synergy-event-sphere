package com.amdocs.ses.controller;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.model.User;
import com.amdocs.ses.service.BookingService;
import com.amdocs.ses.service.EventService;
import com.amdocs.ses.service.UserService;

@Controller
public class AttendeeController {

	@Autowired
	private EventService eventService;

	@Autowired
	private UserService userService;

	@Autowired
	private BookingService bookingService;

	// Show attendee dashboard page after login
	@GetMapping("/attendee-dashboard/{id}")
	public String showAttendeeDashboard(@PathVariable Long id, Model model) {
		try {
			User user = userService.findUserById(id);
			model.addAttribute("attendeeName", user.getName());
			model.addAttribute("attendeeId", id);
			return "attendee-dashboard"; // Returns attendee-dashboard.html (for now, using rolePage.html)
		} catch (Exception e) {
			model.addAttribute("message", "Attendee not found!");
			return "error"; // Returns a custom error page
		}
	}

	@GetMapping("/attendee-dashboard/{id}/EventList")
	public String listEvents(@PathVariable Long id, Model model) {
		User user = userService.findUserById(id);
		if (user == null || !"attendee".equals(user.getRole())) {
			return "error";
		}

		model.addAttribute("id", id); // Ensure 'id' is added to the model
		model.addAttribute("events", eventService.getEvents()); // Pass events to the view
		return "eventList"; // Return the event list view
	}

	@GetMapping("/attendee-dashboard/{id}/book-event/{eventId}")
	public String bookEvent(@PathVariable Long id, @PathVariable int eventId, Model model) {
		try {
			User user = userService.findUserById(id);
			Event event = eventService.getEventById(eventId);

			if (user == null || event == null) {
				model.addAttribute("message", "Event or User not found!");
				return "error";
			}

			// Book the event and increment attendees
			Booking booking = bookingService.bookEvent(user, event);

			// Pass data to the confirmation page
			model.addAttribute("booking", booking);
			model.addAttribute("event", event);
			model.addAttribute("attendeeName", user.getName());
			model.addAttribute("attendeeEmail", user.getEmail());
			model.addAttribute("id", id);

			return "bookingConfirmation"; // Redirect to the booking confirmation page
		} catch (Exception e) {
			model.addAttribute("message", "Booking failed!");
			return "error";
		}
	}

	@GetMapping("/attendee-dashboard/{id}/myBookings")
	public String showBookedEvents(@PathVariable Long id, Model model) {
		try {
			// Fetch the list of events booked by the attendee using the EventService
			List<Event> events = bookingService.getBookingsByUserId(id);
			model.addAttribute("events", events); // Pass the list of events to the view
			model.addAttribute("attendeeId", id); // Pass the attendee's id to the view
			return "myBooking"; // Return the view that will display the events
		} catch (Exception e) {
			model.addAttribute("message", "No events found for this attendee.");
			return "error"; // If there was an error, show the error page
		}
	}

	@GetMapping("/attendee-dashboard/{id}/cancel-booking/{eventId}")
	public String cancelBooking(@PathVariable Long id, @PathVariable int eventId, Model model) {
	    try {
	        User user = userService.findUserById(id);
	        Event event = eventService.getEventById(eventId);

	        if (user == null || event == null) {
	            model.addAttribute("message", "Event or User not found!");
	            return "error";
	        }

	        bookingService.cancelBooking(user, event);
	        
			model.addAttribute("event", event);
			model.addAttribute("attendeeName", user.getName());
			model.addAttribute("id", id);
			
	        return "bookingCancellation"; 

	    } catch (NoSuchElementException ex) {
	        model.addAttribute("message", ex.getMessage());
	        return "error";  

	    } catch (Exception e) {
	        model.addAttribute("message", "An error occurred while cancelling the booking.");
	        return "error";
	    }
	}

}
