package ru.skillbox.socialnetwork.account.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CustomLocalDateDeserializer extends JsonDeserializer<LocalDate> {

    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ISO_LOCAL_DATE
    };

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateString = p.getValueAsString();

        if (dateString == null || dateString.trim().isEmpty() || "none".equalsIgnoreCase(dateString)) {
            return null;
        }

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {

                if (formatter == DateTimeFormatter.ISO_LOCAL_DATE_TIME) {
                    return LocalDate.parse(dateString, DateTimeFormatter.ISO_DATE_TIME);
                }
                return LocalDate.parse(dateString, formatter);
            } catch (DateTimeParseException e) {
            }
        }

        return null;
    }
}