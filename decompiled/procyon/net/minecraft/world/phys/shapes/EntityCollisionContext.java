// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;

public class EntityCollisionContext implements CollisionContext
{
    private final boolean placement;
    private final boolean alwaysCollideWithFluid;
    private final Entity entity;
    
    protected EntityCollisionContext(final boolean descending, final boolean placement, final double entityBottom, final ItemStack heldItem, final boolean alwaysCollideWithFluid, final Entity entity) {
        this.placement = placement;
        this.alwaysCollideWithFluid = alwaysCollideWithFluid;
        this.entity = entity;
    }
    
    @Deprecated
    protected EntityCollisionContext(final Entity entity, final boolean alwaysCollideWithFluid, final boolean placement) {
        this.placement = placement;
        this.alwaysCollideWithFluid = alwaysCollideWithFluid;
        this.entity = entity;
    }
    
    @Override
    public boolean isHoldingItem(final Item item) {
        final Entity entity = this.entity;
        boolean b;
        if (entity instanceof final LivingEntity livingEntity) {
            b = livingEntity.getMainHandItem().is(item);
        }
        else {
            b = ItemStack.EMPTY.is(item);
        }
        return b;
    }
    
    @Override
    public boolean alwaysCollideWithFluid() {
        return this.alwaysCollideWithFluid;
    }
    
    @Override
    public boolean canStandOnFluid(final FluidState fluid1, final FluidState fluid2) {
        final Entity entity = this.entity;
        if (entity instanceof final LivingEntity livingEntity) {
            if (livingEntity.canStandOnFluid(fluid2) && !fluid1.getType().isSame(fluid2.getType())) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
        return state.getCollisionShape(collisionGetter, pos, this);
    }
    
    @Override
    public boolean isDescending() {
        return this.entity != null && this.entity.isDescending();
    }
    
    @Override
    public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean canAscend) {
        return ((this.entity == null) ? -1.7976931348623157E308 : this.entity.getY()) > pos.getY() + shape.max(Direction.Axis.Y) - 9.999999747378752E-6;
    }
    
    public Entity getEntity() {
        return this.entity;
    }
    
    @Override
    public boolean isPlacement() {
        return this.placement;
    }
    
    protected static class Empty extends EntityCollisionContext
    {
        protected static final CollisionContext WITHOUT_FLUID_COLLISIONS;
        protected static final CollisionContext WITH_FLUID_COLLISIONS;
        
        public Empty(final boolean alwaysCollideWithFluid) {
            super(false, false, -1.7976931348623157E308, ItemStack.EMPTY, alwaysCollideWithFluid, null);
        }
        
        @Override
        public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean canAscend) {
            return canAscend;
        }
        
        static {
            WITHOUT_FLUID_COLLISIONS = new Empty(false);
            WITH_FLUID_COLLISIONS = new Empty(true);
        }
    }
}
