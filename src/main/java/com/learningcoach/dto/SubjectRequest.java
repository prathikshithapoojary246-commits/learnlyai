package com.learningcoach.dto;
import jakarta.validation.constraints.*;
public record SubjectRequest(@NotBlank String name,@NotBlank String level,
 @NotNull @Min(0) @Max(100) Integer progress,@NotNull @Min(1) @Max(1000) Integer targetHours) {}
