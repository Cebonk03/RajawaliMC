/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.util.stream;

import java.io.DataInputStream;
import java.io.FilterInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;

public class ExternalChunkStreamMarker
extends DataInputStream {
    private static final Field IN_FIELD;
    private static transient /* synthetic */ String dFXfMOkKTn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static InputStream getWrapped(FilterInputStream in) {
        try {
            return (InputStream)IN_FIELD.get(in);
        }
        catch (Throwable throwable) {
            return in;
        }
    }

    public ExternalChunkStreamMarker(DataInputStream in) {
        super(ExternalChunkStreamMarker.getWrapped(in));
    }

    static {
        Field field;
        try {
            field = FilterInputStream.class.getDeclaredField("in");
            field.setAccessible(true);
        }
        catch (Throwable throwable) {
            field = null;
        }
        IN_FIELD = field;
    }
}

