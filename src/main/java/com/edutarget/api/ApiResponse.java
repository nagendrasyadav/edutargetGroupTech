package com.edutarget.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class ApiResponse {
    private String status; // SUCCESS or FAILURE
    private int httpStatus;
    private String message;
    private Object data;
}
