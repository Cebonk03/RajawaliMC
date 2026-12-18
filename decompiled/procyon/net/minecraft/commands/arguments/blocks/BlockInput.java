// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.blocks;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import java.util.function.Predicate;

public class BlockInput implements Predicate<BlockInWorld>
{
    private static final Logger LOGGER;
    private final BlockState state;
    private final Set<Property<?>> properties;
    public final CompoundTag tag;
    
    public BlockInput(final BlockState state, final Set<Property<?>> properties, final CompoundTag tag) {
        this.state = state;
        this.properties = properties;
        this.tag = tag;
    }
    
    public BlockState getState() {
        return this.state;
    }
    
    public Set<Property<?>> getDefinedProperties() {
        return this.properties;
    }
    
    @Override
    public boolean test(final BlockInWorld block) {
        final BlockState state = block.getState();
        if (!state.is(this.state.getBlock())) {
            return false;
        }
        for (final Property<?> property : this.properties) {
            if (state.getValue(property) != this.state.getValue(property)) {
                return false;
            }
        }
        if (this.tag == null) {
            return true;
        }
        final BlockEntity entity = block.getEntity();
        return entity != null && NbtUtils.compareNbt(this.tag, entity.saveWithFullMetadata(block.getLevel().registryAccess()), true);
    }
    
    public boolean test(final ServerLevel level, final BlockPos pos) {
        return this.test(new BlockInWorld(level, pos, false));
    }
    
    public boolean place(final ServerLevel level, final BlockPos pos, @Block.UpdateFlags final int flags) {
        BlockState blockState = ((flags & 0x10) != 0x0) ? this.state : Block.updateFromNeighbourShapes(this.state, level, pos);
        if (blockState.isAir()) {
            blockState = this.state;
        }
        blockState = this.overwriteWithDefinedProperties(blockState);
        boolean flag = false;
        if (level.setBlock(pos, blockState, flags)) {
            flag = true;
        }
        if (this.tag != null) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(BlockInput.LOGGER)) {
                    final HolderLookup.Provider provider = level.registryAccess();
                    final ProblemReporter problemReporter = scopedCollector.forChild(blockEntity.problemPath());
                    final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(problemReporter.forChild(() -> "(before)"), provider);
                    blockEntity.saveWithoutMetadata(tagValueOutput);
                    final CompoundTag compoundTag = tagValueOutput.buildResult();
                    blockEntity.loadWithComponents(TagValueInput.create(scopedCollector, provider, this.tag));
                    final TagValueOutput tagValueOutput2 = TagValueOutput.createWithContext(problemReporter.forChild(() -> "(after)"), provider);
                    blockEntity.saveWithoutMetadata(tagValueOutput2);
                    final CompoundTag compoundTag2 = tagValueOutput2.buildResult();
                    if (!compoundTag2.equals(compoundTag)) {
                        flag = true;
                        blockEntity.setChanged();
                        level.getChunkSource().blockChanged(pos);
                    }
                }
            }
        }
        return flag;
    }
    
    private BlockState overwriteWithDefinedProperties(BlockState state) {
        if (state == this.state) {
            return state;
        }
        for (final Property<?> property : this.properties) {
            state = copyProperty(state, this.state, property);
        }
        return state;
    }
    
    private static <T extends Comparable<T>> BlockState copyProperty(final BlockState source, final BlockState target, final Property<T> property) {
        return ((StateHolder<O, BlockState>)source).trySetValue(property, (Comparable)target.getValue((Property<V>)property));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
