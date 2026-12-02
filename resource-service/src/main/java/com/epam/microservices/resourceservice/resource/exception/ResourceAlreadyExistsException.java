package com.epam.microservices.resourceservice.resource.exception;

public class ResourceAlreadyExistsException extends RuntimeException {

    public ResourceAlreadyExistsException(long id) {
        super("Resource " + id + " already exists");
    }
}
