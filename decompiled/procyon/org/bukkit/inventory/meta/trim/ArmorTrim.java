// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.trim;

import java.util.Objects;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;

public class ArmorTrim
{
    private final TrimMaterial material;
    private final TrimPattern pattern;
    
    public ArmorTrim(@NotNull final TrimMaterial material, @NotNull final TrimPattern pattern) {
        Preconditions.checkArgument(material != null, (Object)"material must not be null");
        Preconditions.checkArgument(pattern != null, (Object)"pattern must not be null");
        this.material = material;
        this.pattern = pattern;
    }
    
    @NotNull
    public TrimMaterial getMaterial() {
        return this.material;
    }
    
    @NotNull
    public TrimPattern getPattern() {
        return this.pattern;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + Objects.hashCode(this.material);
        hash = 31 * hash + Objects.hashCode(this.pattern);
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof ArmorTrim)) {
            return false;
        }
        final ArmorTrim other = (ArmorTrim)obj;
        return this.material == other.material && this.pattern == other.pattern;
    }
}
