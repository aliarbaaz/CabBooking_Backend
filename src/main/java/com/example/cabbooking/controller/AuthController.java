package com.example.cabbooking.controller;

import com.example.cabbooking.dto.*;
import com.example.cabbooking.entity.Driver;
import com.example.cabbooking.entity.PasswordResetToken;
import com.example.cabbooking.entity.User;
import com.example.cabbooking.entity.UserType;
import com.example.cabbooking.repository.DriverRepository;
import com.example.cabbooking.repository.PasswordResetTokenRepository;
import com.example.cabbooking.repository.UserRepository;
import com.example.cabbooking.security.JwtUtil;
import com.example.cabbooking.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private PasswordResetTokenRepository tokenRepository;
    @Autowired private EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody LoginRequest loginRequest) throws Exception {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
        final String jwt = jwtUtil.generateToken(userDetails);
//        System.out.println("JWT: " + jwt);
        return ResponseEntity.ok(new JwtResponse(jwt));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody RegistrationRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setUserType(UserType.CUSTOMER);
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("Customer registered successfully!"));
    }

    @PostMapping("/register/driver")
    public ResponseEntity<?> registerDriver(@Valid @RequestBody RegistrationRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setUserType(UserType.DRIVER);
        User savedUser = userRepository.save(user);

        Driver driver = new Driver();
        driver.setUser(savedUser);
        driver.setLicenseNumber(req.getLicenseNumber());
        driver.setLicenseImageUrl(req.getLicenseImageUrl());
        driverRepository.save(driver);
        return ResponseEntity.ok(new MessageResponse("Driver registered successfully! Awaiting admin approval."));
    }

    // --- NEW PASSWORD MANAGEMENT ENDPOINTS ---
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        User user = userRepository.findByEmail(forgotPasswordRequest.getEmail())
                .orElse(null);

        if (user == null) {
            // Return a generic message to prevent user enumeration attacks
            return ResponseEntity.ok(new MessageResponse("If an account with that email exists, a password reset token has been sent."));
        }

        String token = UUID.randomUUID().toString();
        PasswordResetToken myToken = new PasswordResetToken(token, user);
        tokenRepository.save(myToken);

        // Send email
        emailService.sendPasswordResetEmail(user.getFirstName(), user.getEmail(), token);

        return ResponseEntity.ok(new MessageResponse("If an account with that email exists, a password reset token has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordResetRequest passwordResetRequest) {
        PasswordResetToken token = tokenRepository.findByToken(passwordResetRequest.getToken()).orElse(null);
        if (token == null || token.getExpiryDate().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid or expired token."));
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(passwordResetRequest.getNewPassword()));
        userRepository.save(user);

        // Delete the token after use
        tokenRepository.delete(token);

        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully."));
    }
}