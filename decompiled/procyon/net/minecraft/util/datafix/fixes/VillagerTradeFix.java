// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.function.Function;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class VillagerTradeFix extends DataFix
{
    public VillagerTradeFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.VILLAGER_TRADE);
        final OpticFinder<?> opticFinder = type.findField("buy");
        final OpticFinder<?> opticFinder2 = type.findField("buyB");
        final OpticFinder<?> opticFinder3 = type.findField("sell");
        final OpticFinder<Pair<String, String>> opticFinder4 = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final Function<Typed<?>, Typed<?>> function = (Function<Typed<?>, Typed<?>>)(typed -> this.updateItemStack(opticFinder3, (Typed<?>)typed));
        return this.fixTypeEverywhereTyped("Villager trade fix", type, typed -> typed.updateTyped(opticFinder, function).updateTyped(opticFinder1, function).updateTyped(opticFinder2, function));
    }
    
    private Typed<?> updateItemStack(final OpticFinder<Pair<String, String>> id, final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)id, pair -> pair.mapSecond(string -> Objects.equals(string, "minecraft:carved_pumpkin") ? "minecraft:pumpkin" : string));
    }
}
