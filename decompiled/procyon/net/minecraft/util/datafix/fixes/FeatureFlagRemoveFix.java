// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.stream.Stream;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class FeatureFlagRemoveFix extends DataFix
{
    private final String name;
    private final Set<String> flagsToRemove;
    
    public FeatureFlagRemoveFix(final Schema outputSchema, final String name, final Set<String> flagsToRemove) {
        super(outputSchema, false);
        this.name = name;
        this.flagsToRemove = flagsToRemove;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.LIGHTWEIGHT_LEVEL), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag));
    }
    
    private <T> Dynamic<T> fixTag(final Dynamic<T> tag) {
        final List<Dynamic<T>> list = tag.get("removed_features").asStream().collect((Collector<? super Dynamic<Object>, ?, List<Dynamic<T>>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
        Dynamic<T> dynamic = tag.update("enabled_features", dynamic1 -> {
            dynamic1.asStreamOpt().result().map(stream -> stream.filter(dynamic2 -> {
                final Optional<String> optional2 = dynamic2.asString().result();
                if (optional2.isEmpty()) {
                    return 1 != 0;
                }
                else {
                    final boolean flag = this.flagsToRemove.contains(optional2.get());
                    if (flag) {
                        list.add(tag.createString(optional2.get()));
                    }
                    return !flag;
                }
            }));
            Objects.requireNonNull(tag);
            final Optional optional;
            return DataFixUtils.orElse(optional.map(tag::createList), dynamic1);
        });
        if (!list.isEmpty()) {
            dynamic = dynamic.set("removed_features", tag.createList(list.stream()));
        }
        return dynamic;
    }
}
