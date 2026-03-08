package com.emergency.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {

    @NotBlank(message = "type es requerido")
    private String type;

    @NotBlank(message = "vehicle_plate es requerido")
    @JsonProperty("vehicle_plate")
    private String vehiclePlate;

    @NotNull(message = "coordinates es requerido")
    private Coordinates coordinates;

    @NotBlank(message = "status es requerido")
    private String status;
}