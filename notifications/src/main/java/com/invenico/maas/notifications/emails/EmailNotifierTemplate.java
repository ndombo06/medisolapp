package com.invenico.maas.notifications.emails;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import static java.util.Objects.isNull;

@Slf4j
public abstract class EmailNotifierTemplate {

    private final EmailService emailService;

    protected String subject;

    protected final Set<String> recipient = new HashSet<>();

    protected EmailFormatter emailFormatter = new EmailFormatter();

    private Email email = new Email();

    protected String name;

    protected Set<Attachment> attachments = new HashSet<>();

    protected EmailNotifierTemplate(EmailService emailService) {
        this.emailService = emailService;
    }

    private void buildMessage() {
        if (isNull(emailFormatter.getMessage())) {
            throw new InvalidRequestException("Email body is required");
        }

        this.email = Email.builder()
                .subject(this.subject)
                .name(name)
                .body(emailFormatter.getMessage().toString())
                .attachments(attachments)
                .build();
    }

    public void sendEmail() {

        this.buildMessage();

        if (!this.recipient.isEmpty()) {
            this.recipient.forEach(recipient -> {
                this.email.setRecipients(recipient);
                try {
                    emailService.sendEmail(this.email);
                } catch (MessagingException | IOException | TemplateException e) {
                    e.printStackTrace();
                    log.info("### Failed to send an email due to {}", e.getMessage());
                }
            });
        }

        this.recipient.clear();
    }
}
