// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.loot;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Entity;
import org.bukkit.Location;

public final class LootContext
{
    public static final int DEFAULT_LOOT_MODIFIER = -1;
    private final Location location;
    private final float luck;
    private final int lootingModifier;
    private final Entity lootedEntity;
    private final HumanEntity killer;
    
    private LootContext(@NotNull final Location location, final float luck, final int lootingModifier, @Nullable final Entity lootedEntity, @Nullable final HumanEntity killer) {
        Preconditions.checkArgument(location != null, (Object)"LootContext location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"LootContext World cannot be null");
        this.location = location.clone();
        this.luck = luck;
        this.lootingModifier = lootingModifier;
        this.lootedEntity = lootedEntity;
        this.killer = killer;
    }
    
    @NotNull
    public Location getLocation() {
        return this.location.clone();
    }
    
    public float getLuck() {
        return this.luck;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public int getLootingModifier() {
        return this.lootingModifier;
    }
    
    @Nullable
    public Entity getLootedEntity() {
        return this.lootedEntity;
    }
    
    @Nullable
    public HumanEntity getKiller() {
        return this.killer;
    }
    
    public static class Builder
    {
        private final Location location;
        private float luck;
        private int lootingModifier;
        private Entity lootedEntity;
        private HumanEntity killer;
        
        public Builder(@NotNull final Location location) {
            this.lootingModifier = -1;
            this.location = location.clone();
        }
        
        @NotNull
        public Builder luck(final float luck) {
            this.luck = luck;
            return this;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        public Builder lootingModifier(final int modifier) {
            this.lootingModifier = modifier;
            return this;
        }
        
        @NotNull
        public Builder lootedEntity(@Nullable final Entity lootedEntity) {
            this.lootedEntity = lootedEntity;
            return this;
        }
        
        @NotNull
        public Builder killer(@Nullable final HumanEntity killer) {
            this.killer = killer;
            return this;
        }
        
        @NotNull
        public LootContext build() {
            return new LootContext(this.location, this.luck, this.lootingModifier, this.lootedEntity, this.killer);
        }
    }
}
