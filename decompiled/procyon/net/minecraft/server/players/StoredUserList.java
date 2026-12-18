// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.io.BufferedReader;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import java.io.Reader;
import java.io.BufferedWriter;
import java.util.stream.Stream;
import io.papermc.paper.util.MCUtil;
import com.google.gson.JsonElement;
import java.io.Writer;
import com.google.common.io.Files;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import net.minecraft.util.Util;
import com.google.gson.JsonArray;
import java.util.Collection;
import com.google.gson.JsonObject;
import java.util.Objects;
import java.io.IOException;
import com.google.common.collect.Maps;
import net.minecraft.server.notifications.NotificationService;
import java.util.Map;
import java.io.File;
import com.google.gson.Gson;
import org.slf4j.Logger;

public abstract class StoredUserList<K, V extends StoredUserEntry<K>>
{
    private static final Logger LOGGER;
    private static final Gson GSON;
    private final File file;
    private final Map<String, V> map;
    protected final NotificationService notificationService;
    
    public StoredUserList(final File file, final NotificationService notificationService) {
        this.map = (Map<String, V>)Maps.newConcurrentMap();
        this.file = file;
        this.notificationService = notificationService;
    }
    
    public File getFile() {
        return this.file;
    }
    
    public boolean add(final V entry) {
        final String keyForUser = this.getKeyForUser(entry.getUser());
        final V storedUserEntry = this.map.get(keyForUser);
        if (entry.equals(storedUserEntry)) {
            return false;
        }
        this.map.put(keyForUser, entry);
        try {
            this.save();
        }
        catch (final IOException var5) {
            StoredUserList.LOGGER.warn("Could not save the list after adding a user.", var5);
        }
        return true;
    }
    
    public V get(final K user) {
        return this.map.computeIfPresent(this.getKeyForUser(user), (key, value) -> value.hasExpired() ? null : value);
    }
    
    public boolean remove(final K user) {
        final V storedUserEntry = this.map.remove(this.getKeyForUser(user));
        if (storedUserEntry == null) {
            return false;
        }
        try {
            this.save();
        }
        catch (final IOException var4) {
            StoredUserList.LOGGER.warn("Could not save the list after removing a user.", var4);
        }
        return true;
    }
    
    public boolean remove(final StoredUserEntry<K> entry) {
        return this.remove(Objects.requireNonNull(entry.getUser()));
    }
    
    public void clear() {
        this.map.clear();
        try {
            this.save();
        }
        catch (final IOException var2) {
            StoredUserList.LOGGER.warn("Could not save the list after removing a user.", var2);
        }
    }
    
    public String[] getUserList() {
        return this.map.keySet().toArray(new String[0]);
    }
    
    public boolean isEmpty() {
        return this.map.isEmpty();
    }
    
    protected String getKeyForUser(final K user) {
        return user.toString();
    }
    
    protected boolean contains(final K entry) {
        this.removeExpired();
        return this.map.containsKey(this.getKeyForUser(entry));
    }
    
    private void removeExpired() {
        this.map.values().removeIf(StoredUserEntry::hasExpired);
    }
    
    protected abstract StoredUserEntry<K> createEntry(final JsonObject p0);
    
    public Collection<V> getEntries() {
        return this.map.values();
    }
    
    public void save() throws IOException {
        MCUtil.scheduleAsyncTask(() -> {
            this.removeExpired();
            final JsonArray jsonArray = new JsonArray();
            this.map.values().stream().map(storedEntry -> {
                final JsonObject object = new JsonObject();
                Objects.requireNonNull(storedEntry);
                return (JsonObject)Util.make(object, storedEntry::serialize);
            });
            final JsonArray obj;
            Objects.requireNonNull(obj);
            final Stream<Object> stream;
            stream.forEach((Consumer<? super Object>)obj::add);
            try (final BufferedWriter writer = Files.newWriter(this.file, StandardCharsets.UTF_8)) {
                StoredUserList.GSON.toJson(jsonArray, StoredUserList.GSON.newJsonWriter(writer));
            }
            catch (final Exception e) {
                StoredUserList.LOGGER.warn("Failed to async save " + String.valueOf(this.file), (Throwable)e);
            }
        });
    }
    
    public void load() throws IOException {
        if (this.file.exists()) {
            try (final BufferedReader reader = Files.newReader(this.file, StandardCharsets.UTF_8)) {
                this.map.clear();
                final JsonArray jsonArray = StoredUserList.GSON.fromJson(reader, JsonArray.class);
                if (jsonArray == null) {
                    if (reader != null) {
                        reader.close();
                    }
                    return;
                }
                for (final JsonElement jsonElement : jsonArray) {
                    final JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "entry");
                    final StoredUserEntry<K> storedUserEntry = this.createEntry(jsonObject);
                    if (storedUserEntry.getUser() != null) {
                        this.map.put(this.getKeyForUser(storedUserEntry.getUser()), (V)storedUserEntry);
                    }
                }
            }
            catch (final JsonParseException | NullPointerException ex) {
                final File backup = new File(String.valueOf(this.file) + ".backup");
                StoredUserList.LOGGER.warn("Unable to read file {}, backing it up to {} and creating new copy.", this.file, backup, ex);
                this.file.renameTo(backup);
                this.file.delete();
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        GSON = new GsonBuilder().setPrettyPrinting().create();
    }
}
