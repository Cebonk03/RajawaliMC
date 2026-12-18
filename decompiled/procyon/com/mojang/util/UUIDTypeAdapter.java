// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.util;

import com.google.gson.stream.JsonReader;
import java.io.IOException;
import com.google.gson.stream.JsonWriter;
import java.util.UUID;
import com.google.gson.TypeAdapter;

public class UUIDTypeAdapter extends TypeAdapter<UUID>
{
    @Override
    public void write(final JsonWriter out, final UUID value) throws IOException {
        out.value(UndashedUuid.toString(value));
    }
    
    @Override
    public UUID read(final JsonReader in) throws IOException {
        return UndashedUuid.fromStringLenient(in.nextString());
    }
}
