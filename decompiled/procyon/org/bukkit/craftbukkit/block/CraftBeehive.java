// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.entity.CraftBee;
import java.util.Iterator;
import net.minecraft.world.entity.Entity;
import java.util.ArrayList;
import org.bukkit.entity.Bee;
import java.util.List;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Beehive;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

public class CraftBeehive extends CraftBlockEntityState<BeehiveBlockEntity> implements Beehive
{
    public CraftBeehive(final World world, final BeehiveBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBeehive(final CraftBeehive state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Location getFlower() {
        final BlockPos flower = this.getSnapshot().savedFlowerPos;
        return (flower == null) ? null : CraftLocation.toBukkit(flower, this.getWorld());
    }
    
    @Override
    public void setFlower(final Location location) {
        Preconditions.checkArgument(location == null || this.getWorld().equals(location.getWorld()), (Object)"Flower must be in same world");
        this.getSnapshot().savedFlowerPos = ((location == null) ? null : CraftLocation.toBlockPosition(location));
    }
    
    @Override
    public boolean isFull() {
        return this.getSnapshot().isFull();
    }
    
    @Override
    public boolean isSedated() {
        return this.isPlaced() && this.getBlockEntity().isSedated();
    }
    
    @Override
    public int getEntityCount() {
        return this.getSnapshot().getOccupantCount();
    }
    
    @Override
    public int getMaxEntities() {
        return this.getSnapshot().maxBees;
    }
    
    @Override
    public void setMaxEntities(final int max) {
        Preconditions.checkArgument(max > 0, (Object)"Max bees must be more than 0");
        this.getSnapshot().maxBees = max;
    }
    
    @Override
    public List<Bee> releaseEntities() {
        this.ensureNoWorldGeneration();
        final List<Bee> bees = new ArrayList<Bee>();
        if (this.isPlaced()) {
            final BeehiveBlockEntity beehive = (BeehiveBlockEntity)this.getBlockEntityFromWorld();
            for (final Entity bee : beehive.releaseBees(this.getHandle(), BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED, true)) {
                bees.add((Bee)bee.getBukkitEntity());
            }
        }
        return bees;
    }
    
    @Override
    public void addEntity(final Bee entity) {
        Preconditions.checkArgument(entity != null, (Object)"Entity must not be null");
        this.getSnapshot().addOccupant(((CraftBee)entity).getHandle());
    }
    
    @Override
    public CraftBeehive copy() {
        return new CraftBeehive(this, null);
    }
    
    @Override
    public CraftBeehive copy(final Location location) {
        return new CraftBeehive(this, location);
    }
    
    @Override
    public void clearEntities() {
        this.getSnapshot().clearBees();
    }
}
