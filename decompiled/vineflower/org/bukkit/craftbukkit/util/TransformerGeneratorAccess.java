package org.bukkit.craftbukkit.util;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.TagValueInput;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class TransformerGeneratorAccess extends DelegatedGeneratorAccess {
   private static final Logger LOGGER = LogUtils.getLogger();
   private CraftStructureTransformer structureTransformer;

   public void setStructureTransformer(CraftStructureTransformer structureTransformer) {
      this.structureTransformer = structureTransformer;
   }

   public CraftStructureTransformer getStructureTransformer() {
      return this.structureTransformer;
   }

   public boolean canTransformBlocks() {
      return this.structureTransformer != null && this.structureTransformer.canTransformBlocks();
   }

   @Override
   public boolean addFreshEntity(Entity entity) {
      return this.structureTransformer != null && !this.structureTransformer.transformEntity(entity) ? false : super.addFreshEntity(entity);
   }

   @Override
   public boolean addFreshEntity(Entity entity, @Nullable CreatureSpawnEvent.SpawnReason reason) {
      return this.structureTransformer != null && !this.structureTransformer.transformEntity(entity) ? false : super.addFreshEntity(entity, reason);
   }

   public boolean setCraftBlock(BlockPos position, CraftBlockState craftBlockState, @Block.UpdateFlags int flags, int recursionLeft) {
      craftBlockState = this.structureTransformer.transformCraftState(craftBlockState);
      BlockState snapshot = craftBlockState.getHandle();
      boolean result = super.setBlock(position, snapshot, flags, recursionLeft);
      FluidState fluidState = this.getFluidState(position);
      if (!fluidState.isEmpty()) {
         this.scheduleTick(position, fluidState.getType(), 0);
      }

      if (StructurePiece.SHAPE_CHECK_BLOCKS.contains(snapshot.getBlock())) {
         this.getChunk(position).markPosForPostprocessing(position);
      }

      BlockEntity blockEntity = this.getBlockEntity(position);
      if (blockEntity != null && craftBlockState instanceof CraftBlockEntityState<?> craftEntityState) {
         try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(
               () -> "TransformerGeneratorAccess@" + position.toShortString(), LOGGER
            )) {
            blockEntity.loadWithComponents(TagValueInput.create(problemReporter, this.registryAccess(), craftEntityState.getSnapshotNBT()));
         }
      }

      return result;
   }

   public boolean setCraftBlock(BlockPos pos, CraftBlockState craftBlockState, @Block.UpdateFlags int flags) {
      return this.setCraftBlock(pos, craftBlockState, flags, 512);
   }

   @Override
   public boolean setBlock(BlockPos pos, BlockState state, @Block.UpdateFlags int flags, int recursionLeft) {
      return this.canTransformBlocks()
         ? this.setCraftBlock(pos, (CraftBlockState)CraftBlockStates.getBlockState(this, pos, state, null), flags, recursionLeft)
         : super.setBlock(pos, state, flags, recursionLeft);
   }

   @Override
   public boolean setBlock(BlockPos pos, BlockState state, @Block.UpdateFlags int flags) {
      return this.setBlock(pos, state, flags, 512);
   }
}
