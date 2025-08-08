package com.invenico.maas.commons.exceptions;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public final class ApiResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "Africa/Harare")
    private final LocalDateTime timestamp;

    private final Integer status;

    private final String message;

    private ApiResponse(Integer status, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.message = message;
    }

    public static ApiResponse with(Integer status, String message) {
        return new ApiResponse(status, message);
    }
}
