package com.example.cabbooking.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class PasswordResetRequest {
    @NotBlank private String token;
    @NotBlank @Size(min = 6) private String newPassword;
}
