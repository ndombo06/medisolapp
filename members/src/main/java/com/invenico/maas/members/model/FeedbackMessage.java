package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "feedback_messages",
        indexes = {
                @Index(name = "idx_feedback_messages_id", columnList = "id"),
                @Index(name = "idx_feedback_messages_sentAt", columnList = "sentAt"),
                @Index(name = "idx_feedback_messages_feedback_id", columnList = "feedback_id")
        }
)
public class FeedbackMessage extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderId; // Member ID or Staff ID

    private String senderRole; // MEMBER or STAFF

    private String username;

    @Lob
    @Column(length = 1000)
    private String message;

    private LocalDateTime sentAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id")
    private Feedback feedback;

}
