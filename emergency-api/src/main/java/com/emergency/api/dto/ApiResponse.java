package com.emergency.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {

    private String status;
    private String message;
    private String eventId;
    private String processedBy;
    private long timestamp;

    public static ApiResponse success(String eventId, String processedBy, String message) {
        return ApiResponse.builder()
                .status("OK")
                .message(message)
                .eventId(eventId)
                .processedBy(processedBy)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public static ApiResponse rejected(String eventId, String processedBy, String message) {
        return ApiResponse.builder()
                .status("IGNORED")
                .message(message)
                .eventId(eventId)
                .processedBy(processedBy)
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
