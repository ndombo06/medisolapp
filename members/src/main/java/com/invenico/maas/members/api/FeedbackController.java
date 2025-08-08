package com.invenico.maas.members.api;

import com.invenico.maas.members.dto.request.FeedbackRequestDto;
import com.invenico.maas.members.dto.request.MessageRequestDto;
import com.invenico.maas.members.dto.response.FeedbackResponseDto;
import com.invenico.maas.members.dto.response.MessageResponseDto;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import com.invenico.maas.members.model.Feedback;
import com.invenico.maas.members.service.FeedbackMessageService;
import com.invenico.maas.members.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final FeedbackMessageService messageService;

    @PostMapping
    public ResponseEntity<FeedbackResponseDto> submitFeedback(@RequestBody final FeedbackRequestDto dto) {
        return ResponseEntity.ok(feedbackService.submitFeedback(dto));
    }

    @GetMapping("/{page}/{size}")
    public Page<Feedback> getLatestFeedbacks(@RequestParam(required = false) final Long serviceProviderId,
                                             @RequestParam(required = false) final FeedbackStatus status,
                                             @RequestParam(required = false) final FeedbackType type,
                                             @PathVariable final int page, @PathVariable final int size) {
        return feedbackService.findByProviderStatusType(serviceProviderId, status, type,
                PageRequest.of(page, size, Sort.by("submittedAt").descending()));
    }

    @PostMapping("/{reference}/messages")
    public ResponseEntity<Void> postMessage(@PathVariable final String reference,
                                            @RequestBody final MessageRequestDto dto) {
        messageService.postMessage(reference, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{reference}/messages")
    public ResponseEntity<List<MessageResponseDto>> getMessages(
            @PathVariable String reference) {
        return ResponseEntity.ok(messageService.getMessages(reference));
    }

    @GetMapping("/member")
    public List<Feedback> getFeedbacksByMember() {
        return feedbackService.findFeedbackByMember();
    }
}
