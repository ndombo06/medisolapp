package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OnUserCreateEvent extends ApplicationEvent {

    private final User user;

    private final String password;

    public OnUserCreateEvent(Object source, User user, String password) {
        super(source);
        this.user = user;
        this.password = password;
    }
}
