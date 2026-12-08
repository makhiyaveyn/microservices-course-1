package com.epam.microservices.resourceservice.song;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component 
public class SongClient {
    private final RestClient client;

    public SongClient(RestClient songRestClient) {
        this.client = songRestClient;
    }

    public void create(@NonNull SongDto song) {
        client.post().uri("/songs")
            .contentType(MediaType.APPLICATION_JSON)
            .body(song)
            .retrieve()
            .toBodilessEntity();
    }

    public void delete(List<Long> ids) {
        if (ids.isEmpty()) return;
        String csv = ids.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));

        client.delete()
            .uri(u -> 
                u.path("/songs").queryParam("id", csv).build())
            .retrieve()
            .toBodilessEntity();
    }
}
