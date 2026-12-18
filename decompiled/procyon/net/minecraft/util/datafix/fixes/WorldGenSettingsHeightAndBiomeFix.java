// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.Util;
import java.util.function.Function;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.mutable.MutableBoolean;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class WorldGenSettingsHeightAndBiomeFix extends DataFix
{
    private static final String NAME = "WorldGenSettingsHeightAndBiomeFix";
    public static final String WAS_PREVIOUSLY_INCREASED_KEY = "has_increased_height_already";
    
    public WorldGenSettingsHeightAndBiomeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.WORLD_GEN_SETTINGS);
        final OpticFinder<?> opticFinder = type.findField("dimensions");
        final Type<?> type2 = this.getOutputSchema().getType(References.WORLD_GEN_SETTINGS);
        final Type<?> type3 = type2.findFieldType("dimensions");
        return this.fixTypeEverywhereTyped("WorldGenSettingsHeightAndBiomeFix", type, type2, typed -> {
            final OptionalDynamic<?> optionalDynamic = ((Dynamic)typed.get((OpticFinder)DSL.remainderFinder())).get("has_increased_height_already");
            final boolean isEmpty = optionalDynamic.result().isEmpty();
            final boolean _boolean = optionalDynamic.asBoolean(true);
            return typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.remove("has_increased_height_already")).updateTyped(opticFinder, type2, typed1 -> Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)typed1, (Type<Object>)type2, dynamic -> dynamic.update("minecraft:overworld", dynamic1 -> dynamic1.update("generator", dynamic2 -> {
                final String string = dynamic2.get("type").asString("");
                if ("minecraft:noise".equals(string)) {
                    final MutableBoolean mutableBoolean = new MutableBoolean();
                    dynamic2 = dynamic2.update("biome_source", dynamic3 -> {
                        final String string2 = dynamic3.get("type").asString("");
                        if ("minecraft:vanilla_layered".equals(string2) || (isEmpty && "minecraft:multi_noise".equals(string2))) {
                            if (dynamic3.get("large_biomes").asBoolean(false)) {
                                mutableBoolean.setTrue();
                            }
                            return dynamic3.createMap(ImmutableMap.of(dynamic3.createString("preset"), dynamic3.createString("minecraft:overworld"), dynamic3.createString("type"), dynamic3.createString("minecraft:multi_noise")));
                        }
                        else {
                            return dynamic3;
                        }
                    });
                    return mutableBoolean.booleanValue() ? dynamic2.update("settings", dynamic3 -> "minecraft:overworld".equals(dynamic3.asString("")) ? dynamic3.createString("minecraft:large_biomes") : dynamic3) : dynamic2;
                }
                else if ("minecraft:flat".equals(string)) {
                    return _boolean ? dynamic2 : dynamic2.update("settings", dynamic3 -> dynamic3.update("layers", WorldGenSettingsHeightAndBiomeFix::updateLayers));
                }
                else {
                    return dynamic2;
                }
            }))));
        });
    }
    
    private static Dynamic<?> updateLayers(final Dynamic<?> dynamic) {
        final Dynamic<?> dynamic2 = dynamic.createMap(ImmutableMap.of(dynamic.createString("height"), dynamic.createInt(64), dynamic.createString("block"), dynamic.createString("minecraft:air")));
        return dynamic.createList(Stream.concat((Stream<? extends Dynamic<?>>)Stream.of(dynamic2), (Stream<? extends Dynamic<?>>)dynamic.asStream()));
    }
}
