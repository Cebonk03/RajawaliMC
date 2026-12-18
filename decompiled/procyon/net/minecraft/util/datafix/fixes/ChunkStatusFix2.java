// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import java.util.Objects;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class ChunkStatusFix2 extends DataFix
{
    private static final Map<String, String> RENAMES_AND_DOWNGRADES;
    
    public ChunkStatusFix2(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final Type<?> type2 = type.findFieldType("Level");
        final OpticFinder<?> opticFinder = DSL.fieldFinder("Level", type2);
        return this.fixTypeEverywhereTyped("ChunkStatusFix2", type, this.getOutputSchema().getType(References.CHUNK), typed -> typed.updateTyped(opticFinder, typed1 -> {
            final Dynamic<?> dynamic = (Dynamic<?>)typed1.get((OpticFinder)DSL.remainderFinder());
            final String string = dynamic.get("Status").asString("empty");
            final String string2 = ChunkStatusFix2.RENAMES_AND_DOWNGRADES.getOrDefault(string, "empty");
            return Objects.equals(string, string2) ? typed1 : typed1.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic.set("Status", dynamic.createString(string2)));
        }));
    }
    
    static {
        RENAMES_AND_DOWNGRADES = ImmutableMap.builder().put("structure_references", "empty").put("biomes", "empty").put("base", "surface").put("carved", "carvers").put("liquid_carved", "liquid_carvers").put("decorated", "features").put("lighted", "light").put("mobs_spawned", "spawn").put("finalized", "heightmaps").put("fullchunk", "full").build();
    }
}
