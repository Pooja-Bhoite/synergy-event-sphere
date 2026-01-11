package com.amdocs.ses.repository;

import com.amdocs.ses.model.Event;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Integer> {

    // Find events by the userId (organizer)
    List<Event> findByUserId(Long userId);

	List<Event> findByUserIdAndEventNameContaining(Long userId, String eventName);

	List<Event> findByUserIdAndEventDate(Long userId, LocalDateTime date);

	List<Event> findByUserIdAndEventLocationContaining(Long userId, String eventLocation);

	List<Event> findByUserIdAndEventNameContainingIgnoreCase(Long userId, String eventName);

	List<Event> findByUserIdAndEventLocationContainingIgnoreCase(Long userId, String eventLocation);
	
	
	// Find all events for Attendee
	List<Event> findAll();
	
}

