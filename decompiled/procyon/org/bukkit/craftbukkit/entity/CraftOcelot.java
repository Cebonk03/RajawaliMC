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
import org.bukkit.entity.Ocelot;

public class CraftOcelot extends CraftAnimals implements Ocelot
{
    public CraftOcelot(final CraftServer server, final net.minecraft.world.entity.animal.feline.Ocelot ocelot) {
        super(server, ocelot);
    }
    
    @Override
    public net.minecraft.world.entity.animal.feline.Ocelot getHandle() {
        return (net.minecraft.world.entity.animal.feline.Ocelot)super.entity;
    }
    
    @Override
    public boolean isTrusting() {
        return this.getHandle().isTrusting();
    }
    
    @Override
    public void setTrusting(final boolean trust) {
        this.getHandle().setTrusting(trust);
    }
    
    @Override
    public Type getCatType() {
        return Type.WILD_OCELOT;
    }
    
    @Override
    public void setCatType(final Type type) {
        throw new UnsupportedOperationException("Cats are now a different entity!");
    }
}
