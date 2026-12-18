// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.squid.Squid;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.GlowSquid;

public class CraftGlowSquid extends CraftSquid implements GlowSquid
{
    public CraftGlowSquid(final CraftServer server, final net.minecraft.world.entity.animal.squid.GlowSquid entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.squid.GlowSquid getHandle() {
        return (net.minecraft.world.entity.animal.squid.GlowSquid)super.entity;
    }
    
    @Override
    public int getDarkTicksRemaining() {
        return this.getHandle().getDarkTicksRemaining();
    }
    
    @Override
    public void setDarkTicksRemaining(final int darkTicksRemaining) {
        Preconditions.checkArgument(darkTicksRemaining >= 0, (Object)"darkTicksRemaining must be >= 0");
        this.getHandle().setDarkTicks(darkTicksRemaining);
    }
}
