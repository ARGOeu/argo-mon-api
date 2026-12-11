package org.grnet.status.dtos.recomputation.definitions;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CustomInstantDeserializer extends JsonDeserializer<Instant> {

    private static final DateTimeFormatter LEGACY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Instant deserialize(JsonParser parser, DeserializationContext context)
            throws IOException {

        String value = parser.getText();

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            // ISO-8601 format, e.g. 2026-04-07T12:00:31Z
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            // Legacy format, e.g. 2016-03-17 17:03:55
            LocalDateTime dateTime = LocalDateTime.parse(value, LEGACY_FORMATTER);
            return dateTime.toInstant(ZoneOffset.UTC);
        }
    }
}
