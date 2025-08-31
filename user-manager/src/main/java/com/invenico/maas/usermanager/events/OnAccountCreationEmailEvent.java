package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OnAccountCreationEmailEvent extends ApplicationEvent {

    private final User user;

    private final String clearPassword;

    public OnAccountCreationEmailEvent(Object source, User user, String clearPassword) {
        super(source);
        this.user = user;
        this.clearPassword = clearPassword;
    }
}
