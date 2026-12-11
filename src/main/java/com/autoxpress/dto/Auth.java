package com.autoxpress.dto;

public record LoginRequest(String username, String password) { }

public record LoginResponse(Integer userId, String username, String fullName, String role) { }
