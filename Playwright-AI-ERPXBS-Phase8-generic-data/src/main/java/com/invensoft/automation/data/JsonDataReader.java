package com.invensoft.automation.data;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.invensoft.automation.exceptions.TestDataException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * The one JSON reader for every module. It knows nothing about login, contracts or any other module:
 * callers pass the file and the Java type they want.
 */
public final class JsonDataReader {

    /**
     * Thread-safe once configured. Strict on purpose: unknown fields and junk after the JSON fail loudly, so a typo
     * in a test data file is caught at once. Enum values are matched without regard to case.
     */
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .build();

    private JsonDataReader() {
    }

    /** Reads one JSON value of a simple type. */
    public static <T> T read(String classpathResource, Class<T> type) {
        return read(classpathResource, MAPPER.getTypeFactory().constructType(type));
    }

    /** Reads one JSON value of a generic type, for example new TypeReference&lt;Map&lt;String, Foo&gt;&gt;() {}. */
    public static <T> T read(String classpathResource, TypeReference<T> type) {
        return read(classpathResource, MAPPER.getTypeFactory().constructType(type));
    }

    /** Reads a JSON array whose elements are all of the given type. */
    public static <T> List<T> readList(String classpathResource, Class<T> elementType) {
        return read(classpathResource, MAPPER.getTypeFactory().constructCollectionType(List.class, elementType));
    }

    private static <T> T read(String classpathResource, JavaType type) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(classpathResource)) {
            if (in == null) {
                throw new TestDataException("Test data file not found on classpath: " + classpathResource);
            }
            return MAPPER.readValue(in, type);
        } catch (JsonProcessingException e) {
            throw new TestDataException("Invalid test data in '" + classpathResource + "' at " + where(e)
                    + ": " + e.getOriginalMessage() + fieldPath(e), e);
        } catch (IOException e) {
            throw new TestDataException("Cannot read test data '" + classpathResource + "': " + e.getMessage(), e);
        }
    }

    private static String where(JsonProcessingException e) {
        JsonLocation location = e.getLocation();
        if (location == null || location.getLineNr() < 0) {
            return "unknown position";
        }
        return "line " + location.getLineNr() + ", column " + location.getColumnNr();
    }

    private static String fieldPath(JsonProcessingException e) {
        if (e instanceof JsonMappingException mapping && !mapping.getPath().isEmpty()) {
            return " (field path: " + mapping.getPathReference() + ")";
        }
        return "";
    }
}
