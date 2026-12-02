package com.epam.microservices.songservice.song.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// @ResponseStatus (HttpStatus.BAD_REQUEST)
public class SongBadRequestException extends RuntimeException { 

    public SongBadRequestException(String cause) {
        super(cause);
    }
}
