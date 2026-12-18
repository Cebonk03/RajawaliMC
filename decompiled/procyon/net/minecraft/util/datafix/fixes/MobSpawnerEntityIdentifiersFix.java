// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DataResult;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.stream.Stream;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class MobSpawnerEntityIdentifiersFix extends DataFix
{
    public MobSpawnerEntityIdentifiersFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    private Dynamic<?> fix(Dynamic<?> dynamic) {
        if (!"MobSpawner".equals(dynamic.get("id").asString(""))) {
            return dynamic;
        }
        final Optional<String> optional = dynamic.get("EntityId").asString().result();
        Dynamic<?> dynamic2 = null;
        if (optional.isPresent()) {
            dynamic2 = DataFixUtils.orElse((Optional<? extends Dynamic<Object>>)dynamic.get("SpawnData").result(), dynamic.emptyMap());
            dynamic2 = dynamic2.set("id", dynamic2.createString(optional.get().isEmpty() ? "Pig" : optional.get()));
            dynamic = dynamic.set("SpawnData", dynamic2);
            dynamic = dynamic.remove("EntityId");
        }
        final Optional<? extends Stream<? extends Dynamic<?>>> optional2 = dynamic.get("SpawnPotentials").asStreamOpt().result();
        if (optional2.isPresent()) {
            dynamic = dynamic.set("SpawnPotentials", dynamic.createList(((Stream)optional2.get()).map(dynamic2 -> {
                final Optional<String> optional3 = dynamic2.get("Type").asString().result();
                if (optional3.isPresent()) {
                    final Dynamic<?> dynamic3 = DataFixUtils.orElse(dynamic2.get("Properties").result(), dynamic2.emptyMap()).set("id", dynamic2.createString(optional3.get()));
                    return dynamic2.set("Entity", dynamic3).remove("Type").remove("Properties");
                }
                else {
                    return dynamic2;
                }
            })));
        }
        return dynamic;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getOutputSchema().getType(References.UNTAGGED_SPAWNER);
        return this.fixTypeEverywhereTyped("MobSpawnerEntityIdentifiersFix", this.getInputSchema().getType(References.UNTAGGED_SPAWNER), type, typed -> {
            final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
            final Dynamic<?> dynamic2 = dynamic.set("id", dynamic.createString("MobSpawner"));
            final DataResult<? extends Pair<? extends Typed<?>, ?>> typed2 = type.readTyped(this.fix(dynamic2));
            return typed2.result().isEmpty() ? typed : ((Pair)typed2.result().get()).getFirst();
        });
    }
}
