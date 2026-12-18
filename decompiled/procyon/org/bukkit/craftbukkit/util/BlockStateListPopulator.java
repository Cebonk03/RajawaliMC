// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.dimension.DimensionType;
import java.util.Objects;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.Iterator;
import org.bukkit.World;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import java.util.LinkedHashMap;
import org.bukkit.craftbukkit.block.CraftBlockState;
import java.util.List;
import net.minecraft.core.BlockPos;
import java.util.Map;
import net.minecraft.world.level.LevelAccessor;

public class BlockStateListPopulator extends DummyGeneratorAccess
{
    private final LevelAccessor level;
    private final Map<BlockPos, CapturedBlock> blocks;
    private List<CraftBlockState> snapshots;
    
    public BlockStateListPopulator(final LevelAccessor level) {
        this.blocks = new LinkedHashMap<BlockPos, CapturedBlock>();
        this.level = level;
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        final CapturedBlock block = this.blocks.get(pos);
        return (block != null) ? block.state() : this.level.getBlockState(pos);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        final CapturedBlock block = this.blocks.get(pos);
        return (block != null) ? block.state().getFluidState() : this.level.getFluidState(pos);
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        final CapturedBlock block = this.blocks.get(pos);
        return (block != null) ? block.blockEntity() : this.level.getBlockEntity(pos);
    }
    
    @Override
    public boolean setBlock(BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        pos = pos.immutable();
        this.blocks.remove(pos);
        final Block block = state.getBlock();
        BlockEntity newBlockEntity;
        if (block instanceof final EntityBlock entityBlock) {
            final BlockEntity currentBlockEntity = this.getBlockEntity(pos);
            if (currentBlockEntity != null && currentBlockEntity.isValidBlockState(state)) {
                newBlockEntity = currentBlockEntity;
                currentBlockEntity.setBlockState(state);
            }
            else {
                newBlockEntity = entityBlock.newBlockEntity(pos, state);
            }
        }
        else {
            newBlockEntity = null;
        }
        this.blocks.put(pos, new CapturedBlock(state, flags, newBlockEntity));
        return true;
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean dropBlock, final Entity entity, final int recursionLeft) {
        final BlockState blockState = this.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        this.setBlock(pos, blockState.getFluidState().createLegacyBlock(), 3, recursionLeft);
        return true;
    }
    
    @Override
    public ServerLevel getMinecraftWorld() {
        return this.level.getMinecraftWorld();
    }
    
    private void iterateSnapshots(final Consumer<CraftBlockState> callback) {
        for (final Map.Entry<BlockPos, CapturedBlock> entry : this.blocks.entrySet()) {
            final CapturedBlock block = entry.getValue();
            final CraftBlockState snapshot = CraftBlockStates.getBlockState(this.getMinecraftWorld().getWorld(), entry.getKey(), block.state(), block.blockEntity());
            snapshot.setFlags(block.flags());
            snapshot.setWorldHandle(this.level);
            callback.accept(snapshot);
        }
    }
    
    public void placeBlocks() {
        this.placeSomeBlocks($ -> true);
    }
    
    public void placeSomeBlocks(final Predicate<? super org.bukkit.block.BlockState> filter) {
        this.placeSomeBlocks($ -> {}, filter);
    }
    
    public void placeBlocks(final Consumer<? super CraftBlockState> beforeRun) {
        this.placeSomeBlocks(beforeRun, $ -> true);
    }
    
    public void placeSomeBlocks(final Consumer<? super CraftBlockState> beforeRun, final Predicate<? super org.bukkit.block.BlockState> filter) {
        for (final CraftBlockState snapshot : this.getSnapshotBlocks()) {
            if (filter.test(snapshot)) {
                beforeRun.accept(snapshot);
                snapshot.place(snapshot.getFlags());
            }
        }
    }
    
    public List<CraftBlockState> getSnapshotBlocks() {
        if (this.snapshots == null) {
            final ArrayList obj;
            final List<CraftBlockState> snapshots = obj = new ArrayList();
            Objects.requireNonNull(obj);
            this.iterateSnapshots((Consumer<CraftBlockState>)obj::add);
            this.snapshots = snapshots;
        }
        return this.snapshots;
    }
    
    @Override
    public ServerLevel getLevel() {
        return this.getMinecraftWorld();
    }
    
    @Override
    public int getMinY() {
        return this.level.getMinY();
    }
    
    @Override
    public int getHeight() {
        return this.level.getHeight();
    }
    
    @Override
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> state) {
        return state.test(this.getBlockState(pos));
    }
    
    @Override
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> state) {
        return state.test(this.getFluidState(pos));
    }
    
    @Override
    public DimensionType dimensionType() {
        return this.level.dimensionType();
    }
    
    @Override
    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }
    
    @Override
    public LevelData getLevelData() {
        return this.level.getLevelData();
    }
    
    @Override
    public long nextSubTickCount() {
        return this.level.nextSubTickCount();
    }
    
    @Override
    public RandomSource getRandom() {
        return this.level.getRandom();
    }
    
    @Override
    public <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        final BlockEntity blockEntity = this.getBlockEntity(pos);
        return (blockEntity != null && blockEntity.getType() == type) ? Optional.of(blockEntity) : Optional.empty();
    }
    
    @Override
    public BlockPos getHeightmapPos(final Heightmap.Types heightmapType, final BlockPos pos) {
        return this.level.getHeightmapPos(heightmapType, pos);
    }
    
    @Override
    public int getHeight(final Heightmap.Types heightmapType, final int x, final int z) {
        return this.level.getHeight(heightmapType, x, z);
    }
    
    @Override
    public int getRawBrightness(final BlockPos pos, final int amount) {
        return this.level.getRawBrightness(pos, amount);
    }
    
    @Override
    public int getBrightness(final LightLayer lightType, final BlockPos pos) {
        return this.level.getBrightness(lightType, pos);
    }
}
