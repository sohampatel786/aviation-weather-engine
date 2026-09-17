package com.weatherrisk.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponseDTO {
    private String status;
    private String message;
    private LocalDateTime timestamp;
    private String path;
}