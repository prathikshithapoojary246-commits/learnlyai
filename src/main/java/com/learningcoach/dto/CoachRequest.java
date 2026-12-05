package com.learningcoach.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public record CoachRequest(@NotBlank @Size(max=2000) String question, List<Turn> history) {
 public record Turn(String role,String content) {}
}
