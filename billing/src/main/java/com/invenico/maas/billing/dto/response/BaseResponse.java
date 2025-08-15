package com.invenico.maas.billing.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@NoArgsConstructor
public class BaseResponse<T> {

    private int responseCode;

    private String message;

    private T data;

    private BaseResponse(final int responseCode, final String message, final T data) {
        this.responseCode = responseCode;
        this.message = message;
        this.data = data;
    }

    public static <T> BaseResponse<T> with(HttpStatus status, String message, T data) {
        return new BaseResponse<>(status.value(), message, data);
    }

    public static <T> BaseResponse<T> with(HttpStatus status, String message) {
        return new BaseResponse<>(status.value(), message, null);
    }

}
