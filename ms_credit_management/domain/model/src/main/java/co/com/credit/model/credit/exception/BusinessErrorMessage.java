package co.com.credit.model.credit.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessErrorMessage {
    INVALID_REQUEST("", "The request is invalid", 400, "Bad Request");

    private final String code;
    private final String message;
    private final Integer status;
    private final String type;
}
