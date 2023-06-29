package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.Token;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ForgotPasswordEvent extends ApplicationEvent {

    private final Token token;

    public ForgotPasswordEvent(Object source, Token token) {
        super(source);
        this.token = token;
    }
}
