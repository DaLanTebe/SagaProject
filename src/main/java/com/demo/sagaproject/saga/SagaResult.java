package com.demo.sagaproject.saga;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaResult {
    private boolean success;
    private String message;
    private Object data;

    public static SagaResult success(String message) {
        return new SagaResult(true, message, null);
    }

    public static SagaResult success(String message, Object data) {
        return new SagaResult(true, message, data);
    }

    public static SagaResult failure(String message) {
        return new SagaResult(false, message, null);
    }
}
