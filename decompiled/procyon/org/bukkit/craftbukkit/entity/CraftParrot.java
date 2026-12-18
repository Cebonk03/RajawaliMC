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
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Parrot;

public class CraftParrot extends CraftTameableAnimal implements Parrot
{
    public CraftParrot(final CraftServer server, final net.minecraft.world.entity.animal.parrot.Parrot parrot) {
        super(server, parrot);
    }
    
    @Override
    public net.minecraft.world.entity.animal.parrot.Parrot getHandle() {
        return (net.minecraft.world.entity.animal.parrot.Parrot)super.entity;
    }
    
    @Override
    public Variant getVariant() {
        return Variant.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setVariant(final Variant variant) {
        Preconditions.checkArgument(variant != null, (Object)"variant cannot be null");
        this.getHandle().setVariant(net.minecraft.world.entity.animal.parrot.Parrot.Variant.byId(variant.ordinal()));
    }
    
    @Override
    public boolean isDancing() {
        return this.getHandle().isPartyParrot();
    }
}
