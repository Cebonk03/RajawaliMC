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
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Squid;

public class CraftSquid extends CraftAgeable implements Squid
{
    public CraftSquid(final CraftServer server, final net.minecraft.world.entity.animal.squid.Squid entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.squid.Squid getHandle() {
        return (net.minecraft.world.entity.animal.squid.Squid)super.entity;
    }
}
