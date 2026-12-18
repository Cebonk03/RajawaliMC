// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class LegacyDimensionIdFix extends DataFix
{
    public LegacyDimensionIdFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final TypeRewriteRule typeRewriteRule = this.fixTypeEverywhereTyped("PlayerLegacyDimensionFix", this.getInputSchema().getType(References.PLAYER), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixPlayer));
        final Type<?> type = this.getInputSchema().getType(References.SAVED_DATA_MAP_DATA);
        final OpticFinder<?> opticFinder = type.findField("data");
        final TypeRewriteRule typeRewriteRule2 = this.fixTypeEverywhereTyped("MapLegacyDimensionFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixMap)));
        return TypeRewriteRule.seq(typeRewriteRule, typeRewriteRule2);
    }
    
    private <T> Dynamic<T> fixMap(final Dynamic<T> data) {
        return data.update("dimension", this::fixDimensionId);
    }
    
    private <T> Dynamic<T> fixPlayer(final Dynamic<T> data) {
        return data.update("Dimension", this::fixDimensionId);
    }
    
    private <T> Dynamic<T> fixDimensionId(final Dynamic<T> data) {
        return DataFixUtils.orElse(data.asNumber().result().map(number -> {
            switch (number.intValue()) {
                case -1: {
                    data.createString("minecraft:the_nether");
                    break;
                }
                case 1: {
                    data.createString("minecraft:the_end");
                    break;
                }
                default: {
                    data.createString("minecraft:overworld");
                    break;
                }
            }
            return;
        }), data);
    }
}
