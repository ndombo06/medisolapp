package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OnAccountCreationEmailEvent extends ApplicationEvent {

    private final User user;

    public OnAccountCreationEmailEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
}
