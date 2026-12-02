package com.epam.microservices.songservice.song;

import org.springframework.lang.NonNull;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "song")
public class Song {

    @Id 
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 100, nullable = false)
    private String artist;
    
    @Column(length = 100, nullable = false)
    private String album;
    
    @Column(length = 5, nullable = false)
    private String duration;

    @Column(nullable = false)
    private int year;

    protected Song() { }

    @NonNull 
    public static Song create(Long id, String name, String artist, String album, String duration, int year) {
        Song song = new Song();
        song.id = id;
        song.name = name;
        song.artist = artist;
        song.album = album;
        song.duration = duration;
        song.year = year;
        return song;
    }

    @NonNull 
    public static Song fromDto(SongDto dto) {
        return Song.create(
            dto.id(), dto.name(), dto.artist(), dto.album(), dto.duration(), Integer.parseInt(dto.year())
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getArtist() {
        return artist;
    }

    public String getAlbum() {
        return album;
    }

    public String getDuration() {
        return duration;
    }

    public int getYear() {
        return year;
    }
}
