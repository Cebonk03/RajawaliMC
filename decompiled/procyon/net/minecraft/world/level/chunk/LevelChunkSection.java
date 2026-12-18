// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.BiomeResolver;
import java.util.function.Predicate;
import io.papermc.paper.antixray.ChunkPacketInfo;
import net.minecraft.network.FriendlyByteBuf;
import java.util.Iterator;
import net.minecraft.util.BitStorage;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.level.block.state.BlockBehaviour;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.world.level.material.FluidState;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.list.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection;

public class LevelChunkSection implements BlockCountingChunkSection
{
    public static final int SECTION_WIDTH = 16;
    public static final int SECTION_HEIGHT = 16;
    public static final int SECTION_SIZE = 4096;
    public static final int BIOME_CONTAINER_BITS = 2;
    short nonEmptyBlockCount;
    private short tickingBlockCount;
    private short tickingFluidCount;
    public final PalettedContainer<BlockState> states;
    private PalettedContainer<Holder<Biome>> biomes;
    private boolean modified;
    private static final ShortArrayList FULL_LIST;
    private boolean isClient;
    private static final short CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS = 9999;
    private short specialCollidingBlocks;
    private final ShortList tickingBlocks;
    public boolean isRandomlyTickingBlocksStatus;
    public boolean hasOnlyAir;
    
    @Override
    public final boolean moonrise$hasSpecialCollidingBlocks() {
        return this.specialCollidingBlocks != 0;
    }
    
    @Override
    public final ShortList moonrise$getTickingBlockList() {
        return this.tickingBlocks;
    }
    
    private LevelChunkSection(final LevelChunkSection section) {
        this.modified = false;
        this.tickingBlocks = new ShortList();
        this.nonEmptyBlockCount = section.nonEmptyBlockCount;
        this.tickingBlockCount = section.tickingBlockCount;
        this.tickingFluidCount = section.tickingFluidCount;
        this.isRandomlyTickingBlocksStatus = (this.tickingBlockCount > 0);
        this.hasOnlyAir = (this.nonEmptyBlockCount == 0);
        this.states = section.states.copy();
        this.biomes = section.biomes.copy();
    }
    
    public LevelChunkSection(final PalettedContainer<BlockState> states, final PalettedContainer<Holder<Biome>> biomes) {
        this.modified = false;
        this.tickingBlocks = new ShortList();
        this.states = states;
        this.biomes = biomes;
        this.recalcBlockCounts();
    }
    
    @Deprecated
    @DoNotUse
    public LevelChunkSection(final PalettedContainerFactory containerFactory) {
        this(containerFactory, null, null, 0);
    }
    
    public LevelChunkSection(final PalettedContainerFactory containerFactory, final Level level, final ChunkPos chunkPos, final int chunkSectionY) {
        this.modified = false;
        this.tickingBlocks = new ShortList();
        this.states = containerFactory.createForBlockStates(level, chunkPos, chunkSectionY);
        this.biomes = containerFactory.createForBiomes();
    }
    
    public BlockState getBlockState(final int x, final int y, final int z) {
        return this.states.get(x, y, z);
    }
    
    public FluidState getFluidState(final int x, final int y, final int z) {
        return this.states.get(x, y, z).getFluidState();
    }
    
    public void acquire() {
        this.states.acquire();
    }
    
    public void release() {
        this.states.release();
    }
    
    public BlockState setBlockState(final int x, final int y, final int z, final BlockState state) {
        return this.setBlockState(x, y, z, state, true);
    }
    
    private void updateBlockCallback(final int x, final int y, final int z, final BlockState newState, final BlockState oldState) {
        if (oldState == newState) {
            return;
        }
        if (this.isClient) {
            if (CollisionUtil.isSpecialCollidingBlock(newState)) {
                this.specialCollidingBlocks = 9999;
            }
            return;
        }
        final boolean isSpecialOld = CollisionUtil.isSpecialCollidingBlock(oldState);
        final boolean isSpecialNew = CollisionUtil.isSpecialCollidingBlock(newState);
        if (isSpecialOld != isSpecialNew) {
            if (isSpecialOld) {
                --this.specialCollidingBlocks;
            }
            else {
                ++this.specialCollidingBlocks;
            }
        }
        final boolean oldTicking = oldState.isRandomlyTicking();
        final boolean newTicking = newState.isRandomlyTicking();
        if (oldTicking != newTicking) {
            final ShortList tickingBlocks = this.tickingBlocks;
            final short position = (short)(x | z << 4 | y << 8);
            if (oldTicking) {
                tickingBlocks.remove(position);
            }
            else {
                tickingBlocks.add(position);
            }
        }
    }
    
    public BlockState setBlockState(final int x, final int y, final int z, final BlockState state, final boolean useLocks) {
        this.modified = true;
        BlockState blockState;
        if (useLocks) {
            blockState = this.states.getAndSet(x, y, z, state);
        }
        else {
            blockState = this.states.getAndSetUnchecked(x, y, z, state);
        }
        final FluidState fluidState = blockState.getFluidState();
        final FluidState fluidState2 = state.getFluidState();
        if (!blockState.isAir()) {
            --this.nonEmptyBlockCount;
            if (blockState.isRandomlyTicking()) {
                --this.tickingBlockCount;
            }
        }
        if (fluidState.isRandomlyTicking()) {
            --this.tickingFluidCount;
        }
        if (!state.isAir()) {
            ++this.nonEmptyBlockCount;
            if (state.isRandomlyTicking()) {
                ++this.tickingBlockCount;
            }
        }
        if (fluidState2.isRandomlyTicking()) {
            ++this.tickingFluidCount;
        }
        this.updateBlockCallback(x, y, z, state, blockState);
        this.isRandomlyTickingBlocksStatus = (this.tickingBlockCount > 0);
        this.hasOnlyAir = (this.nonEmptyBlockCount == 0);
        return blockState;
    }
    
    public boolean hasOnlyAir() {
        return this.hasOnlyAir;
    }
    
    public boolean isRandomlyTicking() {
        return this.isRandomlyTickingBlocks() || this.isRandomlyTickingFluids();
    }
    
    public boolean isRandomlyTickingBlocks() {
        return this.isRandomlyTickingBlocksStatus;
    }
    
    public boolean isRandomlyTickingFluids() {
        return this.tickingFluidCount > 0;
    }
    
    public void recalcBlockCounts() {
        this.nonEmptyBlockCount = 0;
        this.tickingBlockCount = 0;
        this.tickingFluidCount = 0;
        this.specialCollidingBlocks = 0;
        this.isRandomlyTickingBlocksStatus = false;
        this.hasOnlyAir = true;
        this.tickingBlocks.clear();
        BlockState state = null;
        if (this.maybeHas(state -> !state.isAir())) {
            final PalettedContainer.Data<BlockState> data = this.states.data;
            final Palette<BlockState> palette = data.palette();
            final int paletteSize = palette.getSize();
            final BitStorage storage = data.storage();
            Int2ObjectOpenHashMap<ShortArrayList> counts;
            if (paletteSize == 1) {
                counts = new Int2ObjectOpenHashMap<ShortArrayList>(1);
                counts.put(0, LevelChunkSection.FULL_LIST);
            }
            else {
                counts = storage.moonrise$countEntries();
            }
            final Iterator<Int2ObjectMap.Entry<ShortArrayList>> iterator = counts.int2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                final Int2ObjectMap.Entry<ShortArrayList> entry = iterator.next();
                final int paletteIdx = entry.getIntKey();
                final ShortArrayList coordinates = entry.getValue();
                final int paletteCount = coordinates.size();
                state = palette.valueFor(paletteIdx);
                if (state.isAir()) {
                    continue;
                }
                if (CollisionUtil.isSpecialCollidingBlock(state)) {
                    this.specialCollidingBlocks += (short)paletteCount;
                }
                this.nonEmptyBlockCount += (short)paletteCount;
                this.hasOnlyAir = (this.nonEmptyBlockCount == 0);
                if (state.isRandomlyTicking()) {
                    this.tickingBlockCount += (short)paletteCount;
                    this.isRandomlyTickingBlocksStatus = (this.tickingBlockCount > 0);
                    final short[] raw = coordinates.elements();
                    final int rawLen = raw.length;
                    final ShortList tickingBlocks = this.tickingBlocks;
                    tickingBlocks.setMinCapacity(Math.min((rawLen + tickingBlocks.size()) * 3 / 2, 4096));
                    Objects.checkFromToIndex(0, paletteCount, raw.length);
                    for (int i = 0; i < paletteCount; ++i) {
                        tickingBlocks.add(raw[i]);
                    }
                }
                final FluidState fluid = state.getFluidState();
                if (fluid.isEmpty() || !fluid.isRandomlyTicking()) {
                    continue;
                }
                this.tickingFluidCount += (short)paletteCount;
            }
        }
    }
    
    public PalettedContainer<BlockState> getStates() {
        return this.states;
    }
    
    public PalettedContainerRO<Holder<Biome>> getBiomes() {
        return this.biomes;
    }
    
    public void read(final FriendlyByteBuf buffer) {
        this.nonEmptyBlockCount = buffer.readShort();
        this.states.read(buffer);
        final PalettedContainer<Holder<Biome>> palettedContainer = this.biomes.recreate();
        palettedContainer.read(buffer);
        this.biomes = palettedContainer;
        this.isClient = true;
        this.specialCollidingBlocks = (short)((this.nonEmptyBlockCount != 0 && this.maybeHas(CollisionUtil::isSpecialCollidingBlock)) ? 9999 : 0);
    }
    
    public void readBiomes(final FriendlyByteBuf buffer) {
        final PalettedContainer<Holder<Biome>> palettedContainer = this.biomes.recreate();
        palettedContainer.read(buffer);
        this.biomes = palettedContainer;
    }
    
    @Deprecated
    @DoNotUse
    public void write(final FriendlyByteBuf buffer) {
        this.write(buffer, null, 0);
    }
    
    public void write(final FriendlyByteBuf buffer, final ChunkPacketInfo<BlockState> chunkPacketInfo, final int chunkSectionIndex) {
        buffer.writeShort(this.nonEmptyBlockCount);
        this.states.write(buffer, chunkPacketInfo, chunkSectionIndex);
        this.biomes.write(buffer, null, chunkSectionIndex);
    }
    
    public int getSerializedSize() {
        return 2 + this.states.getSerializedSize() + this.biomes.getSerializedSize();
    }
    
    public boolean maybeHas(final Predicate<BlockState> predicate) {
        return this.states.maybeHas(predicate);
    }
    
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        return this.biomes.get(x, y, z);
    }
    
    public void setBiome(final int x, final int y, final int z, final Holder<Biome> biome) {
        this.biomes.set(x, y, z, biome);
    }
    
    public void fillBiomesFromNoise(final BiomeResolver biomeResolver, final Climate.Sampler climateSampler, final int x, final int y, final int z) {
        final PalettedContainer<Holder<Biome>> palettedContainer = this.biomes.recreate();
        final int i = 4;
        for (int i2 = 0; i2 < 4; ++i2) {
            for (int i3 = 0; i3 < 4; ++i3) {
                for (int i4 = 0; i4 < 4; ++i4) {
                    palettedContainer.getAndSetUnchecked(i2, i3, i4, biomeResolver.getNoiseBiome(x + i2, y + i3, z + i4, climateSampler));
                }
            }
        }
        this.biomes = palettedContainer;
    }
    
    private LevelChunkSection(final short nonEmptyBlockCount, final short tickingBlockCount, final short tickingFluidCount, final PalettedContainer<BlockState> states, final PalettedContainer<Holder<Biome>> biomes) {
        this.modified = false;
        this.tickingBlocks = new ShortList();
        this.nonEmptyBlockCount = nonEmptyBlockCount;
        this.tickingBlockCount = tickingBlockCount;
        this.tickingFluidCount = tickingFluidCount;
        this.states = states;
        this.biomes = biomes;
        this.isRandomlyTickingBlocksStatus = (this.tickingBlockCount > 0);
        this.hasOnlyAir = (this.nonEmptyBlockCount == 0);
    }
    
    public LevelChunkSection copy() {
        if (!this.modified && this.tickingBlockCount == 0 && this.tickingFluidCount == 0) {
            return new LevelChunkSection(this.nonEmptyBlockCount, this.tickingBlockCount, this.tickingFluidCount, this.states, this.biomes);
        }
        return new LevelChunkSection(this);
    }
    
    static {
        FULL_LIST = new ShortArrayList(4096);
        for (short i = 0; i < 4096; ++i) {
            LevelChunkSection.FULL_LIST.add(i);
        }
    }
}
