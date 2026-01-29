package com.github.leon.store.exception;

import lombok.Data;

import java.util.List;

@Data
public class ErrorDTO {
    private String message;
    private List<ErrorField> errorFields;

    public ErrorDTO(String message) {
        this.message = message;
    }

    public ErrorDTO(String message, List<ErrorField> errorFields) {
        this.message = message;
        this.errorFields = errorFields;
    }
}
