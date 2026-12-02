package com.epam.microservices.resourceservice.resource;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ResourceDTO(
    @Positive(message = "ID must be a positive integer")
    long id,
    
    @NotNull(message = "Resource is required") 
    @NotEmpty(message = "Resource should not be empty")
    byte[] data
) { }
