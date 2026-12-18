// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.util;

import java.time.format.DateTimeParseException;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.time.temporal.TemporalAccessor;
import com.google.gson.stream.JsonWriter;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import com.google.gson.TypeAdapter;

public class InstantTypeAdapter extends TypeAdapter<Instant>
{
    private static final DateTimeFormatter FORMATTER;
    
    @Override
    public void write(final JsonWriter out, final Instant value) throws IOException {
        out.value(InstantTypeAdapter.FORMATTER.format(value));
    }
    
    @Override
    public Instant read(final JsonReader in) throws IOException {
        try {
            return Instant.from(InstantTypeAdapter.FORMATTER.parse(in.nextString()));
        }
        catch (final DateTimeParseException e) {
            throw new JsonParseException("Malformed ISO instant format");
        }
    }
    
    static {
        FORMATTER = DateTimeFormatter.ISO_INSTANT;
    }
}
