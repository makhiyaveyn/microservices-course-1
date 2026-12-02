package com.epam.microservices.resourceservice.resource.exception;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"errorMessage", "details", "errorCode"})
public record ApiError(String errorMessage, Map<String, String> details, String errorCode) {

    public static ApiError of(String message, int status) {
        return new ApiError(message, null, String.valueOf(status));
    }

    public static ApiError validation(Map<String, String> details) {
        return new ApiError("Validation error", details, "400");
    }
}
