/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.util;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class InstantTypeAdapter
extends TypeAdapter<Instant> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_INSTANT;
    private static transient /* synthetic */ String jtIDPBtYVh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void write(JsonWriter out, Instant value) throws IOException {
        out.value(FORMATTER.format(value));
    }

    @Override
    public Instant read(JsonReader in) throws IOException {
        try {
            return Instant.from(FORMATTER.parse(in.nextString()));
        }
        catch (DateTimeParseException e) {
            throw new JsonParseException("Malformed ISO instant format");
        }
    }
}

