// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import org.apache.commons.lang3.StringUtils;
import java.io.FileNotFoundException;
import com.google.common.collect.Lists;
import java.util.List;
import java.io.IOException;

public class ChainedJsonException extends IOException
{
    private final List<Entry> entries;
    private final String message;
    
    public ChainedJsonException(final String message) {
        (this.entries = (List<Entry>)Lists.newArrayList()).add(new Entry());
        this.message = message;
    }
    
    public ChainedJsonException(final String message, final Throwable cause) {
        super(cause);
        (this.entries = (List<Entry>)Lists.newArrayList()).add(new Entry());
        this.message = message;
    }
    
    public void prependJsonKey(final String key) {
        this.entries.get(0).addJsonKey(key);
    }
    
    public void setFilenameAndFlush(final String filename) {
        this.entries.get(0).filename = filename;
        this.entries.add(0, new Entry());
    }
    
    @Override
    public String getMessage() {
        return "Invalid " + String.valueOf(this.entries.get(this.entries.size() - 1)) + ": " + this.message;
    }
    
    public static ChainedJsonException forException(final Exception exception) {
        if (exception instanceof final ChainedJsonException ex) {
            return ex;
        }
        String message = exception.getMessage();
        if (exception instanceof FileNotFoundException) {
            message = "File not found";
        }
        return new ChainedJsonException(message, exception);
    }
    
    public static class Entry
    {
        String filename;
        private final List<String> jsonKeys;
        
        Entry() {
            this.jsonKeys = (List<String>)Lists.newArrayList();
        }
        
        void addJsonKey(final String key) {
            this.jsonKeys.add(0, key);
        }
        
        public String getFilename() {
            return this.filename;
        }
        
        public String getJsonKeys() {
            return StringUtils.join(this.jsonKeys, "->");
        }
        
        @Override
        public String toString() {
            if (this.filename != null) {
                return this.jsonKeys.isEmpty() ? this.filename : (this.filename + " " + this.getJsonKeys());
            }
            return this.jsonKeys.isEmpty() ? "(Unknown file)" : ("(Unknown file) " + this.getJsonKeys());
        }
    }
}
