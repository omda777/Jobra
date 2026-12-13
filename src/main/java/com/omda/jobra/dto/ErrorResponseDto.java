package com.omda.jobra.dto;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        int httpStatusCode,
        String message,
        String apiPath,
        LocalDateTime errorTime){
}
