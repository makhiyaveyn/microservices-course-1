package com.epam.microservices.resourceservice.resource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.Property;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.epam.microservices.resourceservice.resource.exception.ResourceBadRequestException;
import com.epam.microservices.resourceservice.resource.exception.ResourceNotFoundException;
import com.epam.microservices.resourceservice.song.SongClient;
import com.epam.microservices.resourceservice.song.SongDto;

@Service 
public class ResourceService {

    private static final String AUDIO_MPEG = "audio/mpeg";

    private final ResourceRepository repository;
    private final SongClient songClient;
    private final Tika tika = new Tika();

    public ResourceService(
        ResourceRepository repository,
        SongClient songClient
    ) {
        this.repository = repository;
        this.songClient = songClient;
    }

    @Transactional
    public long create(String contentType, byte[] data) {
        String mediaType = baseMediaType(contentType);
        checkMediaTypeIsValid(mediaType);

        String actualType = tika.detect(data); 
        checkMediaTypeIsValid(actualType);

        Metadata metadata = getMetadata(data); 
       
        String name = getMetadataField(metadata, TikaCoreProperties.TITLE);
        String artist = getMetadataField(metadata, XMPDM.ARTIST);
        String album = getMetadataField(metadata, XMPDM.ALBUM);
        String durationString = getMetadataField(metadata, XMPDM.DURATION); 
        String date = getMetadataField(metadata, XMPDM.RELEASE_DATE);

        long durationSecs; 
        try {
            durationSecs = Math.round(Double.parseDouble(durationString)); 
        } catch (NumberFormatException ex) {
            throw new ResourceBadRequestException("Invalid metadata: duration " + durationString + "should be a number");
        }
        String mmss = String.format("%02d:%02d", durationSecs / 60, durationSecs % 60);
        String year = date.substring(0, 4);

        Resource resource = repository.save(new Resource(data));
        long id = resource.getId();
        
        SongDto songDto = new SongDto(id, name, artist, album, mmss, year);

        songClient.create(songDto);

        return id;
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

        songClient.delete(ids);
        
        List<Long> existing = repository.findExistingIds(ids);
        if (existing.isEmpty()) {
            return existing;
        }
        repository.deleteAllByIdInBatch(existing);
        return existing;
    }

    private Metadata getMetadata(byte[] data) {
        Metadata metadata = new Metadata();
        try (InputStream in = new ByteArrayInputStream(data)) {
            new AutoDetectParser().parse(in, new DefaultHandler(), metadata, new ParseContext());
        } 
        catch (IOException | SAXException | TikaException ex) {
            throw new ResourceBadRequestException("Invalid MP3 file: the content could not be parsed");
        }
        return metadata;
    }

    private String getMetadataField(Metadata metadata, Property field) {
        String data = metadata.get(field);
        if (data == null) {
            throw new ResourceBadRequestException(
                    "Incomplete metadata: field " + field.getName() + " is missing");
        }
        return data;
    }

    private void checkMediaTypeIsValid(String mediaType) {
        if (!AUDIO_MPEG.equals(mediaType)) {
            throw new ResourceBadRequestException(
                    "Invalid file format: " + (mediaType.isBlank() ? "unknown" : mediaType)
                    + ". Only MP3 files are allowed");
        }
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
