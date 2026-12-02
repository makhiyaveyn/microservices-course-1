package com.epam.microservices.resourceservice.resource;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "resource")
public class Resource {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "data", nullable = false)
    private byte[] data;

    protected  Resource() {
    }

    public Resource(byte[] data) {
        this.data = data;
    }


    public long getId() {
        return id;
    }

    public byte[] getData() {
        return data;
    }

    
}
