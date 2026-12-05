package com.learningcoach.dto;
import jakarta.validation.constraints.*;
public record SessionRequest(@NotBlank String subjectName,@NotBlank String topic,
 @NotNull @Min(1) @Max(1440) Integer minutes,String notes) {}
