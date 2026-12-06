package com.weatherrisk.dto;

import lombok.*;

/**
 * Response returned upon successful login or registration, containing the JWT token.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtResponseDTO {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String role;
}
