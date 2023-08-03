package com.invenico.maas.notifications.emails;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import java.io.IOException;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender emailSender;

    private final Configuration configuration;

    public void sendMail(Email email) throws MessagingException {

        MimeMessage mail = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mail, true);

        helper.setTo(email.getRecipients());
        helper.setFrom("info@jugaad.co.zw");
        helper.setSubject(email.getSubject());
        helper.setText(email.getBody(), true);

        new Thread(() -> emailSender.send(mail)).start();

    }

    public void sendEmail(Email email) throws MessagingException, IOException, TemplateException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage);
        helper.setSubject(email.getSubject());
        helper.setTo(email.getRecipients());
        helper.setFrom("info@jugaad.co.zw");
        String emailContent = getEmailContent(email);
        helper.setText(emailContent, true);
        email.getAttachments().forEach(attachment -> {
            try {
                helper.addAttachment(attachment.getName(), attachment.getFile());
            } catch (MessagingException e) {
                log.debug("### Failed to add attachment due to {}", e.getMessage());
            }
        });

        log.info("#### Sending email");
        emailSender.send(mimeMessage);
        log.info("#### Email send");
    }

    String getEmailContent(Email email) {
        StringWriter stringWriter = new StringWriter();
        Map<String, Object> model = new HashMap<>();
        model.put("mail", email);

        try {
            Template t = configuration.getTemplate("email.ftl");

            return FreeMarkerTemplateUtils.processTemplateIntoString(t, model);

        } catch (IOException | TemplateException e) {
            log.error("Failed to create an html representation of the email message due to : {}", e.getMessage());
        }

        return stringWriter.getBuffer().toString();
    }
}
