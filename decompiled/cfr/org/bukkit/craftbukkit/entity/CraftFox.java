/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import org.bukkit.OfflinePlayer;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Fox;

public class CraftFox
extends CraftAnimals
implements org.bukkit.entity.Fox {
    private static transient /* synthetic */ String QJEkXBacdB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftFox(CraftServer server, Fox entity) {
        super(server, entity);
    }

    @Override
    public Fox getHandle() {
        return (Fox)this.entity;
    }

    @Override
    public Fox.Type getFoxType() {
        return Fox.Type.values()[this.getHandle().getVariant().ordinal()];
    }

    @Override
    public void setFoxType(Fox.Type type) {
        Preconditions.checkArgument(type != null, "type");
        this.getHandle().setVariant(Fox.Variant.values()[type.ordinal()]);
    }

    @Override
    public boolean isCrouching() {
        return this.getHandle().isCrouching();
    }

    @Override
    public void setCrouching(boolean crouching) {
        this.getHandle().setIsCrouching(crouching);
    }

    @Override
    public boolean isSitting() {
        return this.getHandle().isSitting();
    }

    @Override
    public void setSitting(boolean sitting) {
        this.getHandle().setSitting(sitting);
    }

    @Override
    public void setSleeping(boolean sleeping) {
        this.getHandle().setSleeping(sleeping);
    }

    private AnimalTamer getTrustedPlayer(EntityDataAccessor<Optional<EntityReference<LivingEntity>>> entityDataKey) {
        return this.getHandle().getEntityData().get(entityDataKey).map(EntityReference::getUUID).map(uuid -> {
            OfflinePlayer player = this.getServer().getPlayer((UUID)uuid);
            if (player == null) {
                player = this.getServer().getOfflinePlayer((UUID)uuid);
            }
            return player;
        }).orElse(null);
    }

    @Override
    public AnimalTamer getFirstTrustedPlayer() {
        return this.getTrustedPlayer(Fox.DATA_TRUSTED_ID_0);
    }

    @Override
    public void setFirstTrustedPlayer(AnimalTamer player) {
        if (player == null) {
            Preconditions.checkState(this.getHandle().getEntityData().get(Fox.DATA_TRUSTED_ID_1).isEmpty(), "Must remove second trusted player first");
        }
        this.getHandle().getEntityData().set(Fox.DATA_TRUSTED_ID_0, player == null ? Optional.empty() : Optional.of(EntityReference.of(player.getUniqueId())));
    }

    @Override
    public AnimalTamer getSecondTrustedPlayer() {
        return this.getTrustedPlayer(Fox.DATA_TRUSTED_ID_1);
    }

    @Override
    public void setSecondTrustedPlayer(AnimalTamer player) {
        if (player != null) {
            Preconditions.checkState(this.getHandle().getEntityData().get(Fox.DATA_TRUSTED_ID_0).isPresent(), "Must add first trusted player first");
        }
        this.getHandle().getEntityData().set(Fox.DATA_TRUSTED_ID_1, player == null ? Optional.empty() : Optional.of(EntityReference.of(player.getUniqueId())));
    }

    @Override
    public boolean isFaceplanted() {
        return this.getHandle().isFaceplanted();
    }

    @Override
    public void setInterested(boolean interested) {
        this.getHandle().setIsInterested(interested);
    }

    @Override
    public boolean isInterested() {
        return this.getHandle().isInterested();
    }

    @Override
    public void setLeaping(boolean leaping) {
        this.getHandle().setIsPouncing(leaping);
    }

    @Override
    public boolean isLeaping() {
        return this.getHandle().isPouncing();
    }

    @Override
    public void setDefending(boolean defending) {
        this.getHandle().setDefending(defending);
    }

    @Override
    public boolean isDefending() {
        return this.getHandle().isDefending();
    }

    @Override
    public void setFaceplanted(boolean faceplanted) {
        this.getHandle().setFaceplanted(faceplanted);
    }
}

