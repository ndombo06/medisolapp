package com.invenico.maas.notifications.smses.zb;

import lombok.Data;

@Data
public class ZbSmsRequest {
    private String destination;
    private String msg;
}
