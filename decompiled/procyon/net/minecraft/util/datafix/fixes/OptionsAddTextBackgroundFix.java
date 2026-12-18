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

public class OptionsAddTextBackgroundFix extends DataFix
{
    public OptionsAddTextBackgroundFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("OptionsAddTextBackgroundFix", this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> DataFixUtils.orElse(dynamic.get("chatOpacity").asString().map(string -> {
            final double d = this.calculateBackground(string);
            return dynamic.set("textBackgroundOpacity", dynamic.createString(String.valueOf(d)));
        }).result(), dynamic)));
    }
    
    private double calculateBackground(final String oldBackground) {
        try {
            final double d = 0.9 * Double.parseDouble(oldBackground) + 0.1;
            return d / 2.0;
        }
        catch (final NumberFormatException var4) {
            return 0.5;
        }
    }
}
