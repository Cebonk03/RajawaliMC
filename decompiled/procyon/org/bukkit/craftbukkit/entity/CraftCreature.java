// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Creature;

public class CraftCreature extends CraftMob implements Creature
{
    public CraftCreature(final CraftServer server, final PathfinderMob entity) {
        super(server, entity);
    }
    
    @Override
    public PathfinderMob getHandle() {
        return (PathfinderMob)super.entity;
    }
}
