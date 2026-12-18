// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.util.Iterator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ContainerUser;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public abstract class ContainerOpenersCounter
{
    private static final int CHECK_TICK_DELAY = 5;
    private int openCount;
    private double maxInteractionRange;
    public boolean opened;
    
    public void onAPIOpen(final Level level, final BlockPos blockPos, final BlockState blockState) {
        this.onOpen(level, blockPos, blockState);
    }
    
    public void onAPIClose(final Level level, final BlockPos blockPos, final BlockState blockState) {
        this.onClose(level, blockPos, blockState);
    }
    
    public void openerAPICountChanged(final Level level, final BlockPos blockPos, final BlockState blockState, final int count, final int openCount) {
        this.openerCountChanged(level, blockPos, blockState, count, openCount);
    }
    
    protected abstract void onOpen(final Level p0, final BlockPos p1, final BlockState p2);
    
    protected abstract void onClose(final Level p0, final BlockPos p1, final BlockState p2);
    
    protected abstract void openerCountChanged(final Level p0, final BlockPos p1, final BlockState p2, final int p3, final int p4);
    
    public abstract boolean isOwnContainer(final Player p0);
    
    public void incrementOpeners(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState state, final double interactionRange) {
        final int oldPower = Math.max(0, Math.min(15, this.openCount));
        final int i = this.openCount++;
        if (level.getBlockState(pos).is(Blocks.TRAPPED_CHEST)) {
            final int newPower = Math.max(0, Math.min(15, this.openCount));
            if (oldPower != newPower) {
                CraftEventFactory.callRedstoneChange(level, pos, oldPower, newPower);
            }
        }
        if (i == 0) {
            this.onOpen(level, pos, state);
            level.gameEvent(entity, GameEvent.CONTAINER_OPEN, pos);
            scheduleRecheck(level, pos, state);
        }
        this.openerCountChanged(level, pos, state, i, this.openCount);
        this.maxInteractionRange = Math.max(interactionRange, this.maxInteractionRange);
    }
    
    public void decrementOpeners(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState state) {
        final int oldPower = Math.max(0, Math.min(15, this.openCount));
        if (this.openCount == 0) {
            return;
        }
        final int i = this.openCount--;
        if (level.getBlockState(pos).is(Blocks.TRAPPED_CHEST)) {
            final int newPower = Math.max(0, Math.min(15, this.openCount));
            if (oldPower != newPower) {
                CraftEventFactory.callRedstoneChange(level, pos, oldPower, newPower);
            }
        }
        if (this.openCount == 0) {
            this.onClose(level, pos, state);
            level.gameEvent(entity, GameEvent.CONTAINER_CLOSE, pos);
            this.maxInteractionRange = 0.0;
        }
        this.openerCountChanged(level, pos, state, i, this.openCount);
    }
    
    public List<ContainerUser> getEntitiesWithContainerOpen(final Level level, final BlockPos pos) {
        final double d = this.maxInteractionRange + 4.0;
        final AABB aabb = new AABB(pos).inflate(d);
        return level.getEntities(null, aabb, entity -> this.hasContainerOpen(entity, pos)).stream().map(entity -> (ContainerUser)entity).collect((Collector<? super Object, ?, List<ContainerUser>>)Collectors.toList());
    }
    
    private boolean hasContainerOpen(final Entity entity, final BlockPos pos) {
        if (entity instanceof final ContainerUser containerUser) {
            if (!containerUser.getLivingEntity().isSpectator() && containerUser.hasContainerOpen(this, pos)) {
                return true;
            }
        }
        return false;
    }
    
    public void recheckOpeners(final Level level, final BlockPos pos, final BlockState state) {
        final List<ContainerUser> entitiesWithContainerOpen = this.getEntitiesWithContainerOpen(level, pos);
        this.maxInteractionRange = 0.0;
        for (final ContainerUser containerUser : entitiesWithContainerOpen) {
            this.maxInteractionRange = Math.max(containerUser.getContainerInteractionRange(), this.maxInteractionRange);
        }
        int size = entitiesWithContainerOpen.size();
        if (this.opened) {
            ++size;
        }
        final int i = this.openCount;
        if (i != size) {
            final boolean flag = size != 0;
            final boolean flag2 = i != 0;
            if (flag && !flag2) {
                this.onOpen(level, pos, state);
                level.gameEvent(null, GameEvent.CONTAINER_OPEN, pos);
            }
            else if (!flag) {
                this.onClose(level, pos, state);
                level.gameEvent(null, GameEvent.CONTAINER_CLOSE, pos);
            }
            this.openCount = size;
        }
        this.openerCountChanged(level, pos, state, i, size);
        if (size > 0) {
            scheduleRecheck(level, pos, state);
        }
    }
    
    public int getOpenerCount() {
        return this.openCount;
    }
    
    private static void scheduleRecheck(final Level level, final BlockPos pos, final BlockState state) {
        level.scheduleTick(pos, state.getBlock(), 5);
    }
}
