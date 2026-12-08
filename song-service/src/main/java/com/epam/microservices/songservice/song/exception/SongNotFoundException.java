package com.epam.microservices.songservice.song.exception;

public class SongNotFoundException extends RuntimeException {

    public SongNotFoundException(Long id) {
        super("Song metadata for ID=" + id + " not found");
    }
}
