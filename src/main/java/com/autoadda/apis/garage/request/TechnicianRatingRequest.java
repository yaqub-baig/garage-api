package com.autoadda.apis.garage.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TechnicianRatingRequest {
    @NotNull(message = "Technician ID is required")
    private Integer technicianId;

    @NotNull(message = "Technician rating is required")
    @Min(value = 1, message = "Technician rating must be at least 1")
    @Max(value = 5, message = "Technician rating must be at most 5")
    private Integer rating;

    @Size(max = 1000, message = "Technician comment cannot exceed 1000 characters")
    private String comment;
}
