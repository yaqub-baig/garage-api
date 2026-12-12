package com.autoadda.apis.garage.mapper;

import com.autoadda.apis.garage.clients.AuthClient;
import com.autoadda.apis.garage.entity.GarageRating;
import com.autoadda.apis.garage.entity.GarageRatingResponse;
import com.autoadda.apis.garage.entity.Technician;
import com.autoadda.apis.garage.entity.TechnicianRating;
import com.autoadda.apis.garage.response.GarageRatingDto;
import com.autoadda.apis.garage.response.OwnerResponseDto;
import com.autoadda.apis.garage.response.RateableTechnicianDto;
import com.autoadda.apis.garage.response.TechnicianRatingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GarageRatingMapper {
    private final AuthClient authClient;
    public GarageRatingDto entityToDto(GarageRating entity) {
        if (entity == null) {
            return null;
        }

        GarageRatingDto dto = GarageRatingDto.builder()
                .id(entity.getId())
                .garageId(entity.getGarage() != null ? entity.getGarage().getId() : null)
                .garageName(entity.getGarage() != null ? entity.getGarage().getName() : null)
                .workOrderId(entity.getWorkOrder() != null ? entity.getWorkOrder().getId() : null)
                .customerId(entity.getCustomerId())
                .customer(authClient.getUser(entity.getCustomerId()))
                .rating(entity.getRating())
                .reviewText(entity.getReviewText())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();

        if (entity.getOwnerResponse() != null) {
            dto.setOwnerResponse(ownerResponseToDto(entity.getOwnerResponse()));
        }

        // Nested under the garage rating, so the customer is already on the parent DTO
        dto.setTechnicianRatings(entity.getTechnicianRatings() == null ? java.util.List.of()
                : entity.getTechnicianRatings().stream()
                        .map(tr -> technicianRatingToDto(tr, false))
                        .toList());

        return dto;
    }

    public OwnerResponseDto ownerResponseToDto(GarageRatingResponse entity) {
        if (entity == null) {
            return null;
        }

        return OwnerResponseDto.builder()
                .id(entity.getId())
                .responderId(entity.getResponderId())
                .responseText(entity.getResponseText())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public TechnicianRatingDto technicianRatingToDto(TechnicianRating entity, boolean includeCustomer) {
        if (entity == null) {
            return null;
        }

        Technician technician = entity.getTechnician();
        GarageRating garageRating = entity.getGarageRating();

        return TechnicianRatingDto.builder()
                .id(entity.getId())
                .technicianId(technician != null ? technician.getId() : null)
                .technicianName(technicianName(technician))
                .technicianProfileImg(technician != null ? technician.getProfileImg() : null)
                .garageRatingId(garageRating != null ? garageRating.getId() : null)
                .workOrderId(entity.getWorkOrder() != null ? entity.getWorkOrder().getId() : null)
                .garageId(garageRating != null && garageRating.getGarage() != null ? garageRating.getGarage().getId() : null)
                .garageName(garageRating != null && garageRating.getGarage() != null ? garageRating.getGarage().getName() : null)
                .customerId(entity.getCustomerId())
                .customer(includeCustomer ? authClient.getUser(entity.getCustomerId()) : null)
                .rating(entity.getRating())
                .comment(entity.getComment())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public RateableTechnicianDto toRateableTechnician(Technician technician) {
        return RateableTechnicianDto.builder()
                .technicianId(technician.getId())
                .name(technicianName(technician))
                .profileImg(technician.getProfileImg())
                .build();
    }

    private String technicianName(Technician technician) {
        if (technician == null) {
            return null;
        }
        String first = technician.getFirstName() != null ? technician.getFirstName() : "";
        String last = technician.getLastName() != null ? technician.getLastName() : "";
        String name = (first + " " + last).trim();
        return name.isEmpty() ? null : name;
    }
}
