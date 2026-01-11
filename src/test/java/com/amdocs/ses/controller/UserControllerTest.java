package com.amdocs.ses.controller;
import com.amdocs.ses.controller.UserController;
import com.amdocs.ses.model.User;
import com.amdocs.ses.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private Model model;

    @Test
    public void testShowLoginPage() {
        String viewName = userController.showLoginPage();
        assertEquals("login", viewName);
    }

    @Test
    public void testLoginUserSuccess() {
        User user = new User();
        user.setRole("organizer");
        user.setUserId(1L);
        when(userService.validateLogin("test@email.com", "password")).thenReturn(Optional.of(user));

        String viewName = userController.loginUser("test@email.com", "password", model);
        assertEquals("redirect:/organizer-dashboard/1", viewName);
    }

    @Test
    public void testLoginUserFailure() {
        when(userService.validateLogin("invalid@email.com", "invalidPassword")).thenReturn(Optional.empty());

        String viewName = userController.loginUser("invalid@email.com", "invalidPassword", model);
        assertEquals("login", viewName);
    }

    @Test
    public void testShowRegisterPage() {
        String viewName = userController.showRegisterPage();
        assertEquals("register", viewName);
    }

    // ... Add more test cases for other controller methods
}
