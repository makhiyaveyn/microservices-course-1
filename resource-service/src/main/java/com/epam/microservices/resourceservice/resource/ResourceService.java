package com.epam.microservices.resourceservice.resource;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.microservices.resourceservice.resource.exception.ResourceBadRequestException;
import com.epam.microservices.resourceservice.resource.exception.ResourceNotFoundException;

@Service 
public class ResourceService {

    private static final String AUDIO_MPEG = "audio/mpeg";

    private final ResourceRepository repository;

    public ResourceService(ResourceRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public long create(String contentType, byte[] data) {
        String mediaType = baseMediaType(contentType);
        if (!AUDIO_MPEG.equals(mediaType)) {
            throw new ResourceBadRequestException(
                    "Invalid file format: " + (mediaType.isEmpty() ? "unknown" : mediaType)
                    + ". Only MP3 files are allowed");
        }

        Resource resource = repository.save(new Resource(data));
        return resource.getId();
    }

    @Transactional(readOnly = true)
    public ResourceDTO get(long id) {
        if (id <= 0) {
            throw new ResourceBadRequestException("Invalid value '" + id + "' for ID. Must be a positive integer");
        }
        var resource = repository.findById(id);
        if (resource.isEmpty()) {
            throw new ResourceNotFoundException(id);
        }
        return new ResourceDTO(id, resource.get().getData());
    }

    @Transactional 
    public List<Long> delete(String rawIds) {
        List<Long> ids = parseIds(rawIds);
        
        List<Long> existing = repository.findExistingIds(ids);
        if (existing.isEmpty()) {
            return existing;
        }
        repository.deleteAllByIdInBatch(existing);
        return existing;
    }

    // Strips parameters such as "; charset=..." and lower-cases the type
    private static String baseMediaType(String contentType) {
        if (contentType == null) {
            return "";
        }
        return contentType.split(";")[0].trim().toLowerCase();
    }

    private List<Long> parseIds(String rawIds) {
        if (rawIds == null || rawIds.isBlank()) {
            throw new ResourceBadRequestException("ID list must not be empty");
        }
        if (rawIds.length() > 200) {
            throw new ResourceBadRequestException("CSV string is too long: received " + rawIds.length() + " characters, maximum allowed is 200");
        }
        return Arrays.stream(rawIds.split(",", -1))
            .map(this::parse).toList();
    }

    private Long parse(String rawId) {
        try {
            long id = Long.parseLong(rawId.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new ResourceBadRequestException("Invalid ID format: '" + rawId.trim() + "'. Only positive integers are allowed");
        }
    }
}
