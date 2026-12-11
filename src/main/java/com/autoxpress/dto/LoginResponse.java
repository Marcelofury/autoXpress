package com.autoxpress.dto;

public record LoginResponse(Integer userId, String username, String fullName, String role) { }
