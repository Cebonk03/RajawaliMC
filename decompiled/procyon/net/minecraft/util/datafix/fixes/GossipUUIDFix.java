// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class GossipUUIDFix extends NamedEntityFix
{
    public GossipUUIDFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false, "Gossip for for " + entityName, References.ENTITY, entityName);
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("Gossips", dynamic1 -> {
            dynamic1.asStreamOpt().result().map(stream -> stream.map(dynamic2 -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic2, "Target", "Target").orElse(dynamic2)));
            Objects.requireNonNull(dynamic1);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic1::createList), dynamic1);
        }));
    }
}
