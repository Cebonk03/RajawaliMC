// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Drowned;

public class CraftDrowned extends CraftZombie implements Drowned, CraftRangedEntity<net.minecraft.world.entity.monster.zombie.Drowned>
{
    public CraftDrowned(final CraftServer server, final net.minecraft.world.entity.monster.zombie.Drowned entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.zombie.Drowned getHandle() {
        return (net.minecraft.world.entity.monster.zombie.Drowned)super.entity;
    }
}
