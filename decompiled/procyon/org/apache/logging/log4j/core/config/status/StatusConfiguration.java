// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.status;

import org.apache.logging.log4j.status.StatusConsoleListener;
import java.io.File;
import java.net.URI;
import java.io.OutputStream;
import java.io.FileOutputStream;
import org.apache.logging.log4j.core.util.FileUtils;
import org.apache.logging.log4j.core.util.NetUtils;
import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.util.concurrent.locks.ReentrantLock;
import org.apache.logging.log4j.Level;
import edu.umd.cs.findbugs.annotations.Nullable;
import java.io.PrintStream;
import java.util.concurrent.locks.Lock;
import org.apache.logging.log4j.status.StatusLogger;

public class StatusConfiguration
{
    private static final StatusLogger LOGGER;
    private final Lock lock;
    private volatile boolean initialized;
    @Nullable
    private PrintStream output;
    @Nullable
    private Level level;
    
    public StatusConfiguration() {
        this.lock = new ReentrantLock();
    }
    
    @Deprecated
    public void error(final String message) {
        StatusConfiguration.LOGGER.error(message);
    }
    
    public StatusConfiguration withDestination(@Nullable final String destination) {
        try {
            this.output = parseStreamName(destination);
        }
        catch (final URISyntaxException error) {
            StatusConfiguration.LOGGER.error("Could not parse provided URI: {}", destination, error);
        }
        catch (final FileNotFoundException error2) {
            StatusConfiguration.LOGGER.error("File could not be found: {}", destination, error2);
        }
        return this;
    }
    
    @Nullable
    private static PrintStream parseStreamName(@Nullable final String name) throws URISyntaxException, FileNotFoundException {
        if (name != null) {
            if (name.equalsIgnoreCase("out")) {
                return System.out;
            }
            if (name.equalsIgnoreCase("err")) {
                return System.err;
            }
            final URI destUri = NetUtils.toURI(name);
            final File output = FileUtils.fileFromUri(destUri);
            if (output != null) {
                final FileOutputStream fos = new FileOutputStream(output);
                return new PrintStream(fos, true);
            }
        }
        return null;
    }
    
    public StatusConfiguration withStatus(@Nullable final String level) {
        this.level = Level.toLevel(level, null);
        if (this.level == null) {
            StatusConfiguration.LOGGER.error("Invalid status level: {}", level);
        }
        return this;
    }
    
    public StatusConfiguration withStatus(@Nullable final Level level) {
        this.level = level;
        return this;
    }
    
    @Deprecated
    public StatusConfiguration withVerbosity(final String verbosity) {
        return this;
    }
    
    @Deprecated
    public StatusConfiguration withVerboseClasses(final String... verboseClasses) {
        return this;
    }
    
    public void initialize() {
        this.lock.lock();
        try {
            if (!this.initialized) {
                final StatusConsoleListener fallbackListener = StatusConfiguration.LOGGER.getFallbackListener();
                if (this.output != null) {
                    fallbackListener.setStream(this.output);
                }
                if (this.level != null) {
                    fallbackListener.setLevel(this.level);
                }
                this.initialized = true;
            }
        }
        finally {
            this.lock.unlock();
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
