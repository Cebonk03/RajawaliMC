// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util.io;

import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import java.io.InputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

@Deprecated(since = "1.21")
public class BukkitObjectInputStream extends ObjectInputStream
{
    protected BukkitObjectInputStream() throws IOException, SecurityException {
        super.enableResolveObject(true);
    }
    
    public BukkitObjectInputStream(final InputStream in) throws IOException {
        super(in);
        super.enableResolveObject(true);
    }
    
    @Override
    protected Object resolveObject(Object obj) throws IOException {
        if (obj instanceof final Wrapper wrapper) {
            try {
                (obj = ConfigurationSerialization.deserializeObject(wrapper.map)).getClass();
            }
            catch (final Throwable ex) {
                throw newIOException("Failed to deserialize object", ex);
            }
        }
        return super.resolveObject(obj);
    }
    
    private static IOException newIOException(final String string, final Throwable cause) {
        final IOException exception = new IOException(string);
        exception.initCause(cause);
        return exception;
    }
}
