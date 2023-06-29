package com.invenico.maas.security.jwt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestInfo {
    String ipAddress;

    String userAgent;

    String origin;


}
