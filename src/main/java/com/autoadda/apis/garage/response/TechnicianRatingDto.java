package com.autoadda.apis.garage.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TechnicianRatingDto {
    private Integer id;
    private Integer technicianId;
    private String technicianName;
    private String technicianProfileImg;
    private Integer garageRatingId;
    private Integer workOrderId;
    private Integer garageId;
    private String garageName;
    private Integer customerId;
    private UserResponse customer;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
