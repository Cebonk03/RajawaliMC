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
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.AbstractCow;

@NullMarked
public abstract class CraftAbstractCow extends CraftAnimals implements AbstractCow
{
    public CraftAbstractCow(final CraftServer server, final net.minecraft.world.entity.animal.cow.AbstractCow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.cow.AbstractCow getHandle() {
        return (net.minecraft.world.entity.animal.cow.AbstractCow)super.entity;
    }
}
