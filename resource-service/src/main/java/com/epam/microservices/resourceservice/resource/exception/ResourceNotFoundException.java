package com.epam.microservices.resourceservice.resource.exception;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(long id) {
        super("Resource with ID=" + id + " not found");
    }
}
