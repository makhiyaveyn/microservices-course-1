package com.epam.microservices.resourceservice.resource.exception;

public class ResourceBadRequestException extends RuntimeException {

    public ResourceBadRequestException(String message) {
        super(message);
    }

}
