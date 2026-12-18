// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemWaterPotionFix extends DataFix
{
    public ItemWaterPotionFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        return this.fixTypeEverywhereTyped("ItemWaterPotionFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent()) {
                final String string = (String)optional.get().getSecond();
                if ("minecraft:potion".equals(string) || "minecraft:splash_potion".equals(string) || "minecraft:lingering_potion".equals(string) || "minecraft:tipped_arrow".equals(string)) {
                    final Typed<?> typed2 = (Typed<?>)typed.getOrCreateTyped(opticFinder1);
                    Dynamic<?> dynamic = (Dynamic<?>)typed2.get((OpticFinder)DSL.remainderFinder());
                    if (dynamic.get("Potion").asString().result().isEmpty()) {
                        dynamic = dynamic.set("Potion", dynamic.createString("minecraft:water"));
                    }
                    return typed.set(opticFinder1, typed2.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic));
                }
            }
            return typed;
        });
    }
}
