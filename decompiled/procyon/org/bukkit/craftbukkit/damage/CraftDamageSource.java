// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.damage;

import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.entity.CraftEntity;
import java.util.Objects;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.Optionull;
import org.bukkit.entity.Entity;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;

public class CraftDamageSource implements DamageSource
{
    private final net.minecraft.world.damagesource.DamageSource damageSource;
    private final DamageType damageType;
    
    public CraftDamageSource(final net.minecraft.world.damagesource.DamageSource damageSource) {
        this.damageSource = damageSource;
        this.damageType = CraftDamageType.minecraftHolderToBukkit(damageSource.typeHolder());
    }
    
    public net.minecraft.world.damagesource.DamageSource getHandle() {
        return this.damageSource;
    }
    
    public World getCausingEntityWorld() {
        return Optionull.map(this.getCausingEntity(), Entity::getWorld);
    }
    
    @Override
    public DamageType getDamageType() {
        return this.damageType;
    }
    
    @Override
    public Entity getCausingEntity() {
        return Optionull.map(this.getHandle().getEntity(), net.minecraft.world.entity.Entity::getBukkitEntity);
    }
    
    @Override
    public Entity getDirectEntity() {
        return Optionull.map(this.getHandle().getDirectEntity(), net.minecraft.world.entity.Entity::getBukkitEntity);
    }
    
    @Override
    public Location getDamageLocation() {
        return Optionull.map(this.getHandle().sourcePositionRaw(), sourcePos -> CraftLocation.toBukkit(sourcePos, this.getCausingEntityWorld()));
    }
    
    @Override
    public Location getSourceLocation() {
        return Optionull.map(this.getHandle().getSourcePosition(), sourcePos -> CraftLocation.toBukkit(sourcePos, this.getCausingEntityWorld()));
    }
    
    @Override
    public boolean isIndirect() {
        return !this.getHandle().isDirect();
    }
    
    @Override
    public float getFoodExhaustion() {
        return this.getHandle().getFoodExhaustion();
    }
    
    @Override
    public boolean scalesWithDifficulty() {
        return this.getHandle().scalesWithDifficulty();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof final DamageSource other) {
            return Objects.equals(this.getDamageType(), other.getDamageType()) && Objects.equals(this.getCausingEntity(), other.getCausingEntity()) && Objects.equals(this.getDirectEntity(), other.getDirectEntity()) && Objects.equals(this.getDamageLocation(), other.getDamageLocation());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        int result = 1;
        result = 31 * result + this.damageType.hashCode();
        result = 31 * result + Objects.hashCode(this.getCausingEntity());
        result = 31 * result + Objects.hashCode(this.getDirectEntity());
        result = 31 * result + Objects.hashCode(this.getDamageLocation());
        return result;
    }
    
    @Override
    public String toString() {
        return "DamageSource{damageType=" + String.valueOf(this.getDamageType()) + ", causingEntity=" + String.valueOf(this.getCausingEntity()) + ", directEntity=" + String.valueOf(this.getDirectEntity()) + ", damageLocation=" + String.valueOf(this.getDamageLocation());
    }
    
    public static DamageSource buildFromBukkit(final DamageType damageType, final Entity causingEntity, final Entity directEntity, final Location damageLocation) {
        final Holder<net.minecraft.world.damagesource.DamageType> holderDamageType = CraftDamageType.bukkitToMinecraftHolder(damageType);
        net.minecraft.world.entity.Entity nmsCausingEntity = null;
        if (causingEntity instanceof final CraftEntity craftCausingEntity) {
            nmsCausingEntity = craftCausingEntity.getHandle();
        }
        net.minecraft.world.entity.Entity nmsDirectEntity = null;
        if (directEntity instanceof final CraftEntity craftDirectEntity) {
            nmsDirectEntity = craftDirectEntity.getHandle();
        }
        final Vec3 sourcePos = (damageLocation == null) ? null : CraftLocation.toVec3(damageLocation);
        return new CraftDamageSource(new net.minecraft.world.damagesource.DamageSource(holderDamageType, nmsDirectEntity, nmsCausingEntity, sourcePos));
    }
}
