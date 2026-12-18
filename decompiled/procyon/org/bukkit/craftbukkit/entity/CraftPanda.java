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
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Panda;

public class CraftPanda extends CraftAnimals implements Panda
{
    public CraftPanda(final CraftServer server, final net.minecraft.world.entity.animal.panda.Panda entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.panda.Panda getHandle() {
        return (net.minecraft.world.entity.animal.panda.Panda)super.entity;
    }
    
    @Override
    public Gene getMainGene() {
        return fromNms(this.getHandle().getMainGene());
    }
    
    @Override
    public void setMainGene(final Gene gene) {
        this.getHandle().setMainGene(toNms(gene));
    }
    
    @Override
    public Gene getHiddenGene() {
        return fromNms(this.getHandle().getHiddenGene());
    }
    
    @Override
    public void setHiddenGene(final Gene gene) {
        this.getHandle().setHiddenGene(toNms(gene));
    }
    
    @Override
    public void setSneezeTicks(final int ticks) {
        this.getHandle().setSneezeCounter(ticks);
    }
    
    @Override
    public int getSneezeTicks() {
        return this.getHandle().getSneezeCounter();
    }
    
    @Override
    public void setEatingTicks(final int ticks) {
        this.getHandle().setEatCounter(ticks);
    }
    
    @Override
    public int getEatingTicks() {
        return this.getHandle().getEatCounter();
    }
    
    @Override
    public void setUnhappyTicks(final int ticks) {
        this.getHandle().setUnhappyCounter(ticks);
    }
    
    @Override
    public Gene getCombinedGene() {
        return fromNms(this.getHandle().getVariant());
    }
    
    @Override
    public boolean isRolling() {
        return this.getHandle().isRolling();
    }
    
    @Override
    public void setRolling(final boolean flag) {
        this.getHandle().roll(flag);
    }
    
    @Override
    public boolean isSneezing() {
        return this.getHandle().isSneezing();
    }
    
    @Override
    public void setSneezing(final boolean flag) {
        this.getHandle().sneeze(flag);
    }
    
    @Override
    public boolean isSitting() {
        return this.getHandle().isSitting();
    }
    
    @Override
    public void setSitting(final boolean flag) {
        this.getHandle().sit(flag);
    }
    
    @Override
    public boolean isOnBack() {
        return this.getHandle().isOnBack();
    }
    
    @Override
    public void setOnBack(final boolean flag) {
        this.getHandle().setOnBack(flag);
    }
    
    @Override
    public boolean isEating() {
        return this.getHandle().isEating();
    }
    
    @Override
    public void setEating(final boolean flag) {
        this.getHandle().eat(flag);
    }
    
    @Override
    public boolean isScared() {
        return this.getHandle().isScared();
    }
    
    @Override
    public int getUnhappyTicks() {
        return this.getHandle().getUnhappyCounter();
    }
    
    public static Gene fromNms(final net.minecraft.world.entity.animal.panda.Panda.Gene gene) {
        Preconditions.checkArgument(gene != null, (Object)"Gene may not be null");
        return Gene.values()[gene.ordinal()];
    }
    
    public static net.minecraft.world.entity.animal.panda.Panda.Gene toNms(final Gene gene) {
        Preconditions.checkArgument(gene != null, (Object)"Gene may not be null");
        return net.minecraft.world.entity.animal.panda.Panda.Gene.values()[gene.ordinal()];
    }
}
