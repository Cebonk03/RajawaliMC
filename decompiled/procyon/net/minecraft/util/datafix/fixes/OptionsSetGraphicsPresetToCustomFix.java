// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OptionsSetGraphicsPresetToCustomFix extends DataFix
{
    public OptionsSetGraphicsPresetToCustomFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("graphicsPreset set to \"custom\"", this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.set("graphicsPreset", dynamic.createString("custom"))));
    }
}
