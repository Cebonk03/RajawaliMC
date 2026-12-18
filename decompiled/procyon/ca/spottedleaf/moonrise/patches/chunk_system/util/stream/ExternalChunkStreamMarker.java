// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.util.stream;

import java.io.InputStream;
import java.io.FilterInputStream;
import java.lang.reflect.Field;
import java.io.DataInputStream;

public class ExternalChunkStreamMarker extends DataInputStream
{
    private static final Field IN_FIELD;
    
    private static InputStream getWrapped(final FilterInputStream in) {
        try {
            return (InputStream)ExternalChunkStreamMarker.IN_FIELD.get(in);
        }
        catch (final Throwable throwable) {
            return in;
        }
    }
    
    public ExternalChunkStreamMarker(final DataInputStream in) {
        super(getWrapped(in));
    }
    
    static {
        Field field;
        try {
            field = FilterInputStream.class.getDeclaredField("in");
            field.setAccessible(true);
        }
        catch (final Throwable throwable) {
            field = null;
        }
        IN_FIELD = field;
    }
}
