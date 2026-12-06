package com.weatherrisk.dto;

import lombok.*;

/**
 * User profile information returned by the /api/auth/me endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfoDTO {

    private Long id;
    private String username;
    private String role;
}
