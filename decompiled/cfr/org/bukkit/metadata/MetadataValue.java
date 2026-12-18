/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.metadata;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated
public interface MetadataValue {
    @Nullable
    public Object value();

    public int asInt();

    public float asFloat();

    public double asDouble();

    public long asLong();

    public short asShort();

    public byte asByte();

    public boolean asBoolean();

    @NotNull
    public String asString();

    @Nullable
    public Plugin getOwningPlugin();

    public void invalidate();
}

