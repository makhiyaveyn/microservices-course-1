package com.epam.microservices.songservice.song;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.microservices.songservice.song.exception.SongAlreadyExistsException;
import com.epam.microservices.songservice.song.exception.SongBadRequestException;
import com.epam.microservices.songservice.song.exception.SongNotFoundException;


@Service 
public class SongService {

    private static final int MAX_CSV_LENGTH_FOR_DELETE = 200;

    private final SongRepository repository;

    public SongService(SongRepository repository) {
        this.repository = repository;
    }

    @Transactional 
    public SongDto create(SongDto songDto) {
        long id = songDto.id();
        if (repository.existsById(id)) {
            throw new SongAlreadyExistsException(id);
        }
        Song song = Song.fromDto(songDto);
        repository.save(song);
        return songDto;
    }

    @Transactional(readOnly = true)
    public SongDto get(long id) {
        if (id <= 0) {
            throw new SongBadRequestException("Invalid value '" + id + "' for ID. Must be a positive integer");
        }
        var song = repository.findById(id);
        if (song.isEmpty()) {
            throw new SongNotFoundException(id);
        }
        return SongDto.fromSong(song.get());        
    }

    @Transactional 
    public List<Long> delete(String ids) {
        List<Long> idList = parseCsvIds(ids);

        List<Long> existing = repository.findAllById(idList).stream()
            .map(Song::getId)
            .toList();

        repository.deleteAllById(existing);
        return existing;
    }

    private List<Long> parseCsvIds(String ids) {
        if (ids == null || ids.isBlank()) {
            throw new SongBadRequestException("ID list must not be empty");
        }
        if (ids.length() > MAX_CSV_LENGTH_FOR_DELETE) {
            throw new SongBadRequestException(
                    "CSV string is too long: received " + ids.length()
                    + " characters, maximum allowed is " + MAX_CSV_LENGTH_FOR_DELETE);
        }
        return Arrays.stream(ids.split(",", -1))
                .map(String::trim)
                .map(this::parseId)
                .distinct()
                .toList();
    }

    private Long parseId(String part) {
        try {
            long id = Long.parseLong(part);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new SongBadRequestException("Invalid ID format: '" + part + "'. Only positive integers are allowed");
        }
    }
}
