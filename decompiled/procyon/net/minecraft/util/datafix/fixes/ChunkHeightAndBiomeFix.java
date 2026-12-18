// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.HashSet;
import com.mojang.datafixers.Typed;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.stream.LongStream;
import java.util.BitSet;
import net.minecraft.SharedConstants;
import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.Collection;
import com.mojang.serialization.OptionalDynamic;
import it.unimi.dsi.fastutil.ints.IntSet;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.Util;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.List;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.function.Supplier;
import org.apache.commons.lang3.mutable.MutableObject;
import com.google.common.collect.Sets;
import java.util.stream.Stream;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.mutable.MutableBoolean;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class ChunkHeightAndBiomeFix extends DataFix
{
    public static final String DATAFIXER_CONTEXT_TAG = "__context";
    private static final String NAME = "ChunkHeightAndBiomeFix";
    private static final int OLD_SECTION_COUNT = 16;
    private static final int NEW_SECTION_COUNT = 24;
    private static final int NEW_MIN_SECTION_Y = -4;
    public static final int BLOCKS_PER_SECTION = 4096;
    private static final int LONGS_PER_SECTION = 64;
    private static final int HEIGHTMAP_BITS = 9;
    private static final long HEIGHTMAP_MASK = 511L;
    private static final int HEIGHTMAP_OFFSET = 64;
    private static final String[] HEIGHTMAP_TYPES;
    private static final Set<String> STATUS_IS_OR_AFTER_SURFACE;
    private static final Set<String> STATUS_IS_OR_AFTER_NOISE;
    private static final Set<String> BLOCKS_BEFORE_FEATURE_STATUS;
    private static final int BIOME_CONTAINER_LAYER_SIZE = 16;
    private static final int BIOME_CONTAINER_SIZE = 64;
    private static final int BIOME_CONTAINER_TOP_LAYER_OFFSET = 1008;
    public static final String DEFAULT_BIOME = "minecraft:plains";
    private static final Int2ObjectMap<String> BIOMES_BY_ID;
    
    public ChunkHeightAndBiomeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        final Schema outputSchema = this.getOutputSchema();
        final Type<?> type2 = outputSchema.getType(References.CHUNK);
        final Type<?> type3 = type2.findField("Level").type();
        final Type<?> type4 = type3.findField("Sections").type();
        return this.fixTypeEverywhereTyped("ChunkHeightAndBiomeFix", type, type2, typed -> typed.updateTyped(opticFinder, type2, typed1 -> {
            final Dynamic<?> dynamic = (Dynamic<?>)typed1.get((OpticFinder)DSL.remainderFinder());
            final OptionalDynamic<?> optionalDynamic = ((Dynamic)typed.get((OpticFinder)DSL.remainderFinder())).get("__context");
            final String string = optionalDynamic.get("dimension").asString().result().orElse("");
            final String string2 = optionalDynamic.get("generator").asString().result().orElse("");
            final boolean flag = "minecraft:overworld".equals(string);
            final MutableBoolean mutableBoolean = new MutableBoolean();
            final int i = flag ? -4 : 0;
            final Dynamic<?>[] biomeContainers = getBiomeContainers(dynamic, flag, i, mutableBoolean);
            Dynamic<?> dynamic2 = makePalettedContainer(dynamic.createList(Stream.of(dynamic.createMap(ImmutableMap.of(dynamic.createString("Name"), dynamic.createString("minecraft:air"))))));
            final Set<String> set = (Set<String>)Sets.newHashSet();
            final MutableObject<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>> mutableObject = new MutableObject<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>>(() -> null);
            typed1 = typed1.updateTyped(opticFinder1, type3, typed2 -> {
                final IntSet set2 = new IntOpenHashSet();
                final Dynamic<?> dynamic3 = typed2.write().result().orElseThrow(() -> new IllegalStateException("Malformed Chunk.Level.Sections"));
                Dynamic<?> dynamic4 = null;
                Dynamic<?> dynamic5 = null;
                final List<Dynamic<?>> list = dynamic3.asStream().map(dynamic4 -> {
                    final int _int = dynamic4.get("Y").asInt(0);
                    Dynamic<?> dynamic8 = null;
                    final Dynamic<?> dynamic7 = DataFixUtils.orElse(dynamic4.get("Palette").result().flatMap(dynamic7 -> {
                        dynamic7.asStream().map(dynamic8 -> dynamic8.get("Name").asString("minecraft:air"));
                        Objects.requireNonNull(set);
                        final Stream stream;
                        stream.forEach(set::add);
                        return dynamic4.get("BlockStates").result().map(dynamic8 -> makeOptimizedPalettedContainer(dynamic7, dynamic8));
                    }), dynamic1);
                    dynamic8 = dynamic4;
                    final int i4 = _int - i;
                    if (i4 >= 0 && i4 < biomeContainers.length) {
                        dynamic8 = dynamic4.set("biomes", biomeContainers[i4]);
                    }
                    set1.add(_int);
                    if (dynamic4.get("Y").asInt(Integer.MAX_VALUE) == 0) {
                        mutableObject.setValue(() -> {
                            final List<? extends Dynamic<?>> list2 = dynamic5.get("palette").asList(Function.identity());
                            final long[] longs = dynamic5.get("data").asLongStream().toArray();
                            return new ChunkProtoTickListFix.PoorMansPalettedContainer(list2, longs);
                        });
                    }
                    return dynamic8.set("block_states", dynamic7).remove("Palette").remove("BlockStates");
                }).collect((Collector<? super Object, ?, List<Dynamic<?>>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
                for (int i2 = 0; i2 < biomeContainers.length; ++i2) {
                    final int i3 = i2 + i;
                    if (set2.add(i3)) {
                        dynamic4 = dynamic.createMap(Map.of(dynamic.createString("Y"), dynamic.createInt(i3)));
                        dynamic5 = dynamic4.set("block_states", dynamic1);
                        final Dynamic<?> dynamic6 = dynamic5.set("biomes", biomeContainers[i2]);
                        list.add(dynamic6);
                    }
                }
                return Util.readTypedOrThrow((Type<Object>)type3, dynamic.createList(list.stream()));
            });
            return typed1.update((OpticFinder)DSL.remainderFinder(), dynamic2 -> {
                if (flag) {
                    dynamic2 = this.predictChunkStatusBeforeSurface(dynamic2, set);
                }
                return updateChunkTag(dynamic2, flag, mutableBoolean.booleanValue(), "minecraft:noise".equals(string1), (Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>)mutableObject.get());
            });
        }));
    }
    
    private Dynamic<?> predictChunkStatusBeforeSurface(final Dynamic<?> data, final Set<String> blockPalette) {
        return data.update("Status", dynamic -> {
            final String string = dynamic.asString("empty");
            if (ChunkHeightAndBiomeFix.STATUS_IS_OR_AFTER_SURFACE.contains(string)) {
                return dynamic;
            }
            else {
                blockPalette.remove("minecraft:air");
                final boolean flag = !blockPalette.isEmpty();
                blockPalette.removeAll(ChunkHeightAndBiomeFix.BLOCKS_BEFORE_FEATURE_STATUS);
                final boolean flag2 = !blockPalette.isEmpty();
                if (flag2) {
                    return dynamic.createString("liquid_carvers");
                }
                else if ("noise".equals(string) || flag) {
                    return dynamic.createString("noise");
                }
                else {
                    return "biomes".equals(string) ? dynamic.createString("structure_references") : dynamic;
                }
            }
        });
    }
    
    private static Dynamic<?>[] getBiomeContainers(final Dynamic<?> data, final boolean overworld, final int lowestY, final MutableBoolean isTallChunk) {
        final Dynamic<?>[] dynamics = new Dynamic[overworld ? 24 : 16];
        final int[] ints = data.get("Biomes").asIntStreamOpt().result().map((Function<? super IntStream, ? extends int[]>)IntStream::toArray).orElse(null);
        if (ints != null && ints.length == 1536) {
            isTallChunk.setValue(true);
            for (int i = 0; i < 24; ++i) {
                final int i2 = i;
                final int i3;
                dynamics[i] = makeBiomeContainer(data, i3 -> getOldBiome(ints, i1 * 64 + i3));
            }
        }
        else if (ints != null && ints.length == 1024) {
            int i3 = 0;
            for (int i = 0; i < 16; ++i) {
                final int i2 = i - lowestY;
                final int f_i = i;
                dynamics[i2] = makeBiomeContainer(data, i3 -> getOldBiome(ints, f_i * 64 + i3));
            }
            if (overworld) {
                final Dynamic<?> dynamic = makeBiomeContainer(data, i3 -> getOldBiome(ints, i3 % 16));
                final Dynamic<?> dynamic2 = makeBiomeContainer(data, i3 -> getOldBiome(ints, i3 % 16 + 1008));
                for (i3 = 0; i3 < 4; ++i3) {
                    dynamics[i3] = dynamic;
                }
                for (i3 = 20; i3 < 24; ++i3) {
                    dynamics[i3] = dynamic2;
                }
            }
        }
        else {
            Arrays.fill(dynamics, makePalettedContainer(data.createList(Stream.of(data.createString("minecraft:plains")))));
        }
        return dynamics;
    }
    
    private static int getOldBiome(final int[] biomes, final int index) {
        return biomes[index] & 0xFF;
    }
    
    private static Dynamic<?> updateChunkTag(Dynamic<?> chunkTag, final boolean overworld, final boolean isTallChunk, final boolean isNoiseGenerator, final Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer> paletteSupplier) {
        chunkTag = chunkTag.remove("Biomes");
        if (!overworld) {
            return updateCarvingMasks(chunkTag, 16, 0);
        }
        if (isTallChunk) {
            return updateCarvingMasks(chunkTag, 24, 0);
        }
        chunkTag = updateHeightmaps(chunkTag);
        chunkTag = addPaddingEntries(chunkTag, "LiquidsToBeTicked");
        chunkTag = addPaddingEntries(chunkTag, "PostProcessing");
        chunkTag = addPaddingEntries(chunkTag, "ToBeTicked");
        chunkTag = updateCarvingMasks(chunkTag, 24, 4);
        chunkTag = chunkTag.update("UpgradeData", ChunkHeightAndBiomeFix::shiftUpgradeData);
        if (!isNoiseGenerator) {
            return chunkTag;
        }
        final Optional<? extends Dynamic<?>> optional = chunkTag.get("Status").result();
        if (optional.isPresent()) {
            final Dynamic<?> dynamic = (Dynamic<?>)optional.get();
            final String string = dynamic.asString("");
            if (!"empty".equals(string)) {
                chunkTag = chunkTag.set("blending_data", chunkTag.createMap(ImmutableMap.of(chunkTag.createString("old_noise"), chunkTag.createBoolean(ChunkHeightAndBiomeFix.STATUS_IS_OR_AFTER_NOISE.contains(string)))));
                if (!SharedConstants.DEBUG_DISABLE_BELOW_ZERO_RETROGENERATION) {
                    final ChunkProtoTickListFix.PoorMansPalettedContainer poorMansPalettedContainer = paletteSupplier.get();
                    if (poorMansPalettedContainer != null) {
                        final BitSet bitSet = new BitSet(256);
                        boolean flag = string.equals("noise");
                        for (int i = 0; i < 16; ++i) {
                            for (int i2 = 0; i2 < 16; ++i2) {
                                final Dynamic<?> dynamic2 = poorMansPalettedContainer.get(i2, 0, i);
                                final boolean flag2 = dynamic2 != null && "minecraft:bedrock".equals(dynamic2.get("Name").asString(""));
                                final boolean flag3 = dynamic2 != null && "minecraft:air".equals(dynamic2.get("Name").asString(""));
                                if (flag3) {
                                    bitSet.set(i * 16 + i2);
                                }
                                flag |= flag2;
                            }
                        }
                        if (flag && bitSet.cardinality() != bitSet.size()) {
                            final Dynamic<?> dynamic3 = "full".equals(string) ? chunkTag.createString("heightmaps") : dynamic;
                            chunkTag = chunkTag.set("below_zero_retrogen", chunkTag.createMap(ImmutableMap.of(chunkTag.createString("target_status"), dynamic3, chunkTag.createString("missing_bedrock"), chunkTag.createLongList(LongStream.of(bitSet.toLongArray())))));
                            chunkTag = chunkTag.set("Status", chunkTag.createString("empty"));
                        }
                        chunkTag = chunkTag.set("isLightOn", chunkTag.createBoolean(false));
                    }
                }
            }
        }
        return chunkTag;
    }
    
    private static <T> Dynamic<T> shiftUpgradeData(final Dynamic<T> data) {
        return data.update("Indices", dynamic -> {
            final Map<Dynamic<?>, Dynamic<?>> map = new HashMap<Dynamic<?>, Dynamic<?>>();
            dynamic.getMapValues().ifSuccess(map1 -> map1.forEach((dynamic1, dynamic2) -> {
                try {
                    dynamic1.asString().result().map(Integer::parseInt).ifPresent(integer -> {
                        final int i = integer + 4;
                        map.put(dynamic1.createString(Integer.toString(i)), dynamic2);
                    });
                }
                catch (final NumberFormatException ex) {}
            }));
            return dynamic.createMap(map);
        });
    }
    
    private static Dynamic<?> updateCarvingMasks(final Dynamic<?> data, final int sectionCount, final int offset) {
        Dynamic<?> dynamic = data.get("CarvingMasks").orElseEmptyMap();
        dynamic = dynamic.updateMapValues(pair -> {
            final long[] longs = BitSet.valueOf(pair.getSecond().asByteBuffer().array()).toLongArray();
            final long[] longs2 = new long[64 * sectionCount];
            System.arraycopy(longs, 0, longs2, 64 * offset, longs.length);
            return Pair.of((Object)pair.getFirst(), data.createLongList(LongStream.of(longs2)));
        });
        return data.set("CarvingMasks", dynamic);
    }
    
    private static Dynamic<?> addPaddingEntries(final Dynamic<?> data, final String key) {
        final List<Dynamic<?>> list = data.get(key).orElseEmptyList().asStream().collect((Collector<? super Dynamic<Object>, ?, List<Dynamic<?>>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
        if (list.size() == 24) {
            return data;
        }
        final Dynamic<?> dynamic = data.emptyList();
        for (int i = 0; i < 4; ++i) {
            list.add(0, dynamic);
            list.add(dynamic);
        }
        return data.set(key, data.createList(list.stream()));
    }
    
    private static Dynamic<?> updateHeightmaps(final Dynamic<?> data) {
        return data.update("Heightmaps", dynamic -> {
            final String[] heightmap_TYPES = ChunkHeightAndBiomeFix.HEIGHTMAP_TYPES;
            int i = 0;
            for (int length = heightmap_TYPES.length; i < length; ++i) {
                final String string = heightmap_TYPES[i];
                dynamic = dynamic.update(string, ChunkHeightAndBiomeFix::getFixedHeightmap);
            }
            return dynamic;
        });
    }
    
    private static Dynamic<?> getFixedHeightmap(final Dynamic<?> dynamic) {
        return dynamic.createLongList(dynamic.asLongStream().map(l -> {
            long l2 = 0L;
            for (int i = 0; i + 9 <= 64; i += 9) {
                final long l3 = l >> i & 0x1FFL;
                long l4;
                if (l3 == 0L) {
                    l4 = 0L;
                }
                else {
                    l4 = Math.min(l3 + 64L, 511L);
                }
                l2 |= l4 << i;
            }
            return l2;
        }));
    }
    
    private static Dynamic<?> makeBiomeContainer(final Dynamic<?> data, final Int2IntFunction oldBiomeGetter) {
        final Int2IntMap map = (Int2IntMap)new Int2IntLinkedOpenHashMap();
        for (int i = 0; i < 64; ++i) {
            final int i2 = oldBiomeGetter.applyAsInt(i);
            if (!map.containsKey(i2)) {
                map.put(i2, map.size());
            }
        }
        final Dynamic<?> dynamic = data.createList(map.keySet().stream().map(integer -> data.createString(ChunkHeightAndBiomeFix.BIOMES_BY_ID.getOrDefault((int)integer, "minecraft:plains"))));
        final int i2 = ceillog2(map.size());
        if (i2 == 0) {
            return makePalettedContainer(dynamic);
        }
        final int i3 = 64 / i2;
        final int i4 = (64 + i3 - 1) / i3;
        final long[] longs = new long[i4];
        int i5 = 0;
        int i6 = 0;
        for (int i7 = 0; i7 < 64; ++i7) {
            final int i8 = oldBiomeGetter.applyAsInt(i7);
            final long[] array = longs;
            final int n = i5;
            array[n] |= (long)map.get(i8) << i6;
            i6 += i2;
            if (i6 + i2 > 64) {
                ++i5;
                i6 = 0;
            }
        }
        final Dynamic<?> dynamic2 = data.createLongList(Arrays.stream(longs));
        return makePalettedContainer(dynamic, dynamic2);
    }
    
    private static Dynamic<?> makePalettedContainer(final Dynamic<?> palette) {
        return palette.createMap(ImmutableMap.of(palette.createString("palette"), palette));
    }
    
    private static Dynamic<?> makePalettedContainer(final Dynamic<?> palette, final Dynamic<?> blockStates) {
        return palette.createMap(ImmutableMap.of(palette.createString("palette"), palette, palette.createString("data"), blockStates));
    }
    
    private static Dynamic<?> makeOptimizedPalettedContainer(Dynamic<?> palette, final Dynamic<?> blockStates) {
        final List<Dynamic<?>> list = palette.asStream().collect((Collector<? super Dynamic<Object>, ?, List<Dynamic<?>>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
        if (list.size() == 1) {
            return makePalettedContainer(palette);
        }
        palette = padPaletteEntries(palette, blockStates, list);
        return makePalettedContainer(palette, blockStates);
    }
    
    private static Dynamic<?> padPaletteEntries(final Dynamic<?> palette, final Dynamic<?> blockStates, final List<Dynamic<?>> paletteEntries) {
        final long l = blockStates.asLongStream().count() * 64L;
        final long l2 = l / 4096L;
        final int size = paletteEntries.size();
        final int i = ceillog2(size);
        if (l2 <= i) {
            return palette;
        }
        final Dynamic<?> dynamic = palette.createMap(ImmutableMap.of(palette.createString("Name"), palette.createString("minecraft:air")));
        final int i2 = (1 << (int)(l2 - 1L)) + 1;
        for (int i3 = i2 - size, i4 = 0; i4 < i3; ++i4) {
            paletteEntries.add(dynamic);
        }
        return palette.createList(paletteEntries.stream());
    }
    
    public static int ceillog2(final int value) {
        return (value == 0) ? 0 : ((int)Math.ceil(Math.log(value) / Math.log(2.0)));
    }
    
    static {
        HEIGHTMAP_TYPES = new String[] { "WORLD_SURFACE_WG", "WORLD_SURFACE", "WORLD_SURFACE_IGNORE_SNOW", "OCEAN_FLOOR_WG", "OCEAN_FLOOR", "MOTION_BLOCKING", "MOTION_BLOCKING_NO_LEAVES" };
        STATUS_IS_OR_AFTER_SURFACE = Set.of("surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full");
        STATUS_IS_OR_AFTER_NOISE = Set.of("noise", "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full");
        BLOCKS_BEFORE_FEATURE_STATUS = Set.of(new String[] { "minecraft:air", "minecraft:basalt", "minecraft:bedrock", "minecraft:blackstone", "minecraft:calcite", "minecraft:cave_air", "minecraft:coarse_dirt", "minecraft:crimson_nylium", "minecraft:dirt", "minecraft:end_stone", "minecraft:grass_block", "minecraft:gravel", "minecraft:ice", "minecraft:lava", "minecraft:mycelium", "minecraft:nether_wart_block", "minecraft:netherrack", "minecraft:orange_terracotta", "minecraft:packed_ice", "minecraft:podzol", "minecraft:powder_snow", "minecraft:red_sand", "minecraft:red_sandstone", "minecraft:sand", "minecraft:sandstone", "minecraft:snow_block", "minecraft:soul_sand", "minecraft:soul_soil", "minecraft:stone", "minecraft:terracotta", "minecraft:warped_nylium", "minecraft:warped_wart_block", "minecraft:water", "minecraft:white_terracotta" });
        (BIOMES_BY_ID = new Int2ObjectOpenHashMap<String>()).put(0, "minecraft:ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(1, "minecraft:plains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(2, "minecraft:desert");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(3, "minecraft:mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(4, "minecraft:forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(5, "minecraft:taiga");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(6, "minecraft:swamp");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(7, "minecraft:river");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(8, "minecraft:nether_wastes");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(9, "minecraft:the_end");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(10, "minecraft:frozen_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(11, "minecraft:frozen_river");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(12, "minecraft:snowy_tundra");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(13, "minecraft:snowy_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(14, "minecraft:mushroom_fields");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(15, "minecraft:mushroom_field_shore");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(16, "minecraft:beach");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(17, "minecraft:desert_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(18, "minecraft:wooded_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(19, "minecraft:taiga_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(20, "minecraft:mountain_edge");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(21, "minecraft:jungle");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(22, "minecraft:jungle_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(23, "minecraft:jungle_edge");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(24, "minecraft:deep_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(25, "minecraft:stone_shore");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(26, "minecraft:snowy_beach");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(27, "minecraft:birch_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(28, "minecraft:birch_forest_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(29, "minecraft:dark_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(30, "minecraft:snowy_taiga");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(31, "minecraft:snowy_taiga_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(32, "minecraft:giant_tree_taiga");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(33, "minecraft:giant_tree_taiga_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(34, "minecraft:wooded_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(35, "minecraft:savanna");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(36, "minecraft:savanna_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(37, "minecraft:badlands");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(38, "minecraft:wooded_badlands_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(39, "minecraft:badlands_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(40, "minecraft:small_end_islands");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(41, "minecraft:end_midlands");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(42, "minecraft:end_highlands");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(43, "minecraft:end_barrens");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(44, "minecraft:warm_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(45, "minecraft:lukewarm_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(46, "minecraft:cold_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(47, "minecraft:deep_warm_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(48, "minecraft:deep_lukewarm_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(49, "minecraft:deep_cold_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(50, "minecraft:deep_frozen_ocean");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(127, "minecraft:the_void");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(129, "minecraft:sunflower_plains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(130, "minecraft:desert_lakes");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(131, "minecraft:gravelly_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(132, "minecraft:flower_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(133, "minecraft:taiga_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(134, "minecraft:swamp_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(140, "minecraft:ice_spikes");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(149, "minecraft:modified_jungle");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(151, "minecraft:modified_jungle_edge");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(155, "minecraft:tall_birch_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(156, "minecraft:tall_birch_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(157, "minecraft:dark_forest_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(158, "minecraft:snowy_taiga_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(160, "minecraft:giant_spruce_taiga");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(161, "minecraft:giant_spruce_taiga_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(162, "minecraft:modified_gravelly_mountains");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(163, "minecraft:shattered_savanna");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(164, "minecraft:shattered_savanna_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(165, "minecraft:eroded_badlands");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(166, "minecraft:modified_wooded_badlands_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(167, "minecraft:modified_badlands_plateau");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(168, "minecraft:bamboo_jungle");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(169, "minecraft:bamboo_jungle_hills");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(170, "minecraft:soul_sand_valley");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(171, "minecraft:crimson_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(172, "minecraft:warped_forest");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(173, "minecraft:basalt_deltas");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(174, "minecraft:dripstone_caves");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(175, "minecraft:lush_caves");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(177, "minecraft:meadow");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(178, "minecraft:grove");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(179, "minecraft:snowy_slopes");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(180, "minecraft:snowcapped_peaks");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(181, "minecraft:lofty_peaks");
        ChunkHeightAndBiomeFix.BIOMES_BY_ID.put(182, "minecraft:stony_peaks");
    }
}
