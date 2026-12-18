/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.warden.AngerLevel;
import net.minecraft.world.entity.monster.warden.WardenAi;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftMonster;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Warden;

public class CraftWarden
extends CraftMonster
implements Warden {
    private static transient /* synthetic */ String NJNfEhRrjH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftWarden(CraftServer server, net.minecraft.world.entity.monster.warden.Warden entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.monster.warden.Warden getHandle() {
        return (net.minecraft.world.entity.monster.warden.Warden)this.entity;
    }

    @Override
    public int getAnger() {
        return this.getHandle().getAngerManagement().getActiveAnger(this.getHandle().getTarget());
    }

    @Override
    public int getAnger(Entity entity) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        return this.getHandle().getAngerManagement().getActiveAnger(((CraftEntity)entity).getHandle());
    }

    @Override
    public int getHighestAnger() {
        return this.getHandle().getAngerManagement().getActiveAnger(null);
    }

    @Override
    public void increaseAnger(Entity entity, int increase) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.getHandle().getAngerManagement().increaseAnger(((CraftEntity)entity).getHandle(), increase);
    }

    @Override
    public void setAnger(Entity entity, int anger) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.getHandle().clearAnger(((CraftEntity)entity).getHandle());
        this.getHandle().getAngerManagement().increaseAnger(((CraftEntity)entity).getHandle(), anger);
    }

    @Override
    public void clearAnger(Entity entity) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.getHandle().clearAnger(((CraftEntity)entity).getHandle());
    }

    @Override
    public LivingEntity getEntityAngryAt() {
        return this.getHandle().getEntityAngryAt().map(net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
    }

    @Override
    public void setDisturbanceLocation(Location location) {
        Preconditions.checkArgument(location != null, "Location cannot be null");
        WardenAi.setDisturbanceLocation(this.getHandle(), BlockPos.containing(location.getX(), location.getY(), location.getZ()));
    }

    @Override
    public Warden.AngerLevel getAngerLevel() {
        return switch (this.getHandle().getAngerLevel()) {
            default -> throw new MatchException(null, null);
            case AngerLevel.CALM -> Warden.AngerLevel.CALM;
            case AngerLevel.AGITATED -> Warden.AngerLevel.AGITATED;
            case AngerLevel.ANGRY -> Warden.AngerLevel.ANGRY;
        };
    }

    @Override
    public void setCanApplyDarkness(boolean canApplyDarkness) {
        this.getHandle().setCanApplyDarkness(canApplyDarkness);
    }

    @Override
    public boolean canApplyDarkness() {
        return this.getHandle().canApplyDarkness();
    }
}

