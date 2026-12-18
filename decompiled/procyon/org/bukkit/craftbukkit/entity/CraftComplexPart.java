// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.entity.ComplexLivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ComplexEntityPart;

public class CraftComplexPart extends CraftEntity implements ComplexEntityPart
{
    public CraftComplexPart(final CraftServer server, final EnderDragonPart entity) {
        super(server, entity);
    }
    
    @Override
    public EnderDragonPart getHandle() {
        return (EnderDragonPart)super.entity;
    }
    
    @Override
    public ComplexLivingEntity getParent() {
        return (ComplexLivingEntity)this.getHandle().parentMob.getBukkitEntity();
    }
    
    @Override
    public void setLastDamageCause(final EntityDamageEvent cause) {
        this.getParent().setLastDamageCause(cause);
    }
    
    @Override
    public EntityDamageEvent getLastDamageCause() {
        return this.getParent().getLastDamageCause();
    }
    
    @Override
    public boolean isValid() {
        return this.getParent().isValid();
    }
}
