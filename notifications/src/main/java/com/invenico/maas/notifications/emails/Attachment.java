package com.invenico.maas.notifications.emails;

import java.io.File;
import lombok.Data;

@Data
public class Attachment {

    private String name;

    private File file;

    public Attachment(String name, File file) {
        this.name = name;
        this.file = file;
    }
}
