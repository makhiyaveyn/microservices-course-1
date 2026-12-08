package com.epam.microservices.songservice.song.exception;

public class SongAlreadyExistsException extends RuntimeException {

    public SongAlreadyExistsException(Long id) {
        super("Metadata for resource ID=" + id + " already exists");
    }
}
