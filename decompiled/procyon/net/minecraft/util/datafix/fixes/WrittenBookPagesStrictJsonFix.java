// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class WrittenBookPagesStrictJsonFix extends ItemStackTagFix
{
    public WrittenBookPagesStrictJsonFix(final Schema outputSchema) {
        super(outputSchema, "WrittenBookPagesStrictJsonFix", string -> string.equals("minecraft:written_book"));
    }
    
    @Override
    protected Typed<?> fixItemStackTag(final Typed<?> data) {
        final Type<Pair<String, String>> type = (Type<Pair<String, String>>)this.getInputSchema().getType(References.TEXT_COMPONENT);
        final Type<?> type2 = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = type2.findField("tag");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("pages");
        final OpticFinder<Pair<String, String>> opticFinder3 = DSL.typeFinder(type);
        return (Typed<?>)data.updateTyped((OpticFinder)opticFinder2, typed -> typed.update(opticFinder2, pair -> pair.mapSecond(LegacyComponentDataFixUtils::rewriteFromLenient)));
    }
}
