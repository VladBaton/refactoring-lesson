package com.bivgroup.model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDto {

    @NotNull(message = "Email is required")
    @NotEmpty(message = "Email is required")
    @Pattern(regexp = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Invalid email format")
    private String userEmail;

    @NotNull(message = "Message is required")
    @NotEmpty(message = "Message is required")
    @Size(max = 1000, message = "Message too long")
    private String message;

    private String category;
    private Integer rating;
    private Boolean urgent;
}
