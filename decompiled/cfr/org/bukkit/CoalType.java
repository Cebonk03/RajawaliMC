/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.collect.Maps;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true, since="1.13")
public enum CoalType {
    COAL(0),
    CHARCOAL(1);

    private final byte data;
    private static final Map<Byte, CoalType> BY_DATA;

    private CoalType(int data) {
        this.data = (byte)data;
    }

    @Deprecated(since="1.6.2")
    public byte getData() {
        return this.data;
    }

    @Deprecated(since="1.6.2")
    @Nullable
    public static CoalType getByData(byte data) {
        return BY_DATA.get(data);
    }

    static {
        BY_DATA = Maps.newHashMap();
        for (CoalType type : CoalType.values()) {
            BY_DATA.put(type.data, type);
        }
    }
}

