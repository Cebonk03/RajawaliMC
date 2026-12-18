// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;

public class TransformerGeneratorAccess extends DelegatedGeneratorAccess
{
    private static final Logger LOGGER;
    private CraftStructureTransformer structureTransformer;
    
    public void setStructureTransformer(final CraftStructureTransformer structureTransformer) {
        this.structureTransformer = structureTransformer;
    }
    
    public CraftStructureTransformer getStructureTransformer() {
        return this.structureTransformer;
    }
    
    public boolean canTransformBlocks() {
        return this.structureTransformer != null && this.structureTransformer.canTransformBlocks();
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity) {
        return (this.structureTransformer == null || this.structureTransformer.transformEntity(entity)) && super.addFreshEntity(entity);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity, @Nullable final CreatureSpawnEvent.SpawnReason reason) {
        return (this.structureTransformer == null || this.structureTransformer.transformEntity(entity)) && super.addFreshEntity(entity, reason);
    }
    
    public boolean setCraftBlock(final BlockPos position, CraftBlockState craftBlockState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        craftBlockState = this.structureTransformer.transformCraftState(craftBlockState);
        final BlockState snapshot = craftBlockState.getHandle();
        final boolean result = super.setBlock(position, snapshot, flags, recursionLeft);
        final FluidState fluidState = this.getFluidState(position);
        if (!fluidState.isEmpty()) {
            this.scheduleTick(position, fluidState.getType(), 0);
        }
        if (StructurePiece.SHAPE_CHECK_BLOCKS.contains(snapshot.getBlock())) {
            this.getChunk(position).markPosForPostprocessing(position);
        }
        final BlockEntity blockEntity = this.getBlockEntity(position);
        if (blockEntity != null && craftBlockState instanceof CraftBlockEntityState) {
            final CraftBlockEntityState<?> craftEntityState = (CraftBlockEntityState<?>)craftBlockState;
            try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "TransformerGeneratorAccess@" + position.toShortString(), TransformerGeneratorAccess.LOGGER)) {
                blockEntity.loadWithComponents(TagValueInput.create(problemReporter, this.registryAccess(), craftEntityState.getSnapshotNBT()));
            }
        }
        return result;
    }
    
    public boolean setCraftBlock(final BlockPos pos, final CraftBlockState craftBlockState, @Block.UpdateFlags final int flags) {
        return this.setCraftBlock(pos, craftBlockState, flags, 512);
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        if (this.canTransformBlocks()) {
            return this.setCraftBlock(pos, (CraftBlockState)CraftBlockStates.getBlockState(this, pos, state, null), flags, recursionLeft);
        }
        return super.setBlock(pos, state, flags, recursionLeft);
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return this.setBlock(pos, state, flags, 512);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
