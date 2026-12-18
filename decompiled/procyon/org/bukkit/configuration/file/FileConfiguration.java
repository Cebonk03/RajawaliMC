// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.MemoryConfigurationOptions;
import java.io.BufferedReader;
import org.bukkit.configuration.InvalidConfigurationException;
import java.io.FileNotFoundException;
import java.io.Reader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Writer;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.io.FileOutputStream;
import com.google.common.io.Files;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.io.File;
import org.jetbrains.annotations.Nullable;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.MemoryConfiguration;

public abstract class FileConfiguration extends MemoryConfiguration
{
    public FileConfiguration() {
    }
    
    public FileConfiguration(@Nullable final Configuration defaults) {
        super(defaults);
    }
    
    public void save(@NotNull final File file) throws IOException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        Files.createParentDirs(file);
        final String data = this.saveToString();
        final Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        try {
            writer.write(data);
        }
        finally {
            writer.close();
        }
    }
    
    public void save(@NotNull final String file) throws IOException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        this.save(new File(file));
    }
    
    @NotNull
    public abstract String saveToString();
    
    public void load(@NotNull final File file) throws FileNotFoundException, IOException, InvalidConfigurationException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        final FileInputStream stream = new FileInputStream(file);
        this.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }
    
    public void load(@NotNull final Reader reader) throws IOException, InvalidConfigurationException {
        final BufferedReader input = (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader));
        final StringBuilder builder = new StringBuilder();
        try {
            String line;
            while ((line = input.readLine()) != null) {
                builder.append(line);
                builder.append('\n');
            }
        }
        finally {
            input.close();
        }
        this.loadFromString(builder.toString());
    }
    
    public void load(@NotNull final String file) throws FileNotFoundException, IOException, InvalidConfigurationException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        this.load(new File(file));
    }
    
    public abstract void loadFromString(@NotNull final String p0) throws InvalidConfigurationException;
    
    @Deprecated(since = "1.18.1")
    @NotNull
    protected String buildHeader() {
        return "";
    }
    
    @NotNull
    @Override
    public FileConfigurationOptions options() {
        if (this.options == null) {
            this.options = new FileConfigurationOptions(this);
        }
        return (FileConfigurationOptions)this.options;
    }
}
