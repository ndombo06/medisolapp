package com.invenico.maas.usermanager.events;

import com.invenico.maas.usermanager.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OnAccountCreationSmsEvent extends ApplicationEvent {

    private final User user;

    private final String mobileNumber;

    public OnAccountCreationSmsEvent(Object source, User user, String mobileNumber) {
        super(source);
        this.user = user;
        this.mobileNumber = mobileNumber;
    }
}
