package com.invenico.maas.usermanager.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OnAccountCreationSmsEvent extends ApplicationEvent {

    private final String mobileNumber;

    private final String username;

    private final String password;

    public OnAccountCreationSmsEvent(Object source, String mobileNumber, String username, String password) {
        super(source);
        this.mobileNumber = mobileNumber;
        this.username = username;
        this.password = password;
    }
}
