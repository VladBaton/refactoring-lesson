package com.bivgroup.mapper;

import com.bivgroup.model.Feedback;
import com.bivgroup.model.FeedbackDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Mapper(componentModel = "spring", imports = {Objects.class, LocalDateTime.class})
@Component
public abstract class FeedbackMapper {

    public abstract FeedbackDto toFeedbackDto(Feedback feedback);

    @Mapping(target = "category", expression = "java(Objects.nonNull(feedbackDto.getCategory()) ? feedbackDto.getCategory() : \"general\")")
    @Mapping(target = "urgent", expression = "java(Objects.nonNull(feedbackDto.getUrgent()) && feedbackDto.getUrgent())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "status", constant = "NEW")
    public abstract Feedback createNewFeedbackFromDto(FeedbackDto feedbackDto);
}
