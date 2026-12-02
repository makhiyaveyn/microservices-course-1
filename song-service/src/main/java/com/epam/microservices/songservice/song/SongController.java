package com.epam.microservices.songservice.song;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RequestMapping("/songs")
@RestController()
public class SongController {

    private final SongService service;

    public SongController(SongService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody SongDto songDto) {
        SongDto created = service.create(songDto);
        return ResponseEntity.ok(Map.of("id", created.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDto> get(@PathVariable long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, List<Long>>> delete(@RequestParam("id") String ids) {
        return ResponseEntity.ok(Map.of("ids", service.delete(ids)));
    }
}
