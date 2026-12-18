// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemLoreFix extends DataFix
{
    public ItemLoreFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final Type<Pair<String, String>> type2 = (Type<Pair<String, String>>)this.getInputSchema().getType(References.TEXT_COMPONENT);
        final OpticFinder<?> opticFinder = type.findField("tag");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("display");
        final OpticFinder<?> opticFinder3 = opticFinder2.type().findField("Lore");
        final OpticFinder<Pair<String, String>> opticFinder4 = DSL.typeFinder(type2);
        return this.fixTypeEverywhereTyped("Item Lore componentize", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.updateTyped(opticFinder2, typed3 -> typed3.update(opticFinder3, pair -> pair.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson))))));
    }
}
