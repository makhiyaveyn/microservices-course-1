package com.epam.microservices.songservice.song.exception;

public class SongBadRequestException extends RuntimeException { 

    public SongBadRequestException(String cause) {
        super(cause);
    }
}
