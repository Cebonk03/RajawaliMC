// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EmptyItemInHotbarFix extends DataFix
{
    public EmptyItemInHotbarFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> opticFinder = DSL.typeFinder(this.getInputSchema().getType(References.ITEM_STACK));
        return this.fixTypeEverywhereTyped("EmptyItemInHotbarFix", this.getInputSchema().getType(References.HOTBAR), typed -> typed.update(opticFinder, pair -> pair.mapSecond(pair1 -> {
            final Optional<String> optional = pair1.getFirst().left().map((Function<? super Object, ? extends String>)Pair::getSecond);
            final Dynamic<?> dynamic = (Dynamic<?>)pair1.getSecond().getSecond();
            final boolean flag = optional.isEmpty() || optional.get().equals("minecraft:air");
            final boolean flag2 = dynamic.get("Count").asInt(0) <= 0;
            return (!flag && !flag2) ? pair1 : Pair.of(Either.right(Unit.INSTANCE), Pair.of(Either.right(Unit.INSTANCE), dynamic.emptyMap()));
        })));
    }
}
