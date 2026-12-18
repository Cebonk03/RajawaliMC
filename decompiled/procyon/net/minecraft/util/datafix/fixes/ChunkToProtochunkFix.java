// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.nio.ByteBuffer;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import java.util.stream.IntStream;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.List;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Arrays;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ChunkToProtochunkFix extends DataFix
{
    private static final int NUM_SECTIONS = 16;
    
    public ChunkToProtochunkFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        return this.writeFixAndRead("ChunkToProtoChunkFix", this.getInputSchema().getType(References.CHUNK), this.getOutputSchema().getType(References.CHUNK), dynamic -> dynamic.update("Level", ChunkToProtochunkFix::fixChunkData));
    }
    
    private static <T> Dynamic<T> fixChunkData(final Dynamic<T> chunkData) {
        final boolean _boolean = chunkData.get("TerrainPopulated").asBoolean(false);
        final boolean flag = chunkData.get("LightPopulated").asNumber().result().isEmpty() || chunkData.get("LightPopulated").asBoolean(false);
        String string;
        if (_boolean) {
            if (flag) {
                string = "mobs_spawned";
            }
            else {
                string = "decorated";
            }
        }
        else {
            string = "carved";
        }
        return (Dynamic<T>)repackTicks(repackBiomes((Dynamic<Object>)chunkData)).set("Status", chunkData.createString(string)).set("hasLegacyStructureData", chunkData.createBoolean(true));
    }
    
    private static <T> Dynamic<T> repackBiomes(final Dynamic<T> dynamic) {
        return dynamic.update("Biomes", dynamic1 -> DataFixUtils.orElse(dynamic1.asByteBufferOpt().result().map(byteBuffer -> {
            final int[] ints = new int[256];
            for (int i = 0; i < ints.length; ++i) {
                if (i < byteBuffer.capacity()) {
                    ints[i] = (byteBuffer.get(i) & 0xFF);
                }
            }
            return dynamic.createIntList(Arrays.stream(ints));
        }), dynamic1));
    }
    
    private static <T> Dynamic<T> repackTicks(final Dynamic<T> dynamic) {
        return DataFixUtils.orElse(dynamic.get("TileTicks").asStreamOpt().result().map(stream -> {
            final List<ShortList> list = IntStream.range(0, 16).mapToObj(i -> new ShortArrayList()).collect((Collector<? super Object, ?, List<ShortList>>)Collectors.toList());
            stream.forEach(dynamic1 -> {
                final int _int = dynamic1.get("x").asInt(0);
                final int _int2 = dynamic1.get("y").asInt(0);
                final int _int3 = dynamic1.get("z").asInt(0);
                final short s = packOffsetCoordinates(_int, _int2, _int3);
                list.get(_int2 >> 4).add(s);
                return;
            });
            return dynamic.remove("TileTicks").set("ToBeTicked", dynamic.createList(list.stream().map(list1 -> dynamic.createList(list1.intStream().mapToObj(i -> dynamic.createShort((short)i))))));
        }), dynamic);
    }
    
    private static short packOffsetCoordinates(final int x, final int y, final int z) {
        return (short)((x & 0xF) | (y & 0xF) << 4 | (z & 0xF) << 8);
    }
}
