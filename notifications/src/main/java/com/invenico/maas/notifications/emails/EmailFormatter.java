package com.invenico.maas.notifications.emails;

import lombok.Data;

import static java.util.Objects.nonNull;

@Data
public class EmailFormatter {

    private StringBuilder message;

    public EmailFormatter() {
        message = new StringBuilder();
    }

    public void addParagraph(String text) {
        this.message.append("<p>").append(text).append("</p>");
    }

    public void addGreeting(String greeting) {
        this.message.insert(0, "<p>" + greeting + "</p>");
    }

    public void addLink(String link) {
        this.message.append("<p><a href=").append(link).append(">Click</a></p>");
    }

    public static String bold(String text) {
        return "<strong>" + text + "</strong>";
    }

    public static String italic(String text) {
        return "<i>" + text + "</i>";
    }

    void clearFields() {
        if (nonNull(this.message))
            this.message = new StringBuilder();
    }

}
