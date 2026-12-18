// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Iterator;
import java.util.List;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import java.util.Comparator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.function.Function;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import java.util.Optional;
import java.util.Locale;
import java.util.stream.LongStream;
import java.util.HashMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import org.slf4j.Logger;
import com.mojang.datafixers.DataFix;

public class StructuresBecomeConfiguredFix extends DataFix
{
    private static final Logger LOGGER;
    private static final Map<String, Conversion> CONVERSION_MAP;
    
    public StructuresBecomeConfiguredFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final Type<?> type2 = this.getInputSchema().getType(References.CHUNK);
        return this.writeFixAndRead("StucturesToConfiguredStructures", type, type2, this::fix);
    }
    
    private Dynamic<?> fix(final Dynamic<?> data) {
        return data.update("structures", structures -> structures.update("starts", starts -> this.updateStarts(starts, data)).update("References", references -> this.updateReferences(references, data)));
    }
    
    private Dynamic<?> updateStarts(final Dynamic<?> starts, final Dynamic<?> data) {
        final Map<? extends Dynamic<?>, ? extends Dynamic<?>> map = starts.getMapValues().result().orElse(Map.of());
        final HashMap<Dynamic<?>, Dynamic<?>> map2 = Maps.newHashMap();
        map.forEach((dynamic, dynamic1) -> {
            if (!dynamic1.get("id").asString("INVALID").equals("INVALID")) {
                final Dynamic<?> dynamic2 = this.findUpdatedStructureType(dynamic, data);
                if (dynamic2 == null) {
                    StructuresBecomeConfiguredFix.LOGGER.warn("Encountered unknown structure in datafixer: {}", dynamic.asString("<missing key>"));
                }
                else {
                    map1.computeIfAbsent(dynamic2, dynamic3 -> dynamic1.set("id", dynamic2));
                }
            }
            return;
        });
        return data.createMap(map2);
    }
    
    private Dynamic<?> updateReferences(final Dynamic<?> references, final Dynamic<?> data) {
        final Map<? extends Dynamic<?>, ? extends Dynamic<?>> map = references.getMapValues().result().orElse(Map.of());
        final HashMap<Dynamic<?>, Dynamic<?>> map2 = Maps.newHashMap();
        map.forEach((dynamic, dynamic1) -> {
            if (dynamic1.asLongStream().count() != 0L) {
                final Dynamic<?> dynamic2 = this.findUpdatedStructureType(dynamic, data);
                if (dynamic2 == null) {
                    StructuresBecomeConfiguredFix.LOGGER.warn("Encountered unknown structure in datafixer: {}", dynamic.asString("<missing key>"));
                }
                else {
                    map1.compute(dynamic2, (dynamic3, dynamic4) -> (dynamic4 == null) ? dynamic1 : dynamic1.createLongList(LongStream.concat(dynamic4.asLongStream(), dynamic1.asLongStream())));
                }
            }
            return;
        });
        return data.createMap(map2);
    }
    
    private Dynamic<?> findUpdatedStructureType(final Dynamic<?> structureName, final Dynamic<?> data) {
        final String string = structureName.asString("UNKNOWN").toLowerCase(Locale.ROOT);
        final Conversion conversion = StructuresBecomeConfiguredFix.CONVERSION_MAP.get(string);
        if (conversion == null) {
            return null;
        }
        String string2 = conversion.fallback;
        if (!conversion.biomeMapping().isEmpty()) {
            final Optional<String> optional = this.guessConfiguration(data, conversion);
            if (optional.isPresent()) {
                string2 = optional.get();
            }
        }
        return data.createString(string2);
    }
    
    private Optional<String> guessConfiguration(final Dynamic<?> data, final Conversion conversion) {
        final Object2IntArrayMap<String> map = new Object2IntArrayMap<String>();
        data.get("sections").asList((Function<Dynamic<?>, Object>)Function.identity()).forEach(dynamic -> dynamic.get("biomes").get("palette").asList(Function.identity()).forEach(dynamic1 -> {
            final String string = conversion.biomeMapping().get(dynamic1.asString(""));
            if (string != null) {
                map.mergeInt(string, 1, Integer::sum);
            }
        }));
        return map.object2IntEntrySet().stream().max(Comparator.comparingInt(Object2IntMap.Entry::getIntValue)).map((Function<? super Object, ? extends String>)Map.Entry::getKey);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CONVERSION_MAP = ImmutableMap.builder().put("mineshaft", Conversion.biomeMapped(Map.of(List.of("minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands"), "minecraft:mineshaft_mesa"), "minecraft:mineshaft")).put("shipwreck", Conversion.biomeMapped(Map.of(List.of("minecraft:beach", "minecraft:snowy_beach"), "minecraft:shipwreck_beached"), "minecraft:shipwreck")).put("ocean_ruin", Conversion.biomeMapped(Map.of(List.of("minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"), "minecraft:ocean_ruin_warm"), "minecraft:ocean_ruin_cold")).put("village", Conversion.biomeMapped(Map.of(List.of("minecraft:desert"), "minecraft:village_desert", List.of("minecraft:savanna"), "minecraft:village_savanna", List.of("minecraft:snowy_plains"), "minecraft:village_snowy", List.of("minecraft:taiga"), "minecraft:village_taiga"), "minecraft:village_plains")).put("ruined_portal", Conversion.biomeMapped(Map.of(List.of("minecraft:desert"), "minecraft:ruined_portal_desert", List.of(new String[] { "minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands", "minecraft:windswept_hills", "minecraft:windswept_forest", "minecraft:windswept_gravelly_hills", "minecraft:savanna_plateau", "minecraft:windswept_savanna", "minecraft:stony_shore", "minecraft:meadow", "minecraft:frozen_peaks", "minecraft:jagged_peaks", "minecraft:stony_peaks", "minecraft:snowy_slopes" }), "minecraft:ruined_portal_mountain", List.of("minecraft:bamboo_jungle", "minecraft:jungle", "minecraft:sparse_jungle"), "minecraft:ruined_portal_jungle", List.of("minecraft:deep_frozen_ocean", "minecraft:deep_cold_ocean", "minecraft:deep_ocean", "minecraft:deep_lukewarm_ocean", "minecraft:frozen_ocean", "minecraft:ocean", "minecraft:cold_ocean", "minecraft:lukewarm_ocean", "minecraft:warm_ocean"), "minecraft:ruined_portal_ocean"), "minecraft:ruined_portal")).put("pillager_outpost", Conversion.trivial("minecraft:pillager_outpost")).put("mansion", Conversion.trivial("minecraft:mansion")).put("jungle_pyramid", Conversion.trivial("minecraft:jungle_pyramid")).put("desert_pyramid", Conversion.trivial("minecraft:desert_pyramid")).put("igloo", Conversion.trivial("minecraft:igloo")).put("swamp_hut", Conversion.trivial("minecraft:swamp_hut")).put("stronghold", Conversion.trivial("minecraft:stronghold")).put("monument", Conversion.trivial("minecraft:monument")).put("fortress", Conversion.trivial("minecraft:fortress")).put("endcity", Conversion.trivial("minecraft:end_city")).put("buried_treasure", Conversion.trivial("minecraft:buried_treasure")).put("nether_fossil", Conversion.trivial("minecraft:nether_fossil")).put("bastion_remnant", Conversion.trivial("minecraft:bastion_remnant")).build();
    }
    
    record Conversion(Map<String, String> biomeMapping, String fallback) {
        public static Conversion trivial(final String fallback) {
            return new Conversion(Map.of(), fallback);
        }
        
        public static Conversion biomeMapped(final Map<List<String>, String> biomeMapping, final String fallback) {
            return new Conversion(unpack(biomeMapping), fallback);
        }
        
        private static Map<String, String> unpack(final Map<List<String>, String> mapping) {
            final ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
            for (final Map.Entry<List<String>, String> entry : mapping.entrySet()) {
                entry.getKey().forEach(string -> builder.put(string, entry.getValue()));
            }
            return builder.build();
        }
    }
}
