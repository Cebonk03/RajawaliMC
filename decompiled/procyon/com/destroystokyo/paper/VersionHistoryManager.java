// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import java.util.Objects;
import com.google.common.base.MoreObjects;
import javax.annotation.Nullable;
import java.io.BufferedWriter;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import javax.annotation.Nonnull;
import java.io.BufferedReader;
import java.nio.file.Path;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.logging.Level;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import org.bukkit.Bukkit;
import java.util.logging.Logger;
import com.google.gson.Gson;

public enum VersionHistoryManager
{
    INSTANCE;
    
    private final Gson gson;
    private final Logger logger;
    private VersionData currentData;
    
    private VersionHistoryManager() {
        this.gson = new Gson();
        this.logger = Bukkit.getLogger();
        this.currentData = null;
        final Path path = Paths.get("version_history.json", new String[0]);
        if (Files.exists(path, new LinkOption[0])) {
            if (!Files.isRegularFile(path, new LinkOption[0])) {
                if (Files.isDirectory(path, new LinkOption[0])) {
                    this.logger.severe(String.valueOf(path) + " is a directory, cannot be used for version history");
                }
                else {
                    this.logger.severe(String.valueOf(path) + " is not a regular file, cannot be used for version history");
                }
                return;
            }
            try (final BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                this.currentData = this.gson.fromJson(reader, VersionData.class);
            }
            catch (final IOException e) {
                this.logger.log(Level.SEVERE, "Failed to read version history file '" + String.valueOf(path), (Throwable)e);
                return;
            }
            catch (final JsonSyntaxException e2) {
                this.logger.log(Level.SEVERE, "Invalid json syntax for file '" + String.valueOf(path), (Throwable)e2);
                return;
            }
            final String version = Bukkit.getVersion();
            if (version == null) {
                this.logger.severe("Failed to retrieve current version");
                return;
            }
            if (this.currentData == null) {
                (this.currentData = new VersionData()).setCurrentVersion(version);
                this.writeFile(path);
                return;
            }
            if (!version.equals(this.currentData.getCurrentVersion())) {
                this.currentData.setOldVersion(this.currentData.getCurrentVersion());
                this.currentData.setCurrentVersion(version);
                this.writeFile(path);
            }
        }
        else {
            (this.currentData = new VersionData()).setCurrentVersion(Bukkit.getVersion());
            this.writeFile(path);
        }
    }
    
    private void writeFile(@Nonnull final Path path) {
        try (final BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            this.gson.toJson(this.currentData, writer);
        }
        catch (final IOException e) {
            this.logger.log(Level.SEVERE, "Failed to write to version history file", e);
        }
    }
    
    @Nullable
    public VersionData getVersionData() {
        return this.currentData;
    }
    
    public static class VersionData
    {
        private String oldVersion;
        private String currentVersion;
        
        @Nullable
        public String getOldVersion() {
            return this.oldVersion;
        }
        
        public void setOldVersion(@Nullable final String oldVersion) {
            this.oldVersion = oldVersion;
        }
        
        @Nullable
        public String getCurrentVersion() {
            return this.currentVersion;
        }
        
        public void setCurrentVersion(@Nullable final String currentVersion) {
            this.currentVersion = currentVersion;
        }
        
        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this).add("oldVersion", (Object)this.oldVersion).add("currentVersion", (Object)this.currentVersion).toString();
        }
        
        @Override
        public boolean equals(@Nullable final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final VersionData versionData = (VersionData)o;
            return Objects.equals(this.oldVersion, versionData.oldVersion) && Objects.equals(this.currentVersion, versionData.currentVersion);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.oldVersion, this.currentVersion);
        }
    }
}
