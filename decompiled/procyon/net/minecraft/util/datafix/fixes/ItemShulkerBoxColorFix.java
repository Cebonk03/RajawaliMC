// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemShulkerBoxColorFix extends DataFix
{
    public static final String[] NAMES_BY_COLOR;
    
    public ItemShulkerBoxColorFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        final OpticFinder<?> opticFinder3 = opticFinder2.type().findField("BlockEntityTag");
        return this.fixTypeEverywhereTyped("ItemShulkerBoxColorFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(optional.get().getSecond(), "minecraft:shulker_box")) {
                final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped(opticFinder1);
                if (optionalTyped.isPresent()) {
                    final Typed<?> typed2 = (Typed<?>)optionalTyped.get();
                    final Optional<? extends Typed<?>> optionalTyped2 = typed2.getOptionalTyped(opticFinder2);
                    if (optionalTyped2.isPresent()) {
                        final Typed<?> typed3 = (Typed<?>)optionalTyped2.get();
                        final Dynamic<?> dynamic = (Dynamic<?>)typed3.get((OpticFinder)DSL.remainderFinder());
                        final int _int = dynamic.get("Color").asInt(0);
                        dynamic.remove("Color");
                        return typed.set(opticFinder1, typed2.set(opticFinder2, typed3.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic))).set(opticFinder, (Object)Pair.of(References.ITEM_NAME.typeName(), ItemShulkerBoxColorFix.NAMES_BY_COLOR[_int % 16]));
                    }
                }
            }
            return typed;
        });
    }
    
    static {
        NAMES_BY_COLOR = new String[] { "minecraft:white_shulker_box", "minecraft:orange_shulker_box", "minecraft:magenta_shulker_box", "minecraft:light_blue_shulker_box", "minecraft:yellow_shulker_box", "minecraft:lime_shulker_box", "minecraft:pink_shulker_box", "minecraft:gray_shulker_box", "minecraft:silver_shulker_box", "minecraft:cyan_shulker_box", "minecraft:purple_shulker_box", "minecraft:blue_shulker_box", "minecraft:brown_shulker_box", "minecraft:green_shulker_box", "minecraft:red_shulker_box", "minecraft:black_shulker_box" };
    }
}
