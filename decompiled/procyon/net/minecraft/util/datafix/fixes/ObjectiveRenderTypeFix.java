// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ObjectiveRenderTypeFix extends DataFix
{
    public ObjectiveRenderTypeFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    private static String getRenderType(final String oldRenderType) {
        return oldRenderType.equals("health") ? "hearts" : "integer";
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.OBJECTIVE);
        return this.fixTypeEverywhereTyped("ObjectiveRenderTypeFix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final Optional<String> optional = dynamic.get("RenderType").asString().result();
            if (optional.isEmpty()) {
                final String string = dynamic.get("CriteriaName").asString("");
                final String renderType = getRenderType(string);
                return dynamic.set("RenderType", dynamic.createString(renderType));
            }
            else {
                return dynamic;
            }
        }));
    }
}
