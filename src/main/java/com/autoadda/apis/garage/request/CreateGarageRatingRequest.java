package com.autoadda.apis.garage.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateGarageRatingRequest {
    @NotNull(message = "Work order ID is required")
    private Integer workOrderId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Size(max = 2000, message = "Review text cannot exceed 2000 characters")
    private String reviewText;

    // Optional: ratings for technicians who worked on this work order (submitted together with the garage rating)
    @Valid
    private List<TechnicianRatingRequest> technicianRatings;
}
