package com.epam.microservices.resourceservice.song;

public record SongDto(
    Long id,
    String name,
    String artist,
    String album,
    String duration,
    String year
) { }