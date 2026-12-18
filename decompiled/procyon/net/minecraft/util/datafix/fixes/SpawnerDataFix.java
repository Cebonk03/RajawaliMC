// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.List;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class SpawnerDataFix extends DataFix
{
    public SpawnerDataFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.UNTAGGED_SPAWNER);
        final Type<?> type2 = this.getOutputSchema().getType(References.UNTAGGED_SPAWNER);
        final OpticFinder<?> opticFinder = type.findField("SpawnData");
        final Type<?> type3 = type2.findField("SpawnData").type();
        final OpticFinder<?> opticFinder2 = type.findField("SpawnPotentials");
        final Type<?> type4 = type2.findField("SpawnPotentials").type();
        return this.fixTypeEverywhereTyped("Fix mob spawner data structure", type, type2, typed -> typed.updateTyped(opticFinder, type2, typed1 -> this.wrapEntityToSpawnData((Type<Object>)type2, (Typed<?>)typed1)).updateTyped(opticFinder1, type3, typed1 -> this.wrapSpawnPotentialsToWeightedEntries((Type<Object>)type3, (Typed<?>)typed1)));
    }
    
    private <T> Typed<T> wrapEntityToSpawnData(final Type<T> type, final Typed<?> typed) {
        final DynamicOps<?> ops = typed.getOps();
        return (Typed<T>)new Typed((Type)type, (DynamicOps)ops, (Object)Pair.of(typed.getValue(), new Dynamic(ops)));
    }
    
    private <T> Typed<T> wrapSpawnPotentialsToWeightedEntries(final Type<T> type, final Typed<?> typed) {
        final DynamicOps<?> ops = typed.getOps();
        final List<?> list = (List<?>)typed.getValue();
        final List<?> list2 = list.stream().map(object -> {
            final Pair<Object, Dynamic<?>> pair = (Pair<Object, Dynamic<?>>)object;
            final int i = ((Number)pair.getSecond().get("Weight").asNumber().result().orElse(1)).intValue();
            final Dynamic<?> dynamic = new Dynamic<Object>(ops);
            final Dynamic<?> dynamic2 = dynamic.set("weight", dynamic.createInt(i));
            final Dynamic<?> dynamic3 = pair.getSecond().remove("Weight").remove("Entity");
            return Pair.of(Pair.of(pair.getFirst(), dynamic3), dynamic2);
        }).toList();
        return (Typed<T>)new Typed((Type)type, (DynamicOps)ops, (Object)list2);
    }
}
