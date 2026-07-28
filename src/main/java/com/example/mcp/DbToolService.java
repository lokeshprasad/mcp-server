package com.example.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class DbToolService {

    private final JdbcTemplate jdbcTemplate;
    private final MongoTemplate mongoTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DbToolService(JdbcTemplate jdbcTemplate, MongoTemplate mongoTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.mongoTemplate = mongoTemplate;
    }

    public Object execute(Map<String, Object> arguments) {
        String dbType = Objects.toString(arguments.get("dbType"), "").trim().toLowerCase();
        if (dbType.isBlank()) {
            throw new IllegalArgumentException("dbType is required and must be either 'mongodb' or 'mysql'.");
        }

        return switch (dbType) {
            case "mysql" -> executeMySql(arguments);
            case "mongodb" -> executeMongo(arguments);
            default -> throw new IllegalArgumentException("Unsupported dbType: " + dbType);
        };
    }

    private Object executeMySql(Map<String, Object> arguments) {
        String query = Objects.toString(arguments.get("query"), "").trim();
        if (query.isBlank()) {
            throw new IllegalArgumentException("query is required for MySQL operations.");
        }

        String normalized = query.trim().toLowerCase();
        if (normalized.startsWith("select")) {
            return jdbcTemplate.queryForList(query);
        }
        int rows = jdbcTemplate.update(query);
        return Map.of("rowsAffected", rows);
    }

    private Object executeMongo(Map<String, Object> arguments) {
        String collectionName = Objects.toString(arguments.get("collection"), "").trim();
        if (collectionName.isBlank()) {
            throw new IllegalArgumentException("collection is required for MongoDB operations.");
        }

        String filterJson = Objects.toString(arguments.get("filter"), "{}");
        Document filter = parseFilter(filterJson);

        MongoCollection<Document> collection = mongoTemplate.getCollection(collectionName);
        List<Document> documents = new ArrayList<>();
        collection.find(filter).into(documents);
        return documents;
    }

    private Document parseFilter(String filterJson) {
        try {
            if (filterJson.isBlank()) {
                return new Document();
            }
            return Document.parse(filterJson);
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Invalid MongoDB filter JSON: " + ex.getMessage(), ex);
        }
    }
}
