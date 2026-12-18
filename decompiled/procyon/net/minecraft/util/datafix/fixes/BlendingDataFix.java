// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Map;
import net.minecraft.core.SectionPos;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class BlendingDataFix extends DataFix
{
    private final String name;
    private static final Set<String> STATUSES_TO_SKIP_BLENDING;
    
    public BlendingDataFix(final Schema outputSchema) {
        super(outputSchema, false);
        this.name = "Blending Data Fix v" + outputSchema.getVersionKey();
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        return this.fixTypeEverywhereTyped(this.name, type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> updateChunkTag(dynamic, dynamic.get("__context"))));
    }
    
    private static Dynamic<?> updateChunkTag(Dynamic<?> chunkTag, final OptionalDynamic<?> context) {
        chunkTag = chunkTag.remove("blending_data");
        final boolean flag = "minecraft:overworld".equals(context.get("dimension").asString().result().orElse(""));
        final Optional<? extends Dynamic<?>> optional = chunkTag.get("Status").result();
        if (flag && optional.isPresent()) {
            final String string = NamespacedSchema.ensureNamespaced(((Dynamic)optional.get()).asString("empty"));
            final Optional<? extends Dynamic<?>> optional2 = chunkTag.get("below_zero_retrogen").result();
            if (!BlendingDataFix.STATUSES_TO_SKIP_BLENDING.contains(string)) {
                chunkTag = updateBlendingData(chunkTag, 384, -64);
            }
            else if (optional2.isPresent()) {
                final Dynamic<?> dynamic = (Dynamic<?>)optional2.get();
                final String string2 = NamespacedSchema.ensureNamespaced(dynamic.get("target_status").asString("empty"));
                if (!BlendingDataFix.STATUSES_TO_SKIP_BLENDING.contains(string2)) {
                    chunkTag = updateBlendingData(chunkTag, 256, 0);
                }
            }
        }
        return chunkTag;
    }
    
    private static Dynamic<?> updateBlendingData(final Dynamic<?> chunkTag, final int maxY, final int minY) {
        return chunkTag.set("blending_data", chunkTag.createMap(Map.of(chunkTag.createString("min_section"), chunkTag.createInt(SectionPos.blockToSectionCoord(minY)), chunkTag.createString("max_section"), chunkTag.createInt(SectionPos.blockToSectionCoord(minY + maxY)))));
    }
    
    static {
        STATUSES_TO_SKIP_BLENDING = Set.of("minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:biomes");
    }
}
