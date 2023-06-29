package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;


@Getter
public class AccountVerifiedEmailEvent extends ApplicationEvent {

    private final User user;

    public AccountVerifiedEmailEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
}
