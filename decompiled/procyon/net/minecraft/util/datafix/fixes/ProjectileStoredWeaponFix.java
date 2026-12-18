// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.OpticFinder;
import net.minecraft.util.Util;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ProjectileStoredWeaponFix extends DataFix
{
    public ProjectileStoredWeaponFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.ENTITY);
        return this.fixTypeEverywhereTyped("Fix Arrow stored weapon", type, type2, ExtraDataFixUtils.chainAllFilters(this.fixChoice("minecraft:arrow"), this.fixChoice("minecraft:spectral_arrow")));
    }
    
    private Function<Typed<?>, Typed<?>> fixChoice(final String entityId) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, entityId);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.ENTITY, entityId);
        return fixChoiceCap(entityId, choiceType, choiceType2);
    }
    
    private static <T> Function<Typed<?>, Typed<?>> fixChoiceCap(final String entityId, final Type<?> inputType, final Type<T> outputType) {
        final OpticFinder<?> opticFinder = DSL.namedChoice(entityId, inputType);
        return (Function<Typed<?>, Typed<?>>)(typed -> typed.updateTyped(opticFinder, outputType, typed1 -> Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)typed1, (Type<Object>)outputType, UnaryOperator.identity())));
    }
}
