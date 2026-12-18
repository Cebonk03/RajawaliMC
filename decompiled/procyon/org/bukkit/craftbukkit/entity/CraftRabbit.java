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
import org.bukkit.entity.Rabbit;

public class CraftRabbit extends CraftAnimals implements Rabbit
{
    public CraftRabbit(final CraftServer server, final net.minecraft.world.entity.animal.rabbit.Rabbit entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.rabbit.Rabbit getHandle() {
        return (net.minecraft.world.entity.animal.rabbit.Rabbit)super.entity;
    }
    
    @Override
    public Type getRabbitType() {
        return Type.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setRabbitType(final Type type) {
        this.getHandle().setVariant(net.minecraft.world.entity.animal.rabbit.Rabbit.Variant.values()[type.ordinal()]);
    }
    
    @Override
    public void setMoreCarrotTicks(final int ticks) {
        this.getHandle().moreCarrotTicks = ticks;
    }
    
    @Override
    public int getMoreCarrotTicks() {
        return this.getHandle().moreCarrotTicks;
    }
}
