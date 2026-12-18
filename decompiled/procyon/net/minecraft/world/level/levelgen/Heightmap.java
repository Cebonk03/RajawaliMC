// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.level.block.LeavesBlock;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.logging.LogUtils;
import java.util.EnumSet;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Set;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import org.slf4j.Logger;

public class Heightmap
{
    private static final Logger LOGGER;
    static final Predicate<BlockState> NOT_AIR;
    static final Predicate<BlockState> MATERIAL_MOTION_BLOCKING;
    private final BitStorage data;
    public final Predicate<BlockState> isOpaque;
    private final ChunkAccess chunk;
    
    public Heightmap(final ChunkAccess chunk, final Types type) {
        this.isOpaque = type.isOpaque();
        this.chunk = chunk;
        final int i = Mth.ceillog2(chunk.getHeight() + 1);
        this.data = new SimpleBitStorage(i, 256);
    }
    
    public static void primeHeightmaps(final ChunkAccess chunk, final Set<Types> types) {
        if (!types.isEmpty()) {
            final int size = types.size();
            final ObjectList<Heightmap> list = new ObjectArrayList<Heightmap>(size);
            final ObjectListIterator<Heightmap> objectListIterator = list.iterator();
            final int i = chunk.getHighestSectionPosition() + 16;
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i2 = 0; i2 < 16; ++i2) {
                for (int i3 = 0; i3 < 16; ++i3) {
                    for (final Types types2 : types) {
                        list.add(chunk.getOrCreateHeightmapUnprimed(types2));
                    }
                    for (int i4 = i - 1; i4 >= chunk.getMinY(); --i4) {
                        mutableBlockPos.set(i2, i4, i3);
                        final BlockState blockState = chunk.getBlockState(mutableBlockPos);
                        if (!blockState.is(Blocks.AIR)) {
                            while (objectListIterator.hasNext()) {
                                final Heightmap heightmap = objectListIterator.next();
                                if (heightmap.isOpaque.test(blockState)) {
                                    heightmap.setHeight(i2, i3, i4 + 1);
                                    objectListIterator.remove();
                                }
                            }
                            if (list.isEmpty()) {
                                break;
                            }
                            objectListIterator.back(size);
                        }
                    }
                }
            }
        }
    }
    
    public boolean update(final int x, final int y, final int z, final BlockState state) {
        final int firstAvailable = this.getFirstAvailable(x, z);
        if (y <= firstAvailable - 2) {
            return false;
        }
        if (this.isOpaque.test(state)) {
            if (y >= firstAvailable) {
                this.setHeight(x, z, y + 1);
                return true;
            }
        }
        else if (firstAvailable - 1 == y) {
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = y - 1; i >= this.chunk.getMinY(); --i) {
                mutableBlockPos.set(x, i, z);
                if (this.isOpaque.test(this.chunk.getBlockState(mutableBlockPos))) {
                    this.setHeight(x, z, i + 1);
                    return true;
                }
            }
            this.setHeight(x, z, this.chunk.getMinY());
            return true;
        }
        return false;
    }
    
    public int getFirstAvailable(final int x, final int z) {
        return this.getFirstAvailable(getIndex(x, z));
    }
    
    public int getHighestTaken(final int x, final int z) {
        return this.getFirstAvailable(getIndex(x, z)) - 1;
    }
    
    private int getFirstAvailable(final int index) {
        return this.data.get(index) + this.chunk.getMinY();
    }
    
    public void setHeight(final int x, final int z, final int value) {
        this.data.set(getIndex(x, z), value - this.chunk.getMinY());
    }
    
    public void setRawData(final ChunkAccess chunk, final Types type, final long[] data) {
        final long[] raw = this.data.getRaw();
        if (raw.length == data.length) {
            System.arraycopy(data, 0, raw, 0, data.length);
        }
        else {
            Heightmap.LOGGER.warn("Ignoring heightmap data for chunk {}, size does not match; expected: {}, got: {}", chunk.getPos(), raw.length, data.length);
            primeHeightmaps(chunk, EnumSet.of(type));
        }
    }
    
    public long[] getRawData() {
        return this.data.getRaw();
    }
    
    private static int getIndex(final int x, final int z) {
        return x + z * 16;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        NOT_AIR = (state -> !state.isAir());
        MATERIAL_MOTION_BLOCKING = BlockBehaviour.BlockStateBase::blocksMotion;
    }
    
    public enum Types implements StringRepresentable
    {
        WORLD_SURFACE_WG(0, "WORLD_SURFACE_WG", Usage.WORLDGEN, Heightmap.NOT_AIR), 
        WORLD_SURFACE(1, "WORLD_SURFACE", Usage.CLIENT, Heightmap.NOT_AIR), 
        OCEAN_FLOOR_WG(2, "OCEAN_FLOOR_WG", Usage.WORLDGEN, Heightmap.MATERIAL_MOTION_BLOCKING), 
        OCEAN_FLOOR(3, "OCEAN_FLOOR", Usage.LIVE_WORLD, Heightmap.MATERIAL_MOTION_BLOCKING), 
        MOTION_BLOCKING(4, "MOTION_BLOCKING", Usage.CLIENT, state -> state.blocksMotion() || !state.getFluidState().isEmpty()), 
        MOTION_BLOCKING_NO_LEAVES(5, "MOTION_BLOCKING_NO_LEAVES", Usage.CLIENT, state -> (state.blocksMotion() || !state.getFluidState().isEmpty()) && !(state.getBlock() instanceof LeavesBlock));
        
        public static final Codec<Types> CODEC;
        private static final IntFunction<Types> BY_ID;
        public static final StreamCodec<ByteBuf, Types> STREAM_CODEC;
        private final int id;
        private final String serializationKey;
        private final Usage usage;
        private final Predicate<BlockState> isOpaque;
        
        private Types(final int id, final String serializationKey, final Usage usage, final Predicate<BlockState> isOpaque) {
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
            BY_ID = ByIdMap.continuous(types -> types.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Types.BY_ID, types -> types.id);
        }
    }
    
    public enum Usage
    {
        WORLDGEN, 
        LIVE_WORLD, 
        CLIENT;
    }
}
