// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class BlendingDataRemoveFromNetherEndFix extends DataFix
{
    public BlendingDataRemoveFromNetherEndFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        return this.fixTypeEverywhereTyped("BlendingDataRemoveFromNetherEndFix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> updateChunkTag(dynamic, dynamic.get("__context"))));
    }
    
    private static Dynamic<?> updateChunkTag(final Dynamic<?> chunkTag, final OptionalDynamic<?> context) {
        final boolean flag = "minecraft:overworld".equals(context.get("dimension").asString().result().orElse(""));
        return flag ? chunkTag : chunkTag.remove("blending_data");
    }
}
