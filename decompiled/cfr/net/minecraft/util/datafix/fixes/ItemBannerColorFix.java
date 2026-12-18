/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemBannerColorFix
extends DataFix {
    private static transient /* synthetic */ String RhFDkHSguY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ItemBannerColorFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        OpticFinder<?> opticFinder1 = type.findField("tag");
        OpticFinder<?> opticFinder2 = opticFinder1.type().findField("BlockEntityTag");
        return this.fixTypeEverywhereTyped("ItemBannerColorFix", type, typed -> {
            Optional optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(((Pair)optional.get()).getSecond(), "minecraft:banner")) {
                Typed<Dynamic<?>> typed1;
                Optional optionalTyped1;
                Dynamic dynamic = typed.get(DSL.remainderFinder());
                Optional optionalTyped = typed.getOptionalTyped(opticFinder1);
                if (optionalTyped.isPresent() && (optionalTyped1 = (typed1 = optionalTyped.get()).getOptionalTyped(opticFinder2)).isPresent()) {
                    Typed<Dynamic<?>> typed2 = optionalTyped1.get();
                    Dynamic<?> dynamic1 = typed1.get(DSL.remainderFinder());
                    Dynamic<?> dynamic2 = typed2.getOrCreate(DSL.remainderFinder());
                    if (dynamic2.get("Base").asNumber().result().isPresent()) {
                        Dynamic dynamic4;
                        Dynamic dynamic3;
                        dynamic = dynamic.set("Damage", dynamic.createShort((short)(dynamic2.get("Base").asInt(0) & 0xF)));
                        Optional<Dynamic<?>> optional1 = dynamic1.get("display").result();
                        if (optional1.isPresent() && Objects.equals(dynamic3 = optional1.get(), dynamic4 = dynamic3.createMap(ImmutableMap.of(dynamic3.createString("Lore"), dynamic3.createList(Stream.of(dynamic3.createString("(+NBT"))))))) {
                            return typed.set(DSL.remainderFinder(), dynamic);
                        }
                        dynamic2.remove("Base");
                        return typed.set(DSL.remainderFinder(), dynamic).set(opticFinder1, typed1.set(opticFinder2, typed2.set(DSL.remainderFinder(), dynamic2)));
                    }
                }
                return typed.set(DSL.remainderFinder(), dynamic);
            }
            return typed;
        });
    }
}

