// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import java.util.UUID;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ExperienceOrb;

public class CraftExperienceOrb extends CraftEntity implements ExperienceOrb
{
    public CraftExperienceOrb(final CraftServer server, final net.minecraft.world.entity.ExperienceOrb entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.ExperienceOrb getHandle() {
        return (net.minecraft.world.entity.ExperienceOrb)super.entity;
    }
    
    @Override
    public int getExperience() {
        return this.getHandle().getValue();
    }
    
    @Override
    public void setExperience(final int value) {
        this.getHandle().setValue(value);
    }
    
    @Override
    public int getCount() {
        return this.getHandle().count;
    }
    
    @Override
    public void setCount(final int count) {
        this.getHandle().count = count;
    }
    
    @Override
    public UUID getTriggerEntityId() {
        return this.getHandle().triggerEntityId;
    }
    
    @Override
    public UUID getSourceEntityId() {
        return this.getHandle().sourceEntityId;
    }
    
    @Override
    public SpawnReason getSpawnReason() {
        return this.getHandle().spawnReason;
    }
}
