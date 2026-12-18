// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import org.slf4j.Logger;

public class DebugLoggedPrintStream extends LoggedPrintStream
{
    private static final Logger LOGGER;
    
    public DebugLoggedPrintStream(final String name, final OutputStream out) {
        super(name, out);
    }
    
    @Override
    protected void logLine(final String string) {
        final StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        final StackTraceElement stackTraceElement = stackTrace[Math.min(3, stackTrace.length)];
        DebugLoggedPrintStream.LOGGER.info("[{}]@.({}:{}): {}", super.name, stackTraceElement.getFileName(), stackTraceElement.getLineNumber(), string);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
