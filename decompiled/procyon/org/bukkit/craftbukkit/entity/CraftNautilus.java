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
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Nautilus;

@NullMarked
public class CraftNautilus extends CraftAbstractNautilus implements Nautilus
{
    public CraftNautilus(final CraftServer server, final net.minecraft.world.entity.animal.nautilus.Nautilus entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.nautilus.Nautilus getHandle() {
        return (net.minecraft.world.entity.animal.nautilus.Nautilus)super.entity;
    }
}
