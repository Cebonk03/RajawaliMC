/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.slf4j.Logger;

public class Heightmap {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Predicate<BlockState> NOT_AIR = state -> !state.isAir();
    static final Predicate<BlockState> MATERIAL_MOTION_BLOCKING = BlockBehaviour.BlockStateBase::blocksMotion;
    private final BitStorage data;
    public final Predicate<BlockState> isOpaque;
    private final ChunkAccess chunk;
    private static transient /* synthetic */ String wZUcGEuIdF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Heightmap(ChunkAccess chunk, Types type) {
        this.isOpaque = type.isOpaque();
        this.chunk = chunk;
        int i = Mth.ceillog2(chunk.getHeight() + 1);
        this.data = new SimpleBitStorage(i, 256);
    }

    public static void primeHeightmaps(ChunkAccess chunk, Set<Types> types) {
        if (!types.isEmpty()) {
            int size = types.size();
            ObjectArrayList list = new ObjectArrayList(size);
            Iterator objectListIterator = list.iterator();
            int i = chunk.getHighestSectionPosition() + 16;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i1 = 0; i1 < 16; ++i1) {
                block1: for (int i2 = 0; i2 < 16; ++i2) {
                    for (Types types1 : types) {
                        list.add(chunk.getOrCreateHeightmapUnprimed(types1));
                    }
                    for (int i3 = i - 1; i3 >= chunk.getMinY(); --i3) {
                        mutableBlockPos.set(i1, i3, i2);
                        BlockState blockState = chunk.getBlockState(mutableBlockPos);
                        if (blockState.is(Blocks.AIR)) continue;
                        while (objectListIterator.hasNext()) {
                            Heightmap heightmap = (Heightmap)objectListIterator.next();
                            if (!heightmap.isOpaque.test(blockState)) continue;
                            heightmap.setHeight(i1, i2, i3 + 1);
                            objectListIterator.remove();
                        }
                        if (list.isEmpty()) continue block1;
                        objectListIterator.back(size);
                    }
                }
            }
        }
    }

    public boolean update(int x, int y, int z, BlockState state) {
        int firstAvailable = this.getFirstAvailable(x, z);
        if (y <= firstAvailable - 2) {
            return false;
        }
        if (this.isOpaque.test(state)) {
            if (y >= firstAvailable) {
                this.setHeight(x, z, y + 1);
                return true;
            }
        } else if (firstAvailable - 1 == y) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = y - 1; i >= this.chunk.getMinY(); --i) {
                mutableBlockPos.set(x, i, z);
                if (!this.isOpaque.test(this.chunk.getBlockState(mutableBlockPos))) continue;
                this.setHeight(x, z, i + 1);
                return true;
            }
            this.setHeight(x, z, this.chunk.getMinY());
            return true;
        }
        return false;
    }

    public int getFirstAvailable(int x, int z) {
        return this.getFirstAvailable(Heightmap.getIndex(x, z));
    }

    public int getHighestTaken(int x, int z) {
        return this.getFirstAvailable(Heightmap.getIndex(x, z)) - 1;
    }

    private int getFirstAvailable(int index) {
        return this.data.get(index) + this.chunk.getMinY();
    }

    public void setHeight(int x, int z, int value) {
        this.data.set(Heightmap.getIndex(x, z), value - this.chunk.getMinY());
    }

    public void setRawData(ChunkAccess chunk, Types type, long[] data) {
        long[] raw = this.data.getRaw();
        if (raw.length == data.length) {
            System.arraycopy(data, 0, raw, 0, data.length);
        } else {
            LOGGER.warn("Ignoring heightmap data for chunk {}, size does not match; expected: {}, got: {}", chunk.getPos(), raw.length, data.length);
            Heightmap.primeHeightmaps(chunk, EnumSet.of(type));
        }
    }

    public long[] getRawData() {
        return this.data.getRaw();
    }

    private static int getIndex(int x, int z) {
        return x + z * 16;
    }

    public static enum Types implements StringRepresentable
    {
        WORLD_SURFACE_WG(0, "WORLD_SURFACE_WG", Usage.WORLDGEN, NOT_AIR),
        WORLD_SURFACE(1, "WORLD_SURFACE", Usage.CLIENT, NOT_AIR),
        OCEAN_FLOOR_WG(2, "OCEAN_FLOOR_WG", Usage.WORLDGEN, MATERIAL_MOTION_BLOCKING),
        OCEAN_FLOOR(3, "OCEAN_FLOOR", Usage.LIVE_WORLD, MATERIAL_MOTION_BLOCKING),
        MOTION_BLOCKING(4, "MOTION_BLOCKING", Usage.CLIENT, state -> state.blocksMotion() || !state.getFluidState().isEmpty()),
        MOTION_BLOCKING_NO_LEAVES(5, "MOTION_BLOCKING_NO_LEAVES", Usage.CLIENT, state -> (state.blocksMotion() || !state.getFluidState().isEmpty()) && !(state.getBlock() instanceof LeavesBlock));

        public static final Codec<Types> CODEC;
        private static final IntFunction<Types> BY_ID;
        public static final StreamCodec<ByteBuf, Types> STREAM_CODEC;
        private final int id;
        private final String serializationKey;
        private final Usage usage;
        private final Predicate<BlockState> isOpaque;

        private Types(int id, String serializationKey, Usage usage, Predicate<BlockState> isOpaque) {
            this.id = id;
            this.serializationKey = serializationKey;
            this.usage = usage;
            this.isOpaque = isOpaque;
        }

        public String getSerializationKey() {
            return this.serializationKey;
        }

        public boolean sendToClient() {
            return this.usage == Usage.CLIENT;
        }

        public boolean keepAfterWorldgen() {
            return this.usage != Usage.WORLDGEN;
        }

        public Predicate<BlockState> isOpaque() {
            return this.isOpaque;
        }

        @Override
        public String getSerializedName() {
            return this.serializationKey;
        }

        static {
            CODEC = StringRepresentable.fromEnum(Types::values);
            BY_ID = ByIdMap.continuous(types -> types.id, Types.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, types -> types.id);
        }
    }

    public static enum Usage {
        WORLDGEN,
        LIVE_WORLD,
        CLIENT;

    }
}

