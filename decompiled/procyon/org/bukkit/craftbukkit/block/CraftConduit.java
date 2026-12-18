// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.phys.AABB;
import org.bukkit.util.BoundingBox;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityReference;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import org.bukkit.block.Block;
import java.util.Collection;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Conduit;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;

public class CraftConduit extends CraftBlockEntityState<ConduitBlockEntity> implements Conduit
{
    public CraftConduit(final World world, final ConduitBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftConduit(final CraftConduit state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftConduit copy() {
        return new CraftConduit(this, null);
    }
    
    @Override
    public CraftConduit copy(final Location location) {
        return new CraftConduit(this, location);
    }
    
    @Override
    public boolean isActive() {
        this.ensureNoWorldGeneration();
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        return conduit != null && conduit.isActive();
    }
    
    @Override
    public boolean isHunting() {
        this.ensureNoWorldGeneration();
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        return conduit != null && conduit.isHunting();
    }
    
    @Override
    public Collection<Block> getFrameBlocks() {
        this.ensureNoWorldGeneration();
        final Collection<Block> blocks = new ArrayList<Block>();
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        if (conduit != null) {
            for (final BlockPos position : conduit.effectBlocks) {
                blocks.add(CraftBlock.at(this.getWorldHandle(), position));
            }
        }
        return blocks;
    }
    
    @Override
    public int getFrameBlockCount() {
        this.ensureNoWorldGeneration();
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        return (conduit != null) ? conduit.effectBlocks.size() : 0;
    }
    
    @Override
    public int getRange() {
        this.ensureNoWorldGeneration();
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        return (conduit != null) ? ConduitBlockEntity.getRange(conduit.effectBlocks) : 0;
    }
    
    @Override
    public boolean setTarget(final LivingEntity target) {
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        if (conduit == null) {
            return false;
        }
        final EntityReference<net.minecraft.world.entity.LivingEntity> currentTarget = conduit.destroyTarget;
        if (target == null) {
            if (currentTarget == null) {
                return false;
            }
            conduit.destroyTarget = null;
        }
        else {
            if (currentTarget != null && target.getUniqueId().equals(currentTarget.getUUID())) {
                return false;
            }
            conduit.destroyTarget = EntityReference.of(((CraftLivingEntity)target).getHandle());
        }
        ConduitBlockEntity.updateAndAttackTarget(conduit.getLevel().getMinecraftWorld(), this.getPosition(), super.data, conduit, conduit.effectBlocks.size() >= 42, false);
        return true;
    }
    
    @Override
    public LivingEntity getTarget() {
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        if (conduit == null) {
            return null;
        }
        final net.minecraft.world.entity.LivingEntity nmsEntity = EntityReference.get(conduit.destroyTarget, this.getWorldHandle().getMinecraftWorld(), net.minecraft.world.entity.LivingEntity.class);
        return (nmsEntity == null) ? null : nmsEntity.getBukkitLivingEntity();
    }
    
    @Override
    public boolean hasTarget() {
        final ConduitBlockEntity conduit = (ConduitBlockEntity)this.getBlockEntityFromWorld();
        if (conduit == null) {
            return false;
        }
        final net.minecraft.world.entity.LivingEntity destroyTarget = EntityReference.get(conduit.destroyTarget, this.getWorldHandle().getMinecraftWorld(), net.minecraft.world.entity.LivingEntity.class);
        return destroyTarget != null && destroyTarget.isAlive();
    }
    
    @Override
    public BoundingBox getHuntingArea() {
        final AABB bounds = ConduitBlockEntity.getDestroyRangeAABB(this.getPosition());
        return new BoundingBox(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ);
    }
}
