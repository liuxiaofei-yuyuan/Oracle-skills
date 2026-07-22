package com.oracle.skills.milvus;

import com.oracle.skills.config.MilvusConfig;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.ConnectConfig.ConnectConfigBuilder;
import io.milvus.v2.client.MilvusClientV2;

public class MilvusManager {

    private final MilvusClientV2 client;

    public MilvusManager(MilvusConfig config) {

        ConnectConfigBuilder builder =
                ConnectConfig.builder()
                        .uri(config.getUri());

        if (config.getUsername() != null
                && !config.getUsername().isEmpty()) {

            builder.token(
                    config.getUsername()
                            + ":"
                            + config.getPassword()
            );

        }

        client = new MilvusClientV2(builder.build());

    }

    public MilvusClientV2 getClient() {
        return client;
    }

}