package com.omda.jobra.dto;

public record LoginResponseDto(String message, UserDto user, String jwtToken) {
}