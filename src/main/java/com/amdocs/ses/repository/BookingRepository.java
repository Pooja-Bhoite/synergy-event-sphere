package com.amdocs.ses.repository;

import com.amdocs.ses.model.Booking;
import com.amdocs.ses.model.Event;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

    // Fetch a specific booking by userId and eventId
    @Query("SELECT b FROM Booking b WHERE b.user.userId = :userId AND b.event.eventId = :eventId")
    Optional<Booking> findBookingByUserAndEvent(@Param("userId") Long userId, @Param("eventId") int eventId);

    // Delete a booking by userId and eventId
    @Modifying
    @Transactional
    @Query("DELETE FROM Booking b WHERE b.user.userId = :userId AND b.event.eventId = :eventId")
    int deleteBookingByUserAndEvent(@Param("userId") Long userId, @Param("eventId") int eventId);

    // Fetch all events the user has booked
	@Query("SELECT e FROM Event e WHERE e.eventId IN (SELECT b.event.eventId FROM Booking b WHERE b.user.userId = :userId AND b.status = 'BOOKED')")
	List<Event> findEventsByUserId(@Param("userId") Long userId);
	

	List<Booking> findByEvent_EventId(int eventId);
	
	@Query(value = "SELECT u.name AS attendee_name, u.email AS attendee_email, b.status AS booking_status, b.created_at AS booking_date " +
            "FROM Bookings b " +
            "JOIN Users u ON b.user_id = u.user_id " +
            "WHERE b.event_id = :eventId AND u.role = 'attendee'", nativeQuery = true)
	List<Map<String, Object>> findAttendeesForEvent(@Param("eventId") int eventId);
}



