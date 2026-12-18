// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class StructureReferenceCountFix extends DataFix
{
    public StructureReferenceCountFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
        return this.fixTypeEverywhereTyped("Structure Reference Fix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)StructureReferenceCountFix::setCountToAtLeastOne));
    }
    
    private static <T> Dynamic<T> setCountToAtLeastOne(final Dynamic<T> dynamic) {
        return dynamic.update("references", dynamic1 -> dynamic1.createInt((int)dynamic1.asNumber().map(Number::intValue).result().filter(integer -> integer > 0).orElse(1)));
    }
}
