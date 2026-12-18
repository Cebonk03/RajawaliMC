// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Goat;

public class CraftGoat extends CraftAnimals implements Goat
{
    public CraftGoat(final CraftServer server, final net.minecraft.world.entity.animal.goat.Goat entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.goat.Goat getHandle() {
        return (net.minecraft.world.entity.animal.goat.Goat)super.entity;
    }
    
    @Override
    public boolean hasLeftHorn() {
        return this.getHandle().hasLeftHorn();
    }
    
    @Override
    public void setLeftHorn(final boolean hasHorn) {
        this.getHandle().getEntityData().set(net.minecraft.world.entity.animal.goat.Goat.DATA_HAS_LEFT_HORN, hasHorn);
    }
    
    @Override
    public boolean hasRightHorn() {
        return this.getHandle().hasRightHorn();
    }
    
    @Override
    public void setRightHorn(final boolean hasHorn) {
        this.getHandle().getEntityData().set(net.minecraft.world.entity.animal.goat.Goat.DATA_HAS_RIGHT_HORN, hasHorn);
    }
    
    @Override
    public boolean isScreaming() {
        return this.getHandle().isScreamingGoat();
    }
    
    @Override
    public void setScreaming(final boolean screaming) {
        this.getHandle().setScreamingGoat(screaming);
    }
    
    @Override
    public void ram(@NotNull final LivingEntity entity) {
        this.getHandle().ram(((CraftLivingEntity)entity).getHandle());
    }
}
