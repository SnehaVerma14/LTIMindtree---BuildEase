package com.examly.springapp.controller;

import com.examly.springapp.model.LoginDTO;
import com.examly.springapp.model.ResendDto;
import com.examly.springapp.model.User;
import com.examly.springapp.model.UserDTO;
import com.examly.springapp.model.VerificationRequest;
import com.examly.springapp.service.EmailVerificationService;
import com.examly.springapp.service.UserService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication and user management.
 * Handles registration, login, OTP verification, and user data retrieval.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserService service;

    @Autowired
    private EmailVerificationService emailVerificationService;

    /**
     * Constructor-based dependency injection.
     *
     * @param service UserService implementation
     */
    public AuthController(UserService service) {
        this.service = service;
    }

    /**
     * Registers a new user.
     *
     * @param user User object with registration details
     * @return ResponseEntity with created user or error message
     */
    @PostMapping("/register")
    public ResponseEntity<?> createUser(@Valid @RequestBody User user) {
        try {
            return new ResponseEntity<>(service.createUser(user), HttpStatusCode.valueOf(201));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Initiates login and sends OTP to user's email.
     *
     * @param credentials LoginDTO containing email and password
     * @return ResponseEntity with login status or error message
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginDTO credentials) {
        try {
            return new ResponseEntity<>(service.loginUser(credentials), HttpStatusCode.valueOf(200));
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Verifies the OTP sent to user's email.
     *
     * @param request VerificationRequest containing email and OTP code
     * @return ResponseEntity with JWT token or error message
     */
    @PostMapping("/verifyCode")
    public ResponseEntity<?> verifyCode(@RequestBody VerificationRequest request) {
        try {
            return new ResponseEntity<>(service.verifyLoginCode(request.getEmail(), request.getCode()), HttpStatusCode.valueOf(200));
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Resends OTP to the user's email if the previous one has expired.
     *
     * @param dto ResendDto containing user's email
     * @return ResponseEntity with success or failure message
     */
    @PostMapping("/resendOtp")
    public ResponseEntity<String> resendOtp(@RequestBody ResendDto dto) {
        try {
            emailVerificationService.resendVerificationCode(dto.getEmail());
            return ResponseEntity.ok("New OTP sent to your email.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP: " + e.getMessage());
        }
    }

    /**
     * Retrieves user details by ID.
     * Accessible only by users with 'User' role.
     *
     * @param id User ID
     * @return ResponseEntity with UserDTO or 404 if not found
     */
    @PreAuthorize("hasRole('User')")
    @GetMapping("/user/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO userDTO = service.getUserById(id);
        if (userDTO == null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
        return new ResponseEntity<>(userDTO, HttpStatusCode.valueOf(200));
    }
}
