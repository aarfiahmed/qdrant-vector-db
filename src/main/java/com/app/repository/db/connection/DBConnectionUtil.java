package com.app.repository.db.connection;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DBConnectionUtil {

    public QdrantClient getConnection() {

        return new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build());
    }
}
