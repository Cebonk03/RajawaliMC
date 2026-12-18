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

public class OptionsMenuBlurrinessFix extends DataFix
{
    public OptionsMenuBlurrinessFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("OptionsMenuBlurrinessFix", this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("menuBackgroundBlurriness", dynamic1 -> {
            final int i = this.convertToIntRange(dynamic1.asString("0.5"));
            return dynamic1.createString(String.valueOf(i));
        })));
    }
    
    private int convertToIntRange(final String value) {
        try {
            return Math.round(Float.parseFloat(value) * 10.0f);
        }
        catch (final NumberFormatException var3) {
            return 5;
        }
    }
}
