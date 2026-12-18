/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Beehive;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.entity.CraftBee;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Bee;

public class CraftBeehive
extends CraftBlockEntityState<BeehiveBlockEntity>
implements Beehive {
    private static transient /* synthetic */ String rVfZXOXctz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBeehive(World world, BeehiveBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftBeehive(CraftBeehive state, Location location) {
        super(state, location);
    }

    @Override
    public Location getFlower() {
        BlockPos flower = ((BeehiveBlockEntity)this.getSnapshot()).savedFlowerPos;
        return flower == null ? null : CraftLocation.toBukkit((Vec3i)flower, this.getWorld());
    }

    @Override
    public void setFlower(Location location) {
        Preconditions.checkArgument(location == null || this.getWorld().equals(location.getWorld()), "Flower must be in same world");
        ((BeehiveBlockEntity)this.getSnapshot()).savedFlowerPos = location == null ? null : CraftLocation.toBlockPosition(location);
    }

    @Override
    public boolean isFull() {
        return ((BeehiveBlockEntity)this.getSnapshot()).isFull();
    }

    @Override
    public boolean isSedated() {
        return this.isPlaced() && ((BeehiveBlockEntity)this.getBlockEntity()).isSedated();
    }

    @Override
    public int getEntityCount() {
        return ((BeehiveBlockEntity)this.getSnapshot()).getOccupantCount();
    }

    @Override
    public int getMaxEntities() {
        return ((BeehiveBlockEntity)this.getSnapshot()).maxBees;
    }

    @Override
    public void setMaxEntities(int max) {
        Preconditions.checkArgument(max > 0, "Max bees must be more than 0");
        ((BeehiveBlockEntity)this.getSnapshot()).maxBees = max;
    }

    @Override
    public List<Bee> releaseEntities() {
        this.ensureNoWorldGeneration();
        ArrayList<Bee> bees = new ArrayList<Bee>();
        if (this.isPlaced()) {
            BeehiveBlockEntity beehive = (BeehiveBlockEntity)this.getBlockEntityFromWorld();
            for (Entity bee : beehive.releaseBees(this.getHandle(), BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED, true)) {
                bees.add((Bee)((Object)bee.getBukkitEntity()));
            }
        }
        return bees;
    }

    @Override
    public void addEntity(Bee entity) {
        Preconditions.checkArgument(entity != null, "Entity must not be null");
        ((BeehiveBlockEntity)this.getSnapshot()).addOccupant(((CraftBee)entity).getHandle());
    }

    @Override
    public CraftBeehive copy() {
        return new CraftBeehive(this, null);
    }

    @Override
    public CraftBeehive copy(Location location) {
        return new CraftBeehive(this, location);
    }

    @Override
    public void clearEntities() {
        ((BeehiveBlockEntity)this.getSnapshot()).clearBees();
    }
}

