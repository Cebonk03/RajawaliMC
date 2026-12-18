/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.metadata;

import org.bukkit.metadata.LazyMetadataValue;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated
public class FixedMetadataValue
extends LazyMetadataValue {
    private final Object internalValue;
    private static transient /* synthetic */ String BxyggvPmhN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FixedMetadataValue(@NotNull Plugin owningPlugin, @Nullable Object value) {
        super(owningPlugin);
        this.internalValue = value;
    }

    @Override
    public void invalidate() {
    }

    @Override
    @Nullable
    public Object value() {
        return this.internalValue;
    }
}

