// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemStackMapIdFix extends DataFix
{
    public ItemStackMapIdFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        return this.fixTypeEverywhereTyped("ItemInstanceMapIdFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(optional.get().getSecond(), "minecraft:filled_map")) {
                final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
                final Typed<?> typed2 = (Typed<?>)typed.getOrCreateTyped(opticFinder1);
                Dynamic<?> dynamic2 = (Dynamic<?>)typed2.get((OpticFinder)DSL.remainderFinder());
                if (dynamic2.getElement("map").result().isEmpty()) {
                    dynamic2 = dynamic2.set("map", dynamic2.createInt(dynamic.get("Damage").asInt(0)));
                }
                return typed.set(opticFinder1, typed2.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic2));
            }
            else {
                return typed;
            }
        });
    }
}
