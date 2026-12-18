/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.util.io.Wrapper;

@Deprecated(since="1.21")
public class BukkitObjectInputStream
extends ObjectInputStream {
    private static transient /* synthetic */ String snKXjIbsgY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected BukkitObjectInputStream() throws IOException, SecurityException {
        super.enableResolveObject(true);
    }

    public BukkitObjectInputStream(InputStream in) throws IOException {
        super(in);
        super.enableResolveObject(true);
    }

    @Override
    protected Object resolveObject(Object obj) throws IOException {
        if (obj instanceof Wrapper) {
            try {
                obj = ConfigurationSerialization.deserializeObject(((Wrapper)obj).map);
                obj.getClass();
            }
            catch (Throwable ex) {
                throw BukkitObjectInputStream.newIOException("Failed to deserialize object", ex);
            }
        }
        return super.resolveObject(obj);
    }

    private static IOException newIOException(String string, Throwable cause) {
        IOException exception = new IOException(string);
        exception.initCause(cause);
        return exception;
    }
}

