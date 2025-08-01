package com.example.cabbooking.controller;

import com.example.cabbooking.dto.MessageResponse;
import com.example.cabbooking.dto.ProfileUpdateRequest;
import com.example.cabbooking.dto.VehicleRequest;
import com.example.cabbooking.entity.Driver;
import com.example.cabbooking.entity.User;
import com.example.cabbooking.entity.Vehicle;
import com.example.cabbooking.repository.DriverRepository;
import com.example.cabbooking.repository.UserRepository;
import com.example.cabbooking.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired private UserRepository userRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private VehicleRepository vehicleRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUserProfile(@RequestBody ProfileUpdateRequest updateRequest) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (updateRequest.getFirstName() != null) user.setFirstName(updateRequest.getFirstName());
        if (updateRequest.getLastName() != null) user.setLastName(updateRequest.getLastName());
        if (updateRequest.getPhoneNumber() != null) user.setPhoneNumber(updateRequest.getPhoneNumber());
        if (updateRequest.getProfilePictureUrl() != null) user.setProfilePictureUrl(updateRequest.getProfilePictureUrl());

        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("Profile updated successfully."));
    }

    @PostMapping("/vehicle")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<?> addOrUpdateVehicle(@Valid @RequestBody VehicleRequest vehicleRequest) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Driver driver = driverRepository.findById(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Driver profile not found"));

        Vehicle vehicle = driver.getVehicle();
        if (vehicle == null) {
            vehicle = new Vehicle();
            vehicle.setDriver(driver);
        }

        vehicle.setMake(vehicleRequest.getMake());
        vehicle.setModel(vehicleRequest.getModel());
        vehicle.setYear(vehicleRequest.getYear());
        vehicle.setLicensePlate(vehicleRequest.getLicensePlate());
        vehicle.setColor(vehicleRequest.getColor());
        vehicle.setCabType(vehicleRequest.getCabType());

        vehicleRepository.save(vehicle);
        return ResponseEntity.ok(new MessageResponse("Vehicle details updated successfully."));
    }
}
