// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Iterator;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;

public class SignTextStrictJsonFix extends NamedEntityFix
{
    private static final List<String> LINE_FIELDS;
    
    public SignTextStrictJsonFix(final Schema outputSchema) {
        super(outputSchema, false, "SignTextStrictJsonFix", References.BLOCK_ENTITY, "Sign");
    }
    
    @Override
    protected Typed<?> fix(Typed<?> typed) {
        for (final String string : SignTextStrictJsonFix.LINE_FIELDS) {
            final OpticFinder<?> opticFinder = typed.getType().findField(string);
            final OpticFinder<Pair<String, String>> opticFinder2 = DSL.typeFinder(this.getInputSchema().getType(References.TEXT_COMPONENT));
            typed = (Typed<?>)typed.updateTyped((OpticFinder)opticFinder, typed1 -> typed1.update(opticFinder1, pair -> pair.mapSecond(LegacyComponentDataFixUtils::rewriteFromLenient)));
        }
        return typed;
    }
    
    static {
        LINE_FIELDS = List.of("Text1", "Text2", "Text3", "Text4");
    }
}
