package com.autoadda.apis.garage.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CanRateResponse {
    private Boolean canRate;
    private String reason;
    private Integer workOrderId;
    private Integer garageId;
    // Technicians who worked on this work order and can be rated alongside the garage
    private List<RateableTechnicianDto> technicians;
}
