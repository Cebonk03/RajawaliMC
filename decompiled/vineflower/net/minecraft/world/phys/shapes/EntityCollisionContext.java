package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

public class EntityCollisionContext implements CollisionContext {
   private final boolean placement;
   private final boolean alwaysCollideWithFluid;
   private final @Nullable Entity entity;

   protected EntityCollisionContext(
      boolean descending, boolean placement, double entityBottom, ItemStack heldItem, boolean alwaysCollideWithFluid, @Nullable Entity entity
   ) {
      this.placement = placement;
      this.alwaysCollideWithFluid = alwaysCollideWithFluid;
      this.entity = entity;
   }

   @Deprecated
   protected EntityCollisionContext(Entity entity, boolean alwaysCollideWithFluid, boolean placement) {
      this.placement = placement;
      this.alwaysCollideWithFluid = alwaysCollideWithFluid;
      this.entity = entity;
   }

   @Override
   public boolean isHoldingItem(Item item) {
      return this.entity instanceof LivingEntity livingEntity ? livingEntity.getMainHandItem().is(item) : ItemStack.EMPTY.is(item);
   }

   @Override
   public boolean alwaysCollideWithFluid() {
      return this.alwaysCollideWithFluid;
   }

   @Override
   public boolean canStandOnFluid(FluidState fluid1, FluidState fluid2) {
      return this.entity instanceof LivingEntity livingEntity && livingEntity.canStandOnFluid(fluid2) && !fluid1.getType().isSame(fluid2.getType());
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, CollisionGetter collisionGetter, BlockPos pos) {
      return state.getCollisionShape(collisionGetter, pos, this);
   }

   @Override
   public boolean isDescending() {
      return this.entity != null && this.entity.isDescending();
   }

   @Override
   public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
      return (this.entity == null ? -Double.MAX_VALUE : this.entity.getY()) > pos.getY() + shape.max(Direction.Axis.Y) - 1.0E-5F;
   }

   public @Nullable Entity getEntity() {
      return this.entity;
   }

   @Override
   public boolean isPlacement() {
      return this.placement;
   }

   protected static class Empty extends EntityCollisionContext {
      protected static final CollisionContext WITHOUT_FLUID_COLLISIONS = new EntityCollisionContext.Empty(false);
      protected static final CollisionContext WITH_FLUID_COLLISIONS = new EntityCollisionContext.Empty(true);

      public Empty(boolean alwaysCollideWithFluid) {
         super(false, false, -Double.MAX_VALUE, ItemStack.EMPTY, alwaysCollideWithFluid, null);
      }

      @Override
      public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
         return canAscend;
      }
   }
}
