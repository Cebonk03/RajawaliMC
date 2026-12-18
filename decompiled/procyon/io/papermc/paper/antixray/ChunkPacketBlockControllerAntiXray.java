// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.antixray;

import net.minecraft.core.IdMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import java.util.function.IntSupplier;
import net.minecraft.world.level.chunk.GlobalPalette;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Set;
import java.util.Iterator;
import java.util.List;
import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import java.util.LinkedHashSet;
import net.minecraft.world.level.block.EntityBlock;
import java.util.LinkedList;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.world.level.chunk.PaletteResize;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import io.papermc.paper.configuration.type.EngineMode;
import java.util.concurrent.Executor;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.Palette;

public final class ChunkPacketBlockControllerAntiXray extends ChunkPacketBlockController
{
    private static final Palette<BlockState> GLOBAL_BLOCKSTATE_PALETTE;
    private static final LevelChunkSection EMPTY_SECTION;
    private final Executor executor;
    private final EngineMode engineMode;
    private final int maxBlockHeight;
    private final int updateRadius;
    private final boolean usePermission;
    private final BlockState[] presetBlockStates;
    private final BlockState[] presetBlockStatesFull;
    private final BlockState[] presetBlockStatesStone;
    private final BlockState[] presetBlockStatesDeepslate;
    private final BlockState[] presetBlockStatesNetherrack;
    private final BlockState[] presetBlockStatesEndStone;
    private final int[] presetBlockStateBitsGlobal;
    private final int[] presetBlockStateBitsStoneGlobal;
    private final int[] presetBlockStateBitsDeepslateGlobal;
    private final int[] presetBlockStateBitsNetherrackGlobal;
    private final int[] presetBlockStateBitsEndStoneGlobal;
    private final boolean[] solidGlobal;
    private final boolean[] obfuscateGlobal;
    private final LevelChunkSection[] emptyNearbyChunkSections;
    private final int maxBlockHeightUpdatePosition;
    private final ThreadLocal<int[]> presetBlockStateBits;
    private static final ThreadLocal<boolean[]> SOLID;
    private static final ThreadLocal<boolean[]> OBFUSCATE;
    private static final ThreadLocal<boolean[][]> CURRENT;
    private static final ThreadLocal<boolean[][]> NEXT;
    private static final ThreadLocal<boolean[][]> NEXT_NEXT;
    
    public ChunkPacketBlockControllerAntiXray(final Level level, final Executor executor) {
        this.solidGlobal = new boolean[Block.BLOCK_STATE_REGISTRY.size()];
        this.obfuscateGlobal = new boolean[Block.BLOCK_STATE_REGISTRY.size()];
        this.emptyNearbyChunkSections = new LevelChunkSection[] { ChunkPacketBlockControllerAntiXray.EMPTY_SECTION, ChunkPacketBlockControllerAntiXray.EMPTY_SECTION, ChunkPacketBlockControllerAntiXray.EMPTY_SECTION, ChunkPacketBlockControllerAntiXray.EMPTY_SECTION };
        this.presetBlockStateBits = ThreadLocal.withInitial(() -> new int[this.getPresetBlockStatesFullLength()]);
        this.executor = executor;
        final WorldConfiguration.Anticheat.AntiXray paperWorldConfig = level.paperConfig().anticheat.antiXray;
        this.engineMode = paperWorldConfig.engineMode;
        this.maxBlockHeight = paperWorldConfig.maxBlockHeight >> 4 << 4;
        this.updateRadius = paperWorldConfig.updateRadius;
        this.usePermission = paperWorldConfig.usePermission;
        List<Block> toObfuscate;
        if (this.engineMode == EngineMode.HIDE) {
            toObfuscate = paperWorldConfig.hiddenBlocks;
            this.presetBlockStates = null;
            this.presetBlockStatesFull = null;
            this.presetBlockStatesStone = new BlockState[] { Blocks.STONE.defaultBlockState() };
            this.presetBlockStatesDeepslate = new BlockState[] { Blocks.DEEPSLATE.defaultBlockState() };
            this.presetBlockStatesNetherrack = new BlockState[] { Blocks.NETHERRACK.defaultBlockState() };
            this.presetBlockStatesEndStone = new BlockState[] { Blocks.END_STONE.defaultBlockState() };
            this.presetBlockStateBitsGlobal = null;
            this.presetBlockStateBitsStoneGlobal = new int[] { ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(Blocks.STONE.defaultBlockState(), PaletteResize.noResizeExpected()) };
            this.presetBlockStateBitsDeepslateGlobal = new int[] { ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(Blocks.DEEPSLATE.defaultBlockState(), PaletteResize.noResizeExpected()) };
            this.presetBlockStateBitsNetherrackGlobal = new int[] { ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(Blocks.NETHERRACK.defaultBlockState(), PaletteResize.noResizeExpected()) };
            this.presetBlockStateBitsEndStoneGlobal = new int[] { ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(Blocks.END_STONE.defaultBlockState(), PaletteResize.noResizeExpected()) };
        }
        else {
            toObfuscate = new ArrayList<Block>(paperWorldConfig.replacementBlocks);
            final List<BlockState> presetBlockStateList = new LinkedList<BlockState>();
            for (final Block block : paperWorldConfig.hiddenBlocks) {
                if (!(block instanceof EntityBlock)) {
                    toObfuscate.add(block);
                    presetBlockStateList.add(block.defaultBlockState());
                }
            }
            final Set<BlockState> presetBlockStateSet = new LinkedHashSet<BlockState>();
            presetBlockStateSet.addAll(presetBlockStateList);
            this.presetBlockStates = (presetBlockStateSet.isEmpty() ? new BlockState[] { Blocks.DIAMOND_ORE.defaultBlockState() } : presetBlockStateSet.toArray(new BlockState[0]));
            this.presetBlockStatesFull = (presetBlockStateSet.isEmpty() ? new BlockState[] { Blocks.DIAMOND_ORE.defaultBlockState() } : presetBlockStateList.toArray(new BlockState[0]));
            this.presetBlockStatesStone = null;
            this.presetBlockStatesDeepslate = null;
            this.presetBlockStatesNetherrack = null;
            this.presetBlockStatesEndStone = null;
            this.presetBlockStateBitsGlobal = new int[this.presetBlockStatesFull.length];
            for (int i = 0; i < this.presetBlockStatesFull.length; ++i) {
                this.presetBlockStateBitsGlobal[i] = ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(this.presetBlockStatesFull[i], PaletteResize.noResizeExpected());
            }
            this.presetBlockStateBitsStoneGlobal = null;
            this.presetBlockStateBitsDeepslateGlobal = null;
            this.presetBlockStateBitsNetherrackGlobal = null;
            this.presetBlockStateBitsEndStoneGlobal = null;
        }
        for (final Block block2 : toObfuscate) {
            if (block2 != null && !block2.defaultBlockState().isAir()) {
                for (final BlockState blockState : block2.getStateDefinition().getPossibleStates()) {
                    this.obfuscateGlobal[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(blockState, PaletteResize.noResizeExpected())] = true;
                }
            }
        }
        final EmptyLevelChunk emptyChunk = new EmptyLevelChunk(level, new ChunkPos(0, 0), MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME).getOrThrow(Biomes.PLAINS));
        final BlockPos zeroPos = new BlockPos(0, 0, 0);
        for (int i = 0; i < this.solidGlobal.length; ++i) {
            final BlockState blockState = ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.valueFor(i);
            if (blockState != null) {
                this.solidGlobal[i] = ((blockState.isRedstoneConductor(emptyChunk, zeroPos) && !blockState.is(Blocks.SPAWNER) && !blockState.is(Blocks.BARRIER) && !blockState.is(Blocks.SHULKER_BOX) && !blockState.is(Blocks.SLIME_BLOCK) && !blockState.is(Blocks.MANGROVE_ROOTS)) || (paperWorldConfig.lavaObscures && blockState == Blocks.LAVA.defaultBlockState()));
            }
        }
        this.maxBlockHeightUpdatePosition = this.maxBlockHeight + this.updateRadius - 1;
    }
    
    private int getPresetBlockStatesFullLength() {
        return (this.engineMode == EngineMode.HIDE) ? 1 : this.presetBlockStatesFull.length;
    }
    
    @Override
    public BlockState[] getPresetBlockStates(final Level level, final ChunkPos chunkPos, final int chunkSectionY) {
        final int bottomBlockY = chunkSectionY << 4;
        if (bottomBlockY >= this.maxBlockHeight) {
            return null;
        }
        if (this.engineMode == EngineMode.HIDE) {
            return switch (level.getWorld().getEnvironment()) {
                case NETHER -> this.presetBlockStatesNetherrack;
                case THE_END -> this.presetBlockStatesEndStone;
                default -> (bottomBlockY < 0) ? this.presetBlockStatesDeepslate : this.presetBlockStatesStone;
            };
        }
        return this.presetBlockStates;
    }
    
    @Override
    public boolean shouldModify(final ServerPlayer player, final LevelChunk chunk) {
        return !this.usePermission || !player.getBukkitEntity().hasPermission("paper.antixray.bypass");
    }
    
    @Override
    public ChunkPacketInfoAntiXray getChunkPacketInfo(final ClientboundLevelChunkWithLightPacket chunkPacket, final LevelChunk chunk) {
        return new ChunkPacketInfoAntiXray(chunkPacket, chunk, this);
    }
    
    @Override
    public void modifyBlocks(final ClientboundLevelChunkWithLightPacket chunkPacket, final ChunkPacketInfo<BlockState> chunkPacketInfo) {
        if (!(chunkPacketInfo instanceof ChunkPacketInfoAntiXray)) {
            chunkPacket.setReady(true);
            return;
        }
        if (!Bukkit.isPrimaryThread() && !Thread.currentThread().isVirtual()) {
            MinecraftServer.getServer().scheduleOnMain(() -> this.modifyBlocks(chunkPacket, chunkPacketInfo));
            return;
        }
        final LevelChunk chunk = chunkPacketInfo.getChunk();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        final Level level = chunk.getLevel();
        ((ChunkPacketInfoAntiXray)chunkPacketInfo).setNearbyChunks(level.getChunkIfLoaded(x - 1, z), level.getChunkIfLoaded(x + 1, z), level.getChunkIfLoaded(x, z - 1), level.getChunkIfLoaded(x, z + 1));
        this.executor.execute((Runnable)chunkPacketInfo);
    }
    
    public void obfuscate(final ChunkPacketInfoAntiXray chunkPacketInfoAntiXray) {
        final int[] presetBlockStateBits = this.presetBlockStateBits.get();
        final boolean[] solid = ChunkPacketBlockControllerAntiXray.SOLID.get();
        final boolean[] obfuscate = ChunkPacketBlockControllerAntiXray.OBFUSCATE.get();
        boolean[][] current = ChunkPacketBlockControllerAntiXray.CURRENT.get();
        boolean[][] next = ChunkPacketBlockControllerAntiXray.NEXT.get();
        boolean[][] nextNext = ChunkPacketBlockControllerAntiXray.NEXT_NEXT.get();
        final BitStorageReader bitStorageReader = new BitStorageReader();
        final BitStorageWriter bitStorageWriter = new BitStorageWriter();
        final LevelChunkSection[] nearbyChunkSections = new LevelChunkSection[4];
        final LevelChunk chunk = chunkPacketInfoAntiXray.getChunk();
        final Level level = chunk.getLevel();
        final int maxChunkSectionIndex = Math.min((this.maxBlockHeight >> 4) - chunk.getMinSectionY(), chunk.getSectionsCount()) - 1;
        boolean[] solidTemp = null;
        boolean[] obfuscateTemp = null;
        bitStorageReader.setBuffer(chunkPacketInfoAntiXray.getBuffer());
        bitStorageWriter.setBuffer(chunkPacketInfoAntiXray.getBuffer());
        final int numberOfBlocks = presetBlockStateBits.length;
        final LayeredIntSupplier random = (numberOfBlocks == 1) ? (() -> 0) : ((this.engineMode == EngineMode.OBFUSCATE_LAYER) ? new LayeredIntSupplier(this) {
            private int state;
            private int next;
            
            {
                int nextInt;
                do {
                    nextInt = ThreadLocalRandom.current().nextInt();
                    this.state = nextInt;
                } while (nextInt == 0);
            }
            
            @Override
            public void nextLayer() {
                this.state ^= this.state << 13;
                this.state ^= this.state >>> 17;
                this.state ^= this.state << 5;
                this.next = (int)(Integer.toUnsignedLong(this.state) * numberOfBlocks >>> 32);
            }
            
            @Override
            public int getAsInt() {
                return this.next;
            }
        } : new LayeredIntSupplier(this) {
            private int state;
            
            {
                int nextInt;
                do {
                    nextInt = ThreadLocalRandom.current().nextInt();
                    this.state = nextInt;
                } while (nextInt == 0);
            }
            
            @Override
            public int getAsInt() {
                this.state ^= this.state << 13;
                this.state ^= this.state >>> 17;
                this.state ^= this.state << 5;
                return (int)(Integer.toUnsignedLong(this.state) * numberOfBlocks >>> 32);
            }
        });
        for (int chunkSectionIndex = 0; chunkSectionIndex <= maxChunkSectionIndex; ++chunkSectionIndex) {
            if (chunkPacketInfoAntiXray.isWritten(chunkSectionIndex) && chunkPacketInfoAntiXray.getPresetValues(chunkSectionIndex) != null) {
                int[] presetBlockStateBitsTemp;
                if (chunkPacketInfoAntiXray.getPalette(chunkSectionIndex) instanceof GlobalPalette) {
                    if (this.engineMode == EngineMode.HIDE) {
                        presetBlockStateBitsTemp = switch (level.getWorld().getEnvironment()) {
                            case NETHER -> this.presetBlockStateBitsNetherrackGlobal;
                            case THE_END -> this.presetBlockStateBitsEndStoneGlobal;
                            default -> (chunkSectionIndex + chunk.getMinSectionY() < 0) ? this.presetBlockStateBitsDeepslateGlobal : this.presetBlockStateBitsStoneGlobal;
                        };
                    }
                    else {
                        presetBlockStateBitsTemp = this.presetBlockStateBitsGlobal;
                    }
                }
                else {
                    final BlockState[] presetBlockStatesFull = (chunkPacketInfoAntiXray.getPresetValues(chunkSectionIndex) == this.presetBlockStates) ? this.presetBlockStatesFull : chunkPacketInfoAntiXray.getPresetValues(chunkSectionIndex);
                    presetBlockStateBitsTemp = presetBlockStateBits;
                    for (int i = 0; i < presetBlockStateBitsTemp.length; ++i) {
                        presetBlockStateBitsTemp[i] = chunkPacketInfoAntiXray.getPalette(chunkSectionIndex).idFor(presetBlockStatesFull[i], PaletteResize.noResizeExpected());
                    }
                }
                bitStorageWriter.setIndex(chunkPacketInfoAntiXray.getIndex(chunkSectionIndex));
                if (chunkSectionIndex == 0 || !chunkPacketInfoAntiXray.isWritten(chunkSectionIndex - 1) || chunkPacketInfoAntiXray.getPresetValues(chunkSectionIndex - 1) == null) {
                    bitStorageReader.setBits(chunkPacketInfoAntiXray.getBits(chunkSectionIndex));
                    bitStorageReader.setIndex(chunkPacketInfoAntiXray.getIndex(chunkSectionIndex));
                    solidTemp = this.readPalette(chunkPacketInfoAntiXray.getPalette(chunkSectionIndex), solid, this.solidGlobal);
                    obfuscateTemp = this.readPalette(chunkPacketInfoAntiXray.getPalette(chunkSectionIndex), obfuscate, this.obfuscateGlobal);
                    LevelChunkSection belowChunkSection = null;
                    final boolean skipFirstLayer = chunkSectionIndex == 0 || (belowChunkSection = chunk.getSections()[chunkSectionIndex - 1]) == ChunkPacketBlockControllerAntiXray.EMPTY_SECTION;
                    for (int z = 0; z < 16; ++z) {
                        for (int x = 0; x < 16; ++x) {
                            current[z][x] = true;
                            next[z][x] = (skipFirstLayer || this.isTransparent(belowChunkSection, x, 15, z));
                        }
                    }
                    bitStorageWriter.setBits(0);
                    this.obfuscateLayer(-1, bitStorageReader, bitStorageWriter, solidTemp, obfuscateTemp, presetBlockStateBitsTemp, current, next, nextNext, this.emptyNearbyChunkSections, random);
                }
                bitStorageWriter.setBits(chunkPacketInfoAntiXray.getBits(chunkSectionIndex));
                nearbyChunkSections[0] = ((chunkPacketInfoAntiXray.getNearbyChunks()[0] == null) ? ChunkPacketBlockControllerAntiXray.EMPTY_SECTION : chunkPacketInfoAntiXray.getNearbyChunks()[0].getSections()[chunkSectionIndex]);
                nearbyChunkSections[1] = ((chunkPacketInfoAntiXray.getNearbyChunks()[1] == null) ? ChunkPacketBlockControllerAntiXray.EMPTY_SECTION : chunkPacketInfoAntiXray.getNearbyChunks()[1].getSections()[chunkSectionIndex]);
                nearbyChunkSections[2] = ((chunkPacketInfoAntiXray.getNearbyChunks()[2] == null) ? ChunkPacketBlockControllerAntiXray.EMPTY_SECTION : chunkPacketInfoAntiXray.getNearbyChunks()[2].getSections()[chunkSectionIndex]);
                nearbyChunkSections[3] = ((chunkPacketInfoAntiXray.getNearbyChunks()[3] == null) ? ChunkPacketBlockControllerAntiXray.EMPTY_SECTION : chunkPacketInfoAntiXray.getNearbyChunks()[3].getSections()[chunkSectionIndex]);
                for (int y = 0; y < 15; ++y) {
                    final boolean[][] temp = current;
                    current = next;
                    next = nextNext;
                    nextNext = temp;
                    random.nextLayer();
                    this.obfuscateLayer(y, bitStorageReader, bitStorageWriter, solidTemp, obfuscateTemp, presetBlockStateBitsTemp, current, next, nextNext, nearbyChunkSections, random);
                }
                if (chunkSectionIndex == maxChunkSectionIndex || !chunkPacketInfoAntiXray.isWritten(chunkSectionIndex + 1) || chunkPacketInfoAntiXray.getPresetValues(chunkSectionIndex + 1) == null) {
                    final LevelChunkSection aboveChunkSection;
                    if (chunkSectionIndex != chunk.getSectionsCount() - 1 && (aboveChunkSection = chunk.getSections()[chunkSectionIndex + 1]) != ChunkPacketBlockControllerAntiXray.EMPTY_SECTION) {
                        final boolean[][] temp = current;
                        current = next;
                        next = nextNext;
                        nextNext = temp;
                        for (int z = 0; z < 16; ++z) {
                            for (int x = 0; x < 16; ++x) {
                                if (this.isTransparent(aboveChunkSection, x, 0, z)) {
                                    current[z][x] = true;
                                }
                            }
                        }
                        bitStorageReader.setBits(0);
                        solid[0] = true;
                        random.nextLayer();
                        this.obfuscateLayer(15, bitStorageReader, bitStorageWriter, solid, obfuscateTemp, presetBlockStateBitsTemp, current, next, nextNext, nearbyChunkSections, random);
                    }
                }
                else {
                    bitStorageReader.setBits(chunkPacketInfoAntiXray.getBits(chunkSectionIndex + 1));
                    bitStorageReader.setIndex(chunkPacketInfoAntiXray.getIndex(chunkSectionIndex + 1));
                    solidTemp = this.readPalette(chunkPacketInfoAntiXray.getPalette(chunkSectionIndex + 1), solid, this.solidGlobal);
                    obfuscateTemp = this.readPalette(chunkPacketInfoAntiXray.getPalette(chunkSectionIndex + 1), obfuscate, this.obfuscateGlobal);
                    final boolean[][] temp2 = current;
                    current = next;
                    next = nextNext;
                    nextNext = temp2;
                    random.nextLayer();
                    this.obfuscateLayer(15, bitStorageReader, bitStorageWriter, solidTemp, obfuscateTemp, presetBlockStateBitsTemp, current, next, nextNext, nearbyChunkSections, random);
                }
                bitStorageWriter.flush();
            }
        }
        chunkPacketInfoAntiXray.getChunkPacket().setReady(true);
    }
    
    private void obfuscateLayer(final int y, final BitStorageReader bitStorageReader, final BitStorageWriter bitStorageWriter, final boolean[] solid, final boolean[] obfuscate, final int[] presetBlockStateBits, final boolean[][] current, final boolean[][] next, final boolean[][] nextNext, final LevelChunkSection[] nearbyChunkSections, final IntSupplier random) {
        int bits = bitStorageReader.read();
        final boolean[] array = nextNext[0];
        final int n = 0;
        final boolean b = !solid[bits];
        array[n] = b;
        if (b) {
            bitStorageWriter.skip();
            next[0][1] = true;
            next[1][0] = true;
        }
        else if (current[0][0] || this.isTransparent(nearbyChunkSections[2], 0, y, 15) || this.isTransparent(nearbyChunkSections[0], 15, y, 0)) {
            bitStorageWriter.skip();
        }
        else {
            bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
        }
        if (!obfuscate[bits]) {
            next[0][0] = true;
        }
        for (int x = 1; x < 15; ++x) {
            bits = bitStorageReader.read();
            if (nextNext[0][x] = !solid[bits]) {
                bitStorageWriter.skip();
                next[0][x - 1] = true;
                next[0][x + 1] = true;
                next[1][x] = true;
            }
            else if (current[0][x] || this.isTransparent(nearbyChunkSections[2], x, y, 15)) {
                bitStorageWriter.skip();
            }
            else {
                bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
            }
            if (!obfuscate[bits]) {
                next[0][x] = true;
            }
        }
        bits = bitStorageReader.read();
        if (nextNext[0][15] = !solid[bits]) {
            bitStorageWriter.skip();
            next[0][14] = true;
            next[1][15] = true;
        }
        else if (current[0][15] || this.isTransparent(nearbyChunkSections[2], 15, y, 15) || this.isTransparent(nearbyChunkSections[1], 0, y, 0)) {
            bitStorageWriter.skip();
        }
        else {
            bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
        }
        if (!obfuscate[bits]) {
            next[0][15] = true;
        }
        for (int z = 1; z < 15; ++z) {
            bits = bitStorageReader.read();
            if (nextNext[z][0] = !solid[bits]) {
                bitStorageWriter.skip();
                next[z][1] = true;
                next[z - 1][0] = true;
                next[z + 1][0] = true;
            }
            else if (current[z][0] || this.isTransparent(nearbyChunkSections[0], 15, y, z)) {
                bitStorageWriter.skip();
            }
            else {
                bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
            }
            if (!obfuscate[bits]) {
                next[z][0] = true;
            }
            for (int x2 = 1; x2 < 15; ++x2) {
                bits = bitStorageReader.read();
                if (nextNext[z][x2] = !solid[bits]) {
                    bitStorageWriter.skip();
                    next[z][x2 - 1] = true;
                    next[z][x2 + 1] = true;
                    next[z - 1][x2] = true;
                    next[z + 1][x2] = true;
                }
                else if (current[z][x2]) {
                    bitStorageWriter.skip();
                }
                else {
                    bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
                }
                if (!obfuscate[bits]) {
                    next[z][x2] = true;
                }
            }
            bits = bitStorageReader.read();
            if (nextNext[z][15] = !solid[bits]) {
                bitStorageWriter.skip();
                next[z][14] = true;
                next[z - 1][15] = true;
                next[z + 1][15] = true;
            }
            else if (current[z][15] || this.isTransparent(nearbyChunkSections[1], 0, y, z)) {
                bitStorageWriter.skip();
            }
            else {
                bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
            }
            if (!obfuscate[bits]) {
                next[z][15] = true;
            }
        }
        bits = bitStorageReader.read();
        if (nextNext[15][0] = !solid[bits]) {
            bitStorageWriter.skip();
            next[15][1] = true;
            next[14][0] = true;
        }
        else if (current[15][0] || this.isTransparent(nearbyChunkSections[3], 0, y, 0) || this.isTransparent(nearbyChunkSections[0], 15, y, 15)) {
            bitStorageWriter.skip();
        }
        else {
            bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
        }
        if (!obfuscate[bits]) {
            next[15][0] = true;
        }
        for (int x = 1; x < 15; ++x) {
            bits = bitStorageReader.read();
            if (nextNext[15][x] = !solid[bits]) {
                bitStorageWriter.skip();
                next[15][x - 1] = true;
                next[15][x + 1] = true;
                next[14][x] = true;
            }
            else if (current[15][x] || this.isTransparent(nearbyChunkSections[3], x, y, 0)) {
                bitStorageWriter.skip();
            }
            else {
                bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
            }
            if (!obfuscate[bits]) {
                next[15][x] = true;
            }
        }
        bits = bitStorageReader.read();
        if (nextNext[15][15] = !solid[bits]) {
            bitStorageWriter.skip();
            next[15][14] = true;
            next[14][15] = true;
        }
        else if (current[15][15] || this.isTransparent(nearbyChunkSections[3], 15, y, 0) || this.isTransparent(nearbyChunkSections[1], 0, y, 15)) {
            bitStorageWriter.skip();
        }
        else {
            bitStorageWriter.write(presetBlockStateBits[random.getAsInt()]);
        }
        if (!obfuscate[bits]) {
            next[15][15] = true;
        }
    }
    
    private boolean isTransparent(final LevelChunkSection chunkSection, final int x, final int y, final int z) {
        if (chunkSection == ChunkPacketBlockControllerAntiXray.EMPTY_SECTION) {
            return true;
        }
        try {
            return !this.solidGlobal[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(chunkSection.getBlockState(x, y, z), PaletteResize.noResizeExpected())];
        }
        catch (final MissingPaletteEntryException e) {
            return true;
        }
    }
    
    private boolean[] readPalette(final Palette<BlockState> palette, final boolean[] temp, final boolean[] global) {
        if (palette instanceof GlobalPalette) {
            return global;
        }
        try {
            for (int i = 0; i < palette.getSize(); ++i) {
                temp[i] = global[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(palette.valueFor(i), PaletteResize.noResizeExpected())];
            }
        }
        catch (final MissingPaletteEntryException ex) {}
        return temp;
    }
    
    @Override
    public void onBlockChange(final Level level, final BlockPos blockPos, final BlockState newBlockState, final BlockState oldBlockState, @Block.UpdateFlags final int flags, final int maxUpdateDepth) {
        if (oldBlockState != null && this.solidGlobal[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(oldBlockState, PaletteResize.noResizeExpected())] && !this.solidGlobal[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(newBlockState, PaletteResize.noResizeExpected())] && blockPos.getY() <= this.maxBlockHeightUpdatePosition) {
            this.updateNearbyBlocks(level, blockPos);
        }
    }
    
    @Override
    public void onPlayerLeftClickBlock(final ServerPlayerGameMode serverPlayerGameMode, final BlockPos blockPos, final ServerboundPlayerActionPacket.Action action, final Direction direction, final int worldHeight, final int sequence) {
        if (blockPos.getY() <= this.maxBlockHeightUpdatePosition) {
            this.updateNearbyBlocks(serverPlayerGameMode.level, blockPos);
        }
    }
    
    private void updateNearbyBlocks(final Level level, final BlockPos blockPos) {
        if (this.updateRadius >= 2) {
            BlockPos temp = blockPos.west();
            this.updateBlock(level, temp);
            this.updateBlock(level, temp.west());
            this.updateBlock(level, temp.below());
            this.updateBlock(level, temp.above());
            this.updateBlock(level, temp.north());
            this.updateBlock(level, temp.south());
            this.updateBlock(level, temp = blockPos.east());
            this.updateBlock(level, temp.east());
            this.updateBlock(level, temp.below());
            this.updateBlock(level, temp.above());
            this.updateBlock(level, temp.north());
            this.updateBlock(level, temp.south());
            this.updateBlock(level, temp = blockPos.below());
            this.updateBlock(level, temp.below());
            this.updateBlock(level, temp.north());
            this.updateBlock(level, temp.south());
            this.updateBlock(level, temp = blockPos.above());
            this.updateBlock(level, temp.above());
            this.updateBlock(level, temp.north());
            this.updateBlock(level, temp.south());
            this.updateBlock(level, temp = blockPos.north());
            this.updateBlock(level, temp.north());
            this.updateBlock(level, temp = blockPos.south());
            this.updateBlock(level, temp.south());
        }
        else if (this.updateRadius == 1) {
            this.updateBlock(level, blockPos.west());
            this.updateBlock(level, blockPos.east());
            this.updateBlock(level, blockPos.below());
            this.updateBlock(level, blockPos.above());
            this.updateBlock(level, blockPos.north());
            this.updateBlock(level, blockPos.south());
        }
    }
    
    private void updateBlock(final Level level, final BlockPos blockPos) {
        final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
        if (blockState != null && this.obfuscateGlobal[ChunkPacketBlockControllerAntiXray.GLOBAL_BLOCKSTATE_PALETTE.idFor(blockState, PaletteResize.noResizeExpected())]) {
            ((ServerLevel)level).getChunkSource().blockChanged(blockPos);
        }
    }
    
    static {
        GLOBAL_BLOCKSTATE_PALETTE = new GlobalPalette<BlockState>(Block.BLOCK_STATE_REGISTRY);
        EMPTY_SECTION = null;
        SOLID = ThreadLocal.withInitial(() -> new boolean[Block.BLOCK_STATE_REGISTRY.size()]);
        OBFUSCATE = ThreadLocal.withInitial(() -> new boolean[Block.BLOCK_STATE_REGISTRY.size()]);
        CURRENT = ThreadLocal.withInitial(() -> new boolean[16][16]);
        NEXT = ThreadLocal.withInitial(() -> new boolean[16][16]);
        NEXT_NEXT = ThreadLocal.withInitial(() -> new boolean[16][16]);
    }
    
    @FunctionalInterface
    private interface LayeredIntSupplier extends IntSupplier
    {
        default void nextLayer() {
        }
    }
}
