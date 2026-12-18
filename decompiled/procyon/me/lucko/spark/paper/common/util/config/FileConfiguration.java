// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonPrimitive;
import java.io.BufferedWriter;
import com.google.gson.JsonElement;
import java.nio.file.OpenOption;
import java.nio.file.attribute.FileAttribute;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import com.google.gson.Gson;

public class FileConfiguration implements Configuration
{
    private static final Gson GSON;
    private final Path file;
    private JsonObject root;
    
    public FileConfiguration(final Path file) {
        this.file = file;
        this.load();
    }
    
    @Override
    public void load() {
        JsonObject root = null;
        if (Files.exists(this.file, new LinkOption[0])) {
            try (final BufferedReader reader = Files.newBufferedReader(this.file, StandardCharsets.UTF_8)) {
                root = FileConfiguration.GSON.fromJson(reader, JsonObject.class);
            }
            catch (final IOException e) {
                e.printStackTrace();
            }
        }
        if (root == null) {
            root = new JsonObject();
            root.addProperty("_header", "spark configuration file - https://spark.lucko.me/docs/Configuration");
        }
        this.root = root;
    }
    
    @Override
    public void save() {
        try {
            Files.createDirectories(this.file.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException ex) {}
        try (final BufferedWriter writer = Files.newBufferedWriter(this.file, StandardCharsets.UTF_8, new OpenOption[0])) {
            FileConfiguration.GSON.toJson(this.root, writer);
        }
        catch (final IOException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public String getString(final String path, final String def) {
        final JsonElement el = this.root.get(path);
        if (el == null || !el.isJsonPrimitive()) {
            return def;
        }
        return el.getAsJsonPrimitive().getAsString();
    }
    
    @Override
    public boolean getBoolean(final String path, final boolean def) {
        final JsonElement el = this.root.get(path);
        if (el == null || !el.isJsonPrimitive()) {
            return def;
        }
        final JsonPrimitive val = el.getAsJsonPrimitive();
        return val.isBoolean() ? val.getAsBoolean() : def;
    }
    
    @Override
    public int getInteger(final String path, final int def) {
        final JsonElement el = this.root.get(path);
        if (el == null || !el.isJsonPrimitive()) {
            return def;
        }
        final JsonPrimitive val = el.getAsJsonPrimitive();
        return val.isNumber() ? val.getAsInt() : def;
    }
    
    @Override
    public List<String> getStringList(final String path) {
        final JsonElement el = this.root.get(path);
        if (el == null || !el.isJsonArray()) {
            return Collections.emptyList();
        }
        final List<String> list = new ArrayList<String>();
        for (final JsonElement child : el.getAsJsonArray()) {
            if (child.isJsonPrimitive()) {
                list.add(child.getAsJsonPrimitive().getAsString());
            }
        }
        return list;
    }
    
    @Override
    public void setString(final String path, final String value) {
        this.root.add(path, new JsonPrimitive(value));
    }
    
    @Override
    public void setBoolean(final String path, final boolean value) {
        this.root.add(path, new JsonPrimitive(value));
    }
    
    @Override
    public void setInteger(final String path, final int value) {
        this.root.add(path, new JsonPrimitive(value));
    }
    
    @Override
    public void setStringList(final String path, final List<String> value) {
        final JsonArray array = new JsonArray();
        for (final String str : value) {
            array.add(str);
        }
        this.root.add(path, array);
    }
    
    @Override
    public boolean contains(final String path) {
        return this.root.has(path);
    }
    
    @Override
    public void remove(final String path) {
        this.root.remove(path);
    }
    
    static {
        GSON = new GsonBuilder().setPrettyPrinting().create();
    }
}
