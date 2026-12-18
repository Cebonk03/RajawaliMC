// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.activitylog;

import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.Reader;
import java.nio.file.LinkOption;
import java.io.BufferedWriter;
import java.util.Iterator;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import java.util.Collection;
import java.util.List;
import java.util.LinkedList;
import java.nio.file.Path;
import com.google.gson.JsonParser;
import com.google.gson.Gson;

public class ActivityLog
{
    private static final Gson GSON;
    private static final JsonParser PARSER;
    private final Path file;
    private final LinkedList<Activity> log;
    private final Object[] mutex;
    
    public ActivityLog(final Path file) {
        this.log = new LinkedList<Activity>();
        this.mutex = new Object[0];
        this.file = file;
    }
    
    public void addToLog(final Activity activity) {
        synchronized (this.mutex) {
            this.log.addFirst(activity);
        }
        this.save();
    }
    
    public List<Activity> getLog() {
        synchronized (this.mutex) {
            return new LinkedList<Activity>(this.log);
        }
    }
    
    public void save() {
        final JsonArray array = new JsonArray();
        synchronized (this.mutex) {
            for (final Activity activity : this.log) {
                if (!activity.shouldExpire()) {
                    array.add(activity.serialize());
                }
            }
        }
        try {
            Files.createDirectories(this.file.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException ex) {}
        try (final BufferedWriter writer = Files.newBufferedWriter(this.file, StandardCharsets.UTF_8, new OpenOption[0])) {
            ActivityLog.GSON.toJson(array, writer);
        }
        catch (final IOException e) {
            e.printStackTrace();
        }
    }
    
    public void load() {
        if (!Files.exists(this.file, new LinkOption[0])) {
            synchronized (this.mutex) {
                this.log.clear();
                return;
            }
        }
        JsonArray array;
        try (final BufferedReader reader = Files.newBufferedReader(this.file, StandardCharsets.UTF_8)) {
            array = ActivityLog.PARSER.parse(reader).getAsJsonArray();
        }
        catch (final IOException | IllegalStateException e) {
            e.printStackTrace();
            return;
        }
        boolean save = false;
        synchronized (this.mutex) {
            this.log.clear();
            for (final JsonElement element : array) {
                try {
                    final Activity activity = Activity.deserialize(element);
                    if (activity.shouldExpire()) {
                        save = true;
                    }
                    else {
                        this.log.add(activity);
                    }
                }
                catch (final Exception e2) {
                    e2.printStackTrace();
                }
            }
        }
        if (save) {
            try {
                this.save();
            }
            catch (final Exception ex) {}
        }
    }
    
    static {
        GSON = new GsonBuilder().setPrettyPrinting().create();
        PARSER = new JsonParser();
    }
}
