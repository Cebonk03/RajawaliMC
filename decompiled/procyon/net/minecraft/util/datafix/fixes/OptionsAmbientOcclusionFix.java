// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OptionsAmbientOcclusionFix extends DataFix
{
    public OptionsAmbientOcclusionFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("OptionsAmbientOcclusionFix", this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> DataFixUtils.orElse(dynamic.get("ao").asString().map(string -> dynamic.set("ao", dynamic.createString(updateValue(string)))).result(), dynamic)));
    }
    
    private static String updateValue(final String oldValue) {
        return switch (oldValue) {
            case "0" -> "false";
            case "1",  "2" -> "true";
            default -> oldValue;
        };
    }
}
