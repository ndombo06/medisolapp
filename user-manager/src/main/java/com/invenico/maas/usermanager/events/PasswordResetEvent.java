package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PasswordResetEvent extends ApplicationEvent {

    private final User user;

    private final String rawPassword;

    public PasswordResetEvent(Object source, User user, String rawPassword) {
        super(source);
        this.user = user;
        this.rawPassword = rawPassword;
    }
}
