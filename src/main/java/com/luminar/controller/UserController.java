package com.luminar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.luminar.entity.Transaction;
import com.luminar.entity.User;
import com.luminar.service.UserService;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    }

    @PostMapping("/verify-otp")
    public String verify(@RequestParam String mobile,
                         @RequestParam String otp) {
        return userService.verifyOtp(mobile, otp);
    }

    @PostMapping("/login")
    public String login(@RequestParam String mobile) {
        return userService.login(mobile);
    }



    @GetMapping("/transactions/{userId}")
    public List<Transaction> history(@PathVariable Long userId) {
        return userService.getTransactions(userId);
    }
}