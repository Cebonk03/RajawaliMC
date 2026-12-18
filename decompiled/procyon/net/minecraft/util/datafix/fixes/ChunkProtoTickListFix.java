// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.util.stream.Stream;
import java.util.function.Supplier;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.google.common.base.Suppliers;
import java.util.Collections;
import java.util.function.Function;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import org.apache.commons.lang3.mutable.MutableInt;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DataFix;

public class ChunkProtoTickListFix extends DataFix
{
    private static final int SECTION_WIDTH = 16;
    private static final ImmutableSet<String> ALWAYS_WATERLOGGED;
    
    public ChunkProtoTickListFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        final OpticFinder<?> opticFinder3 = ((List.ListType)opticFinder2.type()).getElement().finder();
        final OpticFinder<?> opticFinder4 = opticFinder3.type().findField("block_states");
        final OpticFinder<?> opticFinder5 = opticFinder3.type().findField("biomes");
        final OpticFinder<?> opticFinder6 = opticFinder4.type().findField("palette");
        final OpticFinder<?> opticFinder7 = opticFinder.type().findField("TileTicks");
        return this.fixTypeEverywhereTyped("ChunkProtoTickListFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> {
            Dynamic<?> dynamic3 = null;
            typed1 = typed1.update((OpticFinder)DSL.remainderFinder(), dynamic3 -> DataFixUtils.orElse(dynamic3.get("LiquidTicks").result().map(dynamic4 -> dynamic3.set("fluid_ticks", dynamic4).remove("LiquidTicks")), dynamic3));
            final Dynamic<?> dynamic = (Dynamic<?>)typed1.get((OpticFinder)DSL.remainderFinder());
            final MutableInt mutableInt = new MutableInt();
            final Int2ObjectMap<Supplier<PoorMansPalettedContainer>> map = (Int2ObjectMap<Supplier<PoorMansPalettedContainer>>)new Int2ObjectArrayMap();
            int _int2 = 0;
            typed1.getOptionalTyped(opticFinder1).ifPresent(typed2 -> typed2.getAllTyped(opticFinder2).forEach(typed3 -> {
                final Dynamic<?> dynamic5 = (Dynamic<?>)typed3.get((OpticFinder)DSL.remainderFinder());
                final int _int3 = dynamic5.get("Y").asInt(Integer.MAX_VALUE);
                if (_int3 != Integer.MAX_VALUE) {
                    if (typed3.getOptionalTyped(opticFinder4).isPresent()) {
                        mutableInt.setValue(Math.min(_int3, mutableInt.intValue()));
                    }
                    typed3.getOptionalTyped(opticFinder3).ifPresent(typed4 -> map.put(_int2, Suppliers.memoize(() -> {
                        final java.util.List<? extends Dynamic<?>> list = typed4.getOptionalTyped(opticFinder5).map(typed5 -> typed5.write().result().map(dynamic4 -> dynamic4.asList(Function.identity())).orElse(Collections.emptyList())).orElse(Collections.emptyList());
                        final long[] longs = ((Dynamic)typed4.get((OpticFinder)DSL.remainderFinder())).get("data").asLongStream().toArray();
                        return new PoorMansPalettedContainer(list, longs);
                    })));
                }
            }));
            final byte b = mutableInt.byteValue();
            typed1 = typed1.update((OpticFinder)DSL.remainderFinder(), dynamic3 -> dynamic3.update("yPos", dynamic4 -> dynamic4.createByte(b)));
            if (!typed1.getOptionalTyped(opticFinder6).isPresent() && !dynamic.get("fluid_ticks").result().isPresent()) {
                final int _int = dynamic.get("xPos").asInt(0);
                _int2 = dynamic.get("zPos").asInt(0);
                final Dynamic<?> dynamic2 = this.makeTickList(dynamic, map, b, _int, _int2, "LiquidsToBeTicked", ChunkProtoTickListFix::getLiquid);
                dynamic3 = this.makeTickList(dynamic, map, b, _int, _int2, "ToBeTicked", ChunkProtoTickListFix::getBlock);
                final Optional<? extends Pair<? extends Typed<?>, ?>> optional = opticFinder6.type().readTyped(dynamic3).result();
                if (optional.isPresent()) {
                    typed1 = typed1.set(opticFinder6, (Typed)((Pair)optional.get()).getFirst());
                }
                return typed1.update((OpticFinder)DSL.remainderFinder(), dynamic3 -> dynamic3.remove("ToBeTicked").remove("LiquidsToBeTicked").set("fluid_ticks", dynamic1));
            }
            else {
                return typed1;
            }
        }));
    }
    
    private Dynamic<?> makeTickList(final Dynamic<?> data, final Int2ObjectMap<Supplier<PoorMansPalettedContainer>> palette, final byte y, final int x, final int z, final String name, final Function<Dynamic<?>, String> idGetter) {
        Stream<Dynamic<?>> stream = Stream.empty();
        final java.util.List<? extends Dynamic<?>> list = data.get(name).asList((Function<Dynamic<?>, ? extends Dynamic<?>>)Function.identity());
        for (int i = 0; i < list.size(); ++i) {
            final int i2 = i + y;
            final Supplier<PoorMansPalettedContainer> supplier = palette.get(i2);
            final Stream<? extends Dynamic<?>> stream2 = ((Dynamic)list.get(i)).asStream().mapToInt(dynamic -> dynamic.asShort((short)(-1))).filter(i2 -> i2 > 0).mapToObj(i2 -> this.createTick(data, supplier, x, i1, z, i2, idGetter));
            stream = Stream.concat((Stream<? extends Dynamic<?>>)stream, stream2);
        }
        return data.createList(stream);
    }
    
    private static String getBlock(final Dynamic<?> data) {
        return (data != null) ? data.get("Name").asString("minecraft:air") : "minecraft:air";
    }
    
    private static String getLiquid(final Dynamic<?> data) {
        if (data == null) {
            return "minecraft:empty";
        }
        final String string = data.get("Name").asString("");
        if ("minecraft:water".equals(string)) {
            return (data.get("Properties").get("level").asInt(0) == 0) ? "minecraft:water" : "minecraft:flowing_water";
        }
        if ("minecraft:lava".equals(string)) {
            return (data.get("Properties").get("level").asInt(0) == 0) ? "minecraft:lava" : "minecraft:flowing_lava";
        }
        return (!ChunkProtoTickListFix.ALWAYS_WATERLOGGED.contains(string) && !data.get("Properties").get("waterlogged").asBoolean(false)) ? "minecraft:empty" : "minecraft:water";
    }
    
    private Dynamic<?> createTick(final Dynamic<?> data, final Supplier<PoorMansPalettedContainer> palette, final int x, final int y, final int z, final int index, final Function<Dynamic<?>, String> idGetter) {
        final int i = index & 0xF;
        final int i2 = index >>> 4 & 0xF;
        final int i3 = index >>> 8 & 0xF;
        final String string = idGetter.apply((palette != null) ? palette.get().get(i, i2, i3) : null);
        return data.createMap(ImmutableMap.builder().put(data.createString("i"), data.createString(string)).put(data.createString("x"), data.createInt(x * 16 + i)).put(data.createString("y"), data.createInt(y * 16 + i2)).put(data.createString("z"), data.createInt(z * 16 + i3)).put(data.createString("t"), data.createInt(0)).put(data.createString("p"), data.createInt(0)).build());
    }
    
    static {
        ALWAYS_WATERLOGGED = ImmutableSet.of("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    }
    
    public static final class PoorMansPalettedContainer
    {
        private static final long SIZE_BITS = 4L;
        private final java.util.List<? extends Dynamic<?>> palette;
        private final long[] data;
        private final int bits;
        private final long mask;
        private final int valuesPerLong;
        
        public PoorMansPalettedContainer(final java.util.List<? extends Dynamic<?>> palette, final long[] data) {
            this.palette = palette;
            this.data = data;
            this.bits = Math.max(4, ChunkHeightAndBiomeFix.ceillog2(palette.size()));
            this.mask = (1L << this.bits) - 1L;
            this.valuesPerLong = (char)(64 / this.bits);
        }
        
        public Dynamic<?> get(final int x, final int y, final int z) {
            final int size = this.palette.size();
            if (size < 1) {
                return null;
            }
            if (size == 1) {
                return (Dynamic)this.palette.getFirst();
            }
            final int index = this.getIndex(x, y, z);
            final int i = index / this.valuesPerLong;
            if (i >= 0 && i < this.data.length) {
                final long l = this.data[i];
                final int i2 = (index - i * this.valuesPerLong) * this.bits;
                final int i3 = (int)(l >> i2 & this.mask);
                return (i3 >= 0 && i3 < size) ? ((Dynamic)this.palette.get(i3)) : null;
            }
            return null;
        }
        
        private int getIndex(final int x, final int y, final int z) {
            return (y << 4 | z) << 4 | x;
        }
        
        public java.util.List<? extends Dynamic<?>> palette() {
            return this.palette;
        }
        
        public long[] data() {
            return this.data;
        }
    }
}
