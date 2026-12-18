// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.function.Supplier;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class EntityHorseSaddleFix extends NamedEntityFix
{
    public EntityHorseSaddleFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityHorseSaddleFix", References.ENTITY, "EntityHorse");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final Type<?> typeRaw = this.getInputSchema().getTypeRaw(References.ITEM_STACK);
        final OpticFinder<?> opticFinder2 = DSL.fieldFinder("SaddleItem", typeRaw);
        final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped((OpticFinder)opticFinder2);
        final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
        if (optionalTyped.isEmpty() && dynamic.get("Saddle").asBoolean(false)) {
            Typed<?> typed2 = typeRaw.pointTyped(typed.getOps()).orElseThrow((Supplier<? extends Throwable>)IllegalStateException::new);
            typed2 = (Typed<?>)typed2.set((OpticFinder)opticFinder, (Object)Pair.of(References.ITEM_NAME.typeName(), "minecraft:saddle"));
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            dynamic2 = dynamic2.set("Count", dynamic2.createByte((byte)1));
            dynamic2 = dynamic2.set("Damage", dynamic2.createShort((short)0));
            typed2 = (Typed<?>)typed2.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic2);
            dynamic.remove("Saddle");
            return (Typed<?>)typed.set((OpticFinder)opticFinder2, (Typed)typed2).set((OpticFinder)DSL.remainderFinder(), (Object)dynamic);
        }
        return typed;
    }
}
