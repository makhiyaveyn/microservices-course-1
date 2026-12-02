package com.epam.microservices.resourceservice.resource;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    // Selects only IDs so the binary data is not loaded just to delete
    @Query("select r.id from Resource r where r.id in :ids")
    List<Long> findExistingIds(@Param("ids") Collection<Long> ids);
}
