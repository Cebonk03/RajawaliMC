// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.List;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityShulkerRotationFix extends NamedEntityFix
{
    public EntityShulkerRotationFix(final Schema outputSchema) {
        super(outputSchema, false, "EntityShulkerRotationFix", References.ENTITY, "minecraft:shulker");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        final List<Double> list = tag.get("Rotation").asList(dynamic -> dynamic.asDouble(180.0));
        if (!list.isEmpty()) {
            list.set(0, list.get(0) - 180.0);
            final String key = "Rotation";
            final Stream<Object> stream = list.stream();
            Objects.requireNonNull(tag);
            return tag.set(key, tag.createList((Stream<? extends Dynamic<?>>)stream.map((Function<? super Object, ?>)tag::createDouble)));
        }
        return tag;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
