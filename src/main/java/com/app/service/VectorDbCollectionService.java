package com.app.service;

import com.app.dto.CreateCollectionRequestDto;
import com.app.repository.VectorDbRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class VectorDbCollectionService {
    private final VectorDbRepository vectorDbRepository;

    public String createCollection(CreateCollectionRequestDto request){
        try {
            vectorDbRepository.createCollection(request.collectionName());
        }catch (Exception ex){
            log.error("Error creating collection", ex);
            return ex.getMessage();
        }
        return "created";
    }

public List<String> getAllCollections(){
    List<String> collections=  vectorDbRepository.getCollections();
    log.info("all Collection list {}", collections);
    return  collections;
}
}
