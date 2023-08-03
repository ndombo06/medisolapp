package com.invenico.maas.notifications.emails;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

import static java.util.Objects.isNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Email {

    private String subject;

    private String body;

    private String recipients;

    private String name;

    private Set<Attachment> attachments;

    public Set<Attachment> getAttachments() {
        if(isNull(attachments)){
            this.attachments = new HashSet<>();
        }
        return attachments;
    }
}
