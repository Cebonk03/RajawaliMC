// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;
import org.slf4j.Logger;
import java.io.PrintStream;

public class LoggedPrintStream extends PrintStream
{
    private static final Logger LOGGER;
    protected final String name;
    
    public LoggedPrintStream(final String name, final OutputStream out) {
        super(out, false, StandardCharsets.UTF_8);
        this.name = name;
    }
    
    @Override
    public void println(final String message) {
        this.logLine(message);
    }
    
    @Override
    public void println(final Object object) {
        this.logLine(String.valueOf(object));
    }
    
    protected void logLine(final String string) {
        LoggedPrintStream.LOGGER.info("[{}]: {}", this.name, string);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
