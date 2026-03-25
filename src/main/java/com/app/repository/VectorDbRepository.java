package com.app.repository;

import static io.qdrant.client.grpc.Collections.*;

import com.app.exception.ApplicationException;
import com.app.repository.db.connection.DBConnectionUtil;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@Log4j2
public class VectorDbRepository {
    private static final int VECTOR_SIZE = 384;// for embedding model -> OLLAMA allMinilm

    public void createCollection(String collectionName) throws Exception {

        QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build());


        VectorParams vectorParams = VectorParams.newBuilder()
                .setSize(VECTOR_SIZE) // depends on your embedding model
                .setDistance(Distance.Cosine)
                .build();

        client.createCollectionAsync(collectionName, vectorParams).get();


// Check it was created
        List<String> collections = client.listCollectionsAsync().get();
        System.out.println(collections); // [articles]

// Get collection details (count, disk size, index status)
        CollectionInfo info = client.getCollectionInfoAsync(collectionName).get();
        System.out.println("Vector count: " + info.getVectorsCount());

        client.close();
    }

    public List<String> getCollections()  {

        try (QdrantClient client = DBConnectionUtil.getConnection()) {
            return client.listCollectionsAsync().get();
        }catch (Exception ex){
            throw new ApplicationException(ex.getMessage());
        }

    }
}
