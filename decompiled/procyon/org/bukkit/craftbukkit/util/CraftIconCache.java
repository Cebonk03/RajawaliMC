// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.jetbrains.annotations.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.bukkit.util.CachedServerIcon;

public class CraftIconCache implements CachedServerIcon
{
    public final byte[] value;
    
    public CraftIconCache(final byte[] value) {
        this.value = value;
    }
    
    @Nullable
    @Override
    public String getData() {
        if (this.value == null) {
            return null;
        }
        return "data:image/png;base64," + new String(Base64.getEncoder().encode(this.value), StandardCharsets.UTF_8);
    }
}
