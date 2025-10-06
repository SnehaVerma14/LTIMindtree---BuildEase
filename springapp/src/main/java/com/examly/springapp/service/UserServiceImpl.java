package com.examly.springapp.service;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.examly.springapp.config.JwtUtils;
import com.examly.springapp.exceptions.DuplicateEmailException;
import com.examly.springapp.exceptions.EmailNotFoundException;
import com.examly.springapp.exceptions.OtpException;
import com.examly.springapp.model.ErrorLog;
import com.examly.springapp.model.LoginDTO;
import com.examly.springapp.model.User;
import com.examly.springapp.model.UserDTO;
import com.examly.springapp.repository.ErrorLogRepo;
import com.examly.springapp.repository.UserRepo;

/**
 * Service implementation for user-related operations such as registration,
 * login, OTP verification, and user retrieval.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;
    private final ErrorLogRepo errorLogRepo;

    @Autowired
    private EmailVerificationService emailVerificationService;

    /**
     * Constructor-based dependency injection for required components.
     */
    public UserServiceImpl(UserRepo userRepo, PasswordEncoder encoder, JwtUtils jwtUtils, ErrorLogRepo errorLogRepo) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
        this.errorLogRepo = errorLogRepo;
    }

    /**
     * Registers a new user after checking for duplicate email.
     * Password is encoded before saving.
     *
     * @param user User object to be created
     * @return Created User object
     * @throws DuplicateEmailException if email already exists
     */
    @Override
    public User createUser(User user) {
        User exists = userRepo.findByEmail(user.getEmail());
        if (exists != null) {
            throw new DuplicateEmailException("Email Already Exists");
        }

        user.setPassword(encoder.encode(user.getPassword().trim()));
        User savedUser = userRepo.save(user);

        // Log user creation
        errorLogRepo.save(new ErrorLog(
                "INFO",
                "DATABASE",
                200,
                "User " + savedUser.getUserId() + " created",
                new Date(),
                String.valueOf(savedUser.getUserId()),
                "UserService"
        ));

        return savedUser;
    }

    /**
     * Initiates login by validating credentials and sending OTP to email.
     *
     * @param credentials LoginDTO containing email and password
     * @return LoginDTO with email if OTP is sent
     * @throws EmailNotFoundException if credentials are invalid
     */
    @Override
    public LoginDTO loginUser(LoginDTO credentials) {
        User exists = userRepo.findByEmail(credentials.getEmail());

        if (exists != null && encoder.matches(credentials.getPassword(), exists.getPassword())) {
            emailVerificationService.sendVerificationCode(credentials.getEmail());
            return new LoginDTO(exists.getEmail());
        } else {
            throw new EmailNotFoundException("Invalid email or password");
        }
    }

    /**
     * Verifies the OTP sent to the user's email and returns JWT token on success.
     *
     * @param email User's email
     * @param code  OTP code to verify
     * @return LoginDTO with user details and JWT token
     * @throws EmailNotFoundException if email is not found
     * @throws OtpException           if OTP is invalid
     */
    public LoginDTO verifyLoginCode(String email, String code) {
        if (emailVerificationService.verifyCode(email, code)) {
            User user = userRepo.findByEmail(email);
            if (user == null) {
                throw new EmailNotFoundException("Email not found");
            }

            emailVerificationService.clearCode(email);

            return new LoginDTO(
                    user.getUserId(),
                    user.getUsername(),
                    jwtUtils.generateToken(user.getEmail()),
                    user.getUserRole()
            );
        } else {
            throw new OtpException("Invalid verification code");
        }
    }

    /**
     * Retrieves user details by user ID.
     *
     * @param id User ID
     * @return UserDTO with basic user information or null if not found
     */
    public UserDTO getUserById(Long id) {
        User existing = userRepo.findById(id).orElse(null);
        return existing == null ? null :
                new UserDTO(existing.getUsername(), existing.getEmail(), existing.getMobileNumber());
    }
}

