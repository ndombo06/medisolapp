package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "feedbacks",
        indexes = {
                @Index(name = "idx_feedbacks_member_number", columnList = "memberNumber"),
                @Index(name = "idx_feedbacks_service_provider_id", columnList = "serviceProviderId"),
                @Index(name = "idx_feedbacks_type", columnList = "type"),
                @Index(name = "idx_feedbacks_submitted_at", columnList = "submittedAt"),
                @Index(name = "idx_feedbacks_id", columnList = "id"),
                @Index(name = "idx_feedbacks_reference", columnList = "reference", unique = true)
        }
)
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String memberNumber;

    private String memberName;

    @Enumerated(EnumType.STRING)
    private FeedbackType type;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private FeedbackStatus status = FeedbackStatus.NEW;

    private String reference;

    private String responseMessage;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "Africa/Harare")
    private LocalDateTime submittedAt = LocalDateTime.now();

    @Column(nullable = false)
    private String visitId;

    @JsonIgnore
    @Column(nullable = false)
    private Long serviceProviderId;

    private String serviceProviderName;
}
