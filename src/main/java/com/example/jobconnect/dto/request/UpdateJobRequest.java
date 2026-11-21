package com.example.jobconnect.dto.request;

import com.example.jobconnect.model.entity.EmploymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Payload for updating a job. Send only the fields you want to change.")
public class UpdateJobRequest {

    @Schema(description = "New job title", example = "Lead Java Developer", nullable = true)
    private String title;

    @Schema(description = "New job description", example = "Lead a team building Spring Boot microservices.", nullable = true)
    private String description;

    @Schema(description = "Comma-separated list of required skills", example = "Java, Spring Boot, SQL, Docker", nullable = true)
    private String skills;

    @Schema(description = "New salary amount, cannot be negative", example = "9000", minimum = "0", nullable = true)
    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salary;

    @Schema(description = "New job location", example = "Cairo, Egypt", nullable = true)
    private String location;

    @Schema(description = "Type of employment", example = "FULL_TIME", nullable = true)
    private EmploymentType employmentType;
}