package com.pm.searchservice.configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ELASTICSEARCH-INDEX-INIT")
public class ElasticsearchInitializer {

    private static final String PRODUCT_INDEX = "products";

    private final ElasticsearchClient elasticsearchClient;

    @PostConstruct
    public void createProductIndex() {
        try {
            // Bước 1: Check xem index đã tồn tại chưa
            boolean indexExists = elasticsearchClient.indices()
                    .exists(e -> e.index(PRODUCT_INDEX))
                    .value();

            if (!indexExists) {
                // Bước 2: Tạo index với mapping
                elasticsearchClient.indices()
                        .create(e -> e.index(PRODUCT_INDEX)
                        .mappings(m -> m
                                // id: keyword - extract match, không analyze
                                .properties("id", p -> p.keyword(k -> k))
                                // name : text - full-text search, có analyze
                                .properties("name", p -> p.text(t -> t.analyzer("standard")))
                                // description : text - full-text search, có analyze
                                .properties("description", p -> p.text(t -> t.analyzer("standard")))
                                // price : dobule - số thực, dùng cho filter/sort
                                .properties("price", p -> p.double_(d -> d))
                                // categoryId : keyword - extract match, không analyze
                                .properties("categoryId", p -> p.keyword(k -> k))
                                // categoryName : keyword - extract match, không analyze
                                .properties("categoryName", p -> p.keyword(k -> k))
                                // thumbnail : keyword - URL, không cần search
                                .properties("thumbnail", p -> p.keyword(k -> k))
                                // status: keyword - ACTIVE/INACTIVE
                                .properties("status", p -> p.keyword(k -> k))
                                // inStock : boolean - true/false
                                .properties("inStock", p -> p.boolean_(b -> b))
                                // createdAt : date - timestamp, dùng cho sort
                                .properties("createdAt", p -> p.date(d -> d))
                        ));
                log.info("Created index with mappings: {}", PRODUCT_INDEX);
            } else {
                log.info("Index exists: {}", PRODUCT_INDEX);
            }
        } catch (IOException e) {
            log.error("Failed to create index: {}", PRODUCT_INDEX, e);
            throw new RuntimeException(e);
        }
    }

}
