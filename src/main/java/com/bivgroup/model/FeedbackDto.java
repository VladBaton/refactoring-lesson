package com.bivgroup.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDto {

    private String userEmail;
    private String message;
    private String category;
    private Integer rating;
    private Boolean urgent;
}
