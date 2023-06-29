package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.Token;
import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;


@Getter
public class AccountVerificationEmailEvent extends ApplicationEvent {

    private final User user;

    private final Token token;

    public AccountVerificationEmailEvent(Object source, User user, Token token) {
        super(source);
        this.user = user;
        this.token = token;
    }
}
