// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.damage;

import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;

public class CraftDamageSourceBuilder implements DamageSource.Builder
{
    private final DamageType damageType;
    private Entity causingEntity;
    private Entity directEntity;
    private Location damageLocation;
    
    public CraftDamageSourceBuilder(final DamageType damageType) {
        Preconditions.checkArgument(damageType != null, (Object)"DamageType cannot be null");
        this.damageType = damageType;
    }
    
    @Override
    public DamageSource.Builder withCausingEntity(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.causingEntity = entity;
        return this;
    }
    
    @Override
    public DamageSource.Builder withDirectEntity(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.directEntity = entity;
        return this;
    }
    
    @Override
    public DamageSource.Builder withDamageLocation(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        this.damageLocation = location.clone();
        return this;
    }
    
    @Override
    public DamageSource build() {
        if (this.causingEntity != null && this.directEntity == null) {
            throw new IllegalArgumentException("Direct entity must be set if causing entity is set");
        }
        return CraftDamageSource.buildFromBukkit(this.damageType, this.causingEntity, this.directEntity, this.damageLocation);
    }
}
