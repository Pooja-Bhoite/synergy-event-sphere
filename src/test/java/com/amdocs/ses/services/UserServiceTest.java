package com.amdocs.ses.services;

import com.amdocs.ses.model.User;
import com.amdocs.ses.service.UserService;
import com.amdocs.ses.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Test
    public void testValidateLoginSuccess() {
        User user = new User("John Doe", "john.doe@example.com", "password", "organizer");
        when(userRepository.findByEmailAndPassword("john.doe@example.com", "password")).thenReturn(Optional.of(user));

        Optional<User> loggedInUser = userService.validateLogin("john.doe@example.com", "password");

        assertEquals(user, loggedInUser.get());
    }

    @Test
    public void testValidateLoginFailure() {
        when(userRepository.findByEmailAndPassword("invalid@email.com", "wrongPassword")).thenReturn(Optional.empty());

        Optional<User> loggedInUser = userService.validateLogin("invalid@email.com", "wrongPassword");

        assertEquals(Optional.empty(), loggedInUser);
    }

    
   

    @Test
    public void testFindUserByIdNotFound() {
        when(userRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.findUserById(10L));
    }
}