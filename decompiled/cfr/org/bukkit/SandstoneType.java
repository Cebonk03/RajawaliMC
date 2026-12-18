/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.collect.Maps;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true, since="1.13")
public enum SandstoneType {
    CRACKED(0),
    GLYPHED(1),
    SMOOTH(2);

    private final byte data;
    private static final Map<Byte, SandstoneType> BY_DATA;

    private SandstoneType(int data) {
        this.data = (byte)data;
    }

    @Deprecated(since="1.6.2")
    public byte getData() {
        return this.data;
    }

    @Deprecated(since="1.6.2")
    @Nullable
    public static SandstoneType getByData(byte data) {
        return BY_DATA.get(data);
    }

    static {
        BY_DATA = Maps.newHashMap();
        for (SandstoneType type : SandstoneType.values()) {
            BY_DATA.put(type.data, type);
        }
    }
}

