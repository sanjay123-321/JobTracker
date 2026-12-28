// dto/JobApplicationRequestDTO.java
package com.jobtracker.dto;

import com.jobtracker.model.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class JobApplicationRequestDTO {
    @NotBlank
    private String companyName;
    @NotBlank
    private String appliedPosition;
    @NotNull
    private LocalDate dateApplied;
    @NotNull
    private ApplicationStatus applicationStatus;
}