// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import java.util.function.Function;
import org.bukkit.entity.AnimalTamer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Fox;

public class CraftFox extends CraftAnimals implements Fox
{
    public CraftFox(final CraftServer server, final net.minecraft.world.entity.animal.fox.Fox entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.fox.Fox getHandle() {
        return (net.minecraft.world.entity.animal.fox.Fox)super.entity;
    }
    
    @Override
    public Type getFoxType() {
        return Type.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setFoxType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type");
        this.getHandle().setVariant(net.minecraft.world.entity.animal.fox.Fox.Variant.values()[type.ordinal()]);
    }
    
    @Override
    public boolean isCrouching() {
        return this.getHandle().isCrouching();
    }
    
    @Override
    public void setCrouching(final boolean crouching) {
        this.getHandle().setIsCrouching(crouching);
    }
    
    @Override
    public boolean isSitting() {
        return this.getHandle().isSitting();
    }
    
    @Override
    public void setSitting(final boolean sitting) {
        this.getHandle().setSitting(sitting);
    }
    
    @Override
    public void setSleeping(final boolean sleeping) {
        this.getHandle().setSleeping(sleeping);
    }
    
    private AnimalTamer getTrustedPlayer(final EntityDataAccessor<Optional<EntityReference<net.minecraft.world.entity.LivingEntity>>> entityDataKey) {
        return this.getHandle().getEntityData().get(entityDataKey).map((Function<? super EntityReference<net.minecraft.world.entity.LivingEntity>, ?>)EntityReference::getUUID).map(uuid -> {
            AnimalTamer player = this.getServer().getPlayer(uuid);
            if (player == null) {
                player = this.getServer().getOfflinePlayer(uuid);
            }
            return player;
        }).orElse(null);
    }
    
    @Override
    public AnimalTamer getFirstTrustedPlayer() {
        return this.getTrustedPlayer(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_0);
    }
    
    @Override
    public void setFirstTrustedPlayer(final AnimalTamer player) {
        if (player == null) {
            Preconditions.checkState(this.getHandle().getEntityData().get(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_1).isEmpty(), (Object)"Must remove second trusted player first");
        }
        this.getHandle().getEntityData().set(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_0, (Optional<EntityReference<net.minecraft.world.entity.LivingEntity>>)((player == null) ? Optional.empty() : Optional.of(EntityReference.of(player.getUniqueId()))));
    }
    
    @Override
    public AnimalTamer getSecondTrustedPlayer() {
        return this.getTrustedPlayer(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_1);
    }
    
    @Override
    public void setSecondTrustedPlayer(final AnimalTamer player) {
        if (player != null) {
            Preconditions.checkState(this.getHandle().getEntityData().get(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_0).isPresent(), (Object)"Must add first trusted player first");
        }
        this.getHandle().getEntityData().set(net.minecraft.world.entity.animal.fox.Fox.DATA_TRUSTED_ID_1, (Optional<EntityReference<net.minecraft.world.entity.LivingEntity>>)((player == null) ? Optional.empty() : Optional.of(EntityReference.of(player.getUniqueId()))));
    }
    
    @Override
    public boolean isFaceplanted() {
        return this.getHandle().isFaceplanted();
    }
    
    @Override
    public void setInterested(final boolean interested) {
        this.getHandle().setIsInterested(interested);
    }
    
    @Override
    public boolean isInterested() {
        return this.getHandle().isInterested();
    }
    
    @Override
    public void setLeaping(final boolean leaping) {
        this.getHandle().setIsPouncing(leaping);
    }
    
    @Override
    public boolean isLeaping() {
        return this.getHandle().isPouncing();
    }
    
    @Override
    public void setDefending(final boolean defending) {
        this.getHandle().setDefending(defending);
    }
    
    @Override
    public boolean isDefending() {
        return this.getHandle().isDefending();
    }
    
    @Override
    public void setFaceplanted(final boolean faceplanted) {
        this.getHandle().setFaceplanted(faceplanted);
    }
}
