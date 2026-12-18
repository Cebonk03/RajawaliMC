// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class CarvingStepRemoveFix extends DataFix
{
    public CarvingStepRemoveFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("CarvingStepRemoveFix", this.getInputSchema().getType(References.CHUNK), CarvingStepRemoveFix::fixChunk);
    }
    
    private static Typed<?> fixChunk(final Typed<?> chunkTag) {
        return (Typed<?>)chunkTag.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            Dynamic<?> dynamic2 = dynamic;
            final Optional<? extends Dynamic<?>> optional = dynamic.get("CarvingMasks").result();
            if (optional.isPresent()) {
                final Optional<? extends Dynamic<?>> optional2 = ((Dynamic)optional.get()).get("AIR").result();
                if (optional2.isPresent()) {
                    dynamic2 = dynamic.set("carving_mask", (Dynamic<?>)optional2.get());
                }
            }
            return dynamic2.remove("CarvingMasks");
        });
    }
}
