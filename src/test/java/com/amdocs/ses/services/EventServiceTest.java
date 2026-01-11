package com.amdocs.ses.services;
import com.amdocs.ses.model.Event;
import com.amdocs.ses.service.EventService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EventServiceTest {

    private final EventService eventService = new EventService();

   

    

    @Test
    public void testGetEventById_ThrowsException_WhenNotFound() {
        int eventId = 1;

        assertThrows(RuntimeException.class, () -> eventService.getEventById(eventId));
    }
    

   

   
}