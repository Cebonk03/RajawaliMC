// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.FileOutputStream;
import com.google.gson.internal.Streams;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.io.StringWriter;
import java.io.File;
import com.google.gson.JsonElement;

public final class JsonUtil
{
    public static void writeJson(final JsonElement element, final File file) throws IOException {
        final StringWriter stringWriter = new StringWriter();
        final JsonWriter jsonWriter = new JsonWriter(stringWriter);
        jsonWriter.setIndent(" ");
        jsonWriter.setLenient(false);
        Streams.write(element, jsonWriter);
        final String jsonString = stringWriter.toString();
        final File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        file.createNewFile();
        try (final PrintStream out = new PrintStream(new FileOutputStream(file), false, StandardCharsets.UTF_8)) {
            out.print(jsonString);
        }
    }
}
