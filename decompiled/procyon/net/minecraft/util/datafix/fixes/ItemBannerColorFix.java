// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.types.Type;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.util.stream.Stream;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemBannerColorFix extends DataFix
{
    public ItemBannerColorFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        final OpticFinder<?> opticFinder3 = opticFinder2.type().findField("BlockEntityTag");
        return this.fixTypeEverywhereTyped("ItemBannerColorFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(optional.get().getSecond(), "minecraft:banner")) {
                final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
                final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped(opticFinder1);
                if (optionalTyped.isPresent()) {
                    final Typed<?> typed2 = (Typed<?>)optionalTyped.get();
                    final Optional<? extends Typed<?>> optionalTyped2 = typed2.getOptionalTyped(opticFinder2);
                    if (optionalTyped2.isPresent()) {
                        final Typed<?> typed3 = (Typed<?>)optionalTyped2.get();
                        final Dynamic<?> dynamic2 = (Dynamic<?>)typed2.get((OpticFinder)DSL.remainderFinder());
                        final Dynamic<?> dynamic3 = (Dynamic<?>)typed3.getOrCreate((OpticFinder)DSL.remainderFinder());
                        if (dynamic3.get("Base").asNumber().result().isPresent()) {
                            final Dynamic<?> dynamic4 = dynamic.set("Damage", dynamic.createShort((short)(dynamic3.get("Base").asInt(0) & 0xF)));
                            final Optional<? extends Dynamic<?>> optional2 = dynamic2.get("display").result();
                            if (optional2.isPresent()) {
                                final Dynamic<?> dynamic5 = (Dynamic<?>)optional2.get();
                                final Dynamic<?> dynamic6 = dynamic5.createMap(ImmutableMap.of(dynamic5.createString("Lore"), dynamic5.createList(Stream.of(dynamic5.createString("(+NBT")))));
                                if (Objects.equals(dynamic5, dynamic6)) {
                                    return typed.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic4);
                                }
                            }
                            dynamic3.remove("Base");
                            return typed.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic4).set(opticFinder1, typed2.set(opticFinder2, typed3.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic3)));
                        }
                    }
                }
                return typed.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic);
            }
            else {
                return typed;
            }
        });
    }
}
