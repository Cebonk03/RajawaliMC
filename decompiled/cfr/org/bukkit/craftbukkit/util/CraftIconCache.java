/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.bukkit.util.CachedServerIcon;
import org.jetbrains.annotations.Nullable;

public class CraftIconCache
implements CachedServerIcon {
    public final byte[] value;
    private static transient /* synthetic */ String dABEXVRAKr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftIconCache(byte[] value) {
        this.value = value;
    }

    @Override
    @Nullable
    public String getData() {
        if (this.value == null) {
            return null;
        }
        return "data:image/png;base64," + new String(Base64.getEncoder().encode(this.value), StandardCharsets.UTF_8);
    }
}

