// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.List;
import java.util.Iterator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.apache.commons.lang3.math.NumberUtils;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.google.common.base.Splitter;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFix;

public class LevelFlatGeneratorInfoFix extends DataFix
{
    private static final String GENERATOR_OPTIONS = "generatorOptions";
    @VisibleForTesting
    static final String DEFAULT = "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
    private static final Splitter SPLITTER;
    private static final Splitter LAYER_SPLITTER;
    private static final Splitter OLD_AMOUNT_SPLITTER;
    private static final Splitter AMOUNT_SPLITTER;
    private static final Splitter BLOCK_SPLITTER;
    
    public LevelFlatGeneratorInfoFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("LevelFlatGeneratorInfoFix", this.getInputSchema().getType(References.LEVEL), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fix));
    }
    
    private Dynamic<?> fix(final Dynamic<?> dynamic) {
        return dynamic.get("generatorName").asString("").equalsIgnoreCase("flat") ? dynamic.update("generatorOptions", dynamic1 -> {
            dynamic1.asString().map(this::fixString);
            Objects.requireNonNull(dynamic1);
            final DataResult dataResult;
            return DataFixUtils.orElse(dataResult.map(dynamic1::createString).result(), dynamic1);
        }) : dynamic;
    }
    
    @VisibleForTesting
    String fixString(final String string) {
        if (string.isEmpty()) {
            return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
        }
        final Iterator<String> iterator = LevelFlatGeneratorInfoFix.SPLITTER.split(string).iterator();
        final String string2 = iterator.next();
        int i;
        String string3;
        if (iterator.hasNext()) {
            i = NumberUtils.toInt(string2, 0);
            string3 = iterator.next();
        }
        else {
            i = 0;
            string3 = string2;
        }
        if (i >= 0 && i <= 3) {
            final StringBuilder stringBuilder = new StringBuilder();
            final Splitter splitter = (i < 3) ? LevelFlatGeneratorInfoFix.OLD_AMOUNT_SPLITTER : LevelFlatGeneratorInfoFix.AMOUNT_SPLITTER;
            stringBuilder.append(StreamSupport.stream(LevelFlatGeneratorInfoFix.LAYER_SPLITTER.split(string3).spliterator(), false).map(string3 -> {
                final List<String> parts = splitter.splitToList(string3);
                int i2;
                String string4;
                if (parts.size() == 2) {
                    i2 = NumberUtils.toInt(parts.get(0));
                    string4 = parts.get(1);
                }
                else {
                    i2 = 1;
                    string4 = parts.get(0);
                }
                final List<String> parts2 = LevelFlatGeneratorInfoFix.BLOCK_SPLITTER.splitToList(string4);
                final int i3 = parts2.get(0).equals("minecraft") ? 1 : 0;
                final String string5 = parts2.get(i3);
                final int i4 = (i == 3) ? EntityBlockStateFix.getBlockId("minecraft:" + string5) : NumberUtils.toInt(string5, 0);
                final int i5 = i3 + 1;
                final int i6 = (parts2.size() > i5) ? NumberUtils.toInt(parts2.get(i5), 0) : 0;
                return ((i2 == 1) ? "" : ("" + i2)) + BlockStateData.getTag(i4 << 4 | i6).get("Name").asString("");
            }).collect((Collector<? super Object, ?, String>)Collectors.joining(",")));
            while (iterator.hasNext()) {
                stringBuilder.append(';').append(iterator.next());
            }
            return stringBuilder.toString();
        }
        return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
    }
    
    static {
        SPLITTER = Splitter.on(';').limit(5);
        LAYER_SPLITTER = Splitter.on(',');
        OLD_AMOUNT_SPLITTER = Splitter.on('x').limit(2);
        AMOUNT_SPLITTER = Splitter.on('*').limit(2);
        BLOCK_SPLITTER = Splitter.on(':').limit(3);
    }
}
