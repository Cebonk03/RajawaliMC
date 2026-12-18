// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.potion;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;

@Deprecated(since = "1.20.6", forRemoval = true)
public final class PotionData
{
    private final PotionType type;
    private final boolean extended;
    private final boolean upgraded;
    
    public PotionData(@NotNull final PotionType type, final boolean extended, final boolean upgraded) {
        Preconditions.checkArgument(type != null, (Object)"Potion Type must not be null");
        Preconditions.checkArgument(!upgraded || type.isUpgradeable(), (Object)"Potion Type is not upgradable");
        Preconditions.checkArgument(!extended || type.isExtendable(), (Object)"Potion Type is not extendable");
        Preconditions.checkArgument(!upgraded || !extended, (Object)"Potion cannot be both extended and upgraded");
        Preconditions.checkArgument(!type.getKey().getKey().startsWith("strong_"), "Strong potion type cannot be used directly, got %s", type.getKey());
        Preconditions.checkArgument(!type.getKey().getKey().startsWith("long_"), "Extended potion type cannot be used directly, got %s", type.getKey());
        this.type = type;
        this.extended = extended;
        this.upgraded = upgraded;
    }
    
    public PotionData(@NotNull final PotionType type) {
        this(type, false, false);
    }
    
    @NotNull
    public PotionType getType() {
        return this.type;
    }
    
    public boolean isUpgraded() {
        return this.upgraded;
    }
    
    public boolean isExtended() {
        return this.extended;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 23 * hash + ((this.type != null) ? this.type.hashCode() : 0);
        hash = 23 * hash + (this.extended ? 1 : 0);
        hash = 23 * hash + (this.upgraded ? 1 : 0);
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final PotionData other = (PotionData)obj;
        return this.upgraded == other.upgraded && this.extended == other.extended && this.type == other.type;
    }
}
