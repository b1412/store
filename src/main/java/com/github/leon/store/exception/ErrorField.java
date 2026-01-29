package com.github.leon.store.exception;

import lombok.Data;

@Data
public class ErrorField {
    private String field;
    private String message;

    public ErrorField(String field, String message) {
        this.field = field;
        this.message = message;
    }
}
