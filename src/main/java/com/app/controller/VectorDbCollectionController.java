package com.app.controller;

import com.app.dto.CreateCollectionRequestDto;
import com.app.service.VectorDbCollectionService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Log4j2
@RequestMapping("/collections")
public class VectorDbCollectionController {

    private final VectorDbCollectionService vectorDbCollectionService;

    @Autowired
    public VectorDbCollectionController(VectorDbCollectionService vectorDbCollectionService) {
        this.vectorDbCollectionService = vectorDbCollectionService;
    }


    @PostMapping
    public Map<String, String> createCollection(@RequestBody CreateCollectionRequestDto collectionName) {
        log.info("Received request to create collection");
        return Map.of("status", vectorDbCollectionService.createCollection(collectionName));
    }


    @GetMapping
    public List<String> getCollections() {
        log.info("received request to get all the collection names");
        return vectorDbCollectionService.getAllCollections();

    }
}
