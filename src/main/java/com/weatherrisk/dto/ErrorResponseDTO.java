package com.weatherrisk.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Standard error response structure for API error handling.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponseDTO {

    private int status;
    private String error;
    private String message;
    private String path;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
