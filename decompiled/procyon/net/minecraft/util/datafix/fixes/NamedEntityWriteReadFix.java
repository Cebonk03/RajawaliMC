// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import net.minecraft.util.Util;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public abstract class NamedEntityWriteReadFix extends DataFix
{
    private final String name;
    private final String entityName;
    private final DSL.TypeReference type;
    
    public NamedEntityWriteReadFix(final Schema outputSchema, final boolean changesType, final String name, final DSL.TypeReference type, final String entityName) {
        super(outputSchema, changesType);
        this.name = name;
        this.type = type;
        this.entityName = entityName;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(this.type);
        final Type<?> choiceType = this.getInputSchema().getChoiceType(this.type, this.entityName);
        final Type<?> type2 = this.getOutputSchema().getType(this.type);
        final OpticFinder<?> opticFinder = DSL.namedChoice(this.entityName, choiceType);
        final Type<?> type3 = ExtraDataFixUtils.patchSubType(type, type, type2);
        return this.fix(type, type2, type3, opticFinder);
    }
    
    private <S, T, A> TypeRewriteRule fix(final Type<S> inputType, final Type<T> outputType, final Type<?> type, final OpticFinder<A> optic) {
        return this.fixTypeEverywhereTyped(this.name, inputType, outputType, typed -> {
            if (typed.getOptional(optic).isEmpty()) {
                return ExtraDataFixUtils.cast((Type<Object>)outputType, (com.mojang.datafixers.Typed<Object>)typed);
            }
            else {
                final Typed<?> typed2 = ExtraDataFixUtils.cast((Type<?>)type, (com.mojang.datafixers.Typed<Object>)typed);
                return Util.writeAndReadTypedOrThrow(typed2, (Type<Object>)outputType, this::fix);
            }
        });
    }
    
    protected abstract <T> Dynamic<T> fix(final Dynamic<T> p0);
}
