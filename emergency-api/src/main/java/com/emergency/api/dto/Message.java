package com.emergency.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    private String type;
    private String vehiclePlate;
    private Coordinates coordinates;
    private String status;
    private String timestamp;
}
