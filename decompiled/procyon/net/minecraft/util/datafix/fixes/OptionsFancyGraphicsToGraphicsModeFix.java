// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OptionsFancyGraphicsToGraphicsModeFix extends DataFix
{
    public OptionsFancyGraphicsToGraphicsModeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("fancyGraphics to graphicsMode", this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.renameAndFixField("fancyGraphics", "graphicsMode", OptionsFancyGraphicsToGraphicsModeFix::fixGraphicsMode)));
    }
    
    private static <T> Dynamic<T> fixGraphicsMode(final Dynamic<T> dynamic) {
        return "true".equals(dynamic.asString("true")) ? dynamic.createString("1") : dynamic.createString("0");
    }
}
