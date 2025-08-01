package com.example.cabbooking.dto;


import com.example.cabbooking.entity.CabType;
import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class VehicleRequest {
    @NotBlank private String make;
    @NotBlank private String model;
    private int year;
    @NotBlank private String licensePlate;
    @NotBlank private String color;
    private CabType cabType;
}
