// dto/RegisterRequestDTO.java
package com.jobtracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RegisterRequestDTO {
    @NotBlank @Email
    private String email;
    // BCrypt only accepts up to 72 bytes
    @NotBlank @Size(min = 8, max = 72)
    private String password;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
}