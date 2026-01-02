package com.anu.encrypttool.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.anu.encrypttool.dto.RegisterRequest;
import com.anu.encrypttool.model.OperationLog;
import com.anu.encrypttool.model.User;
import com.anu.encrypttool.repository.OperationLogRepository;
import com.anu.encrypttool.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private OperationLogRepository operationLogRepository;


    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register-form";
    }
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        return "login-form";   // shows login-form.html
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          Model model,
                          HttpSession session) {

        User user = userService.login(email, password);

        if (user == null) {
            model.addAttribute("errorMessage", "Invalid email or password");
            return "login-form";
        }

        session.setAttribute("loggedInUserId", user.getUserId());
        session.setAttribute("loggedInUserName", user.getName());

        model.addAttribute("userName", user.getName());
        return "user-home";
    }
    @GetMapping("/logout")
    public String logout(jakarta.servlet.http.HttpSession session, Model model) {
        if (session != null) {
            session.invalidate();  // clears loggedInUserId and everything else
        }
        model.addAttribute("successMessage", "You have been logged out.");
        return "login-form";
    }
    @GetMapping("/user/home")
    public String showUserHome(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("loggedInUserId");
        String userName = (String) session.getAttribute("loggedInUserName");
        if (userId == null) {
            return "login-form";
        }
        model.addAttribute("userName", userName);
        return "user-home";     // this is your existing HTML
    }
    @GetMapping("/user/activity")
    public String showUserActivity(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("loggedInUserId");
        if (userId == null) {
            return "login-form";
        }
        
        List<OperationLog> userLogs = operationLogRepository.findByUserIdOrderByTimestampDesc(userId);
        model.addAttribute("userLogs", userLogs);
        model.addAttribute("userId", userId);
        
        return "user-activity";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                             BindingResult bindingResult,
                             Model model) {

        if (bindingResult.hasErrors()) {
            return "register-form";
        }

        try {
            userService.registerUser(
                    request.getName(),
                    request.getEmail(),
                    request.getPhone(),
                    request.getPassword()
            );
            model.addAttribute("successMessage", "Registration successful. Please login.");
            return "login-form"; // will create later
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register-form";
        }
    }
}
