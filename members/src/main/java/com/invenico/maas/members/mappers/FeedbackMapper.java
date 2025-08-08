package com.invenico.maas.members.mappers;

import com.invenico.maas.members.dto.response.MessageResponseDto;
import com.invenico.maas.members.model.FeedbackMessage;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FeedbackMapper {
    MessageResponseDto map(FeedbackMessage feedbackMessage);
}
