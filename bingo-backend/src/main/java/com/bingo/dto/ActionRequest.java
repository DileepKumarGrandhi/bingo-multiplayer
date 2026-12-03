package com.bingo.dto;

import jakarta.validation.constraints.NotBlank;

public record ActionRequest(@NotBlank String playerId) {}
