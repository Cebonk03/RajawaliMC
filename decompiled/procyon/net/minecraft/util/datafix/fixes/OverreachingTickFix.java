// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.List;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import java.util.Optional;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OverreachingTickFix extends DataFix
{
    public OverreachingTickFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("block_ticks");
        return this.fixTypeEverywhereTyped("Handle ticks saved in the wrong chunk", type, typed -> {
            final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped(opticFinder);
            final Optional<? extends Dynamic<?>> optional = optionalTyped.isPresent() ? ((Typed)optionalTyped.get()).write().result() : Optional.empty();
            return typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
                final int _int = dynamic.get("xPos").asInt(0);
                final int _int2 = dynamic.get("zPos").asInt(0);
                final Optional<? extends Dynamic<?>> optional2 = dynamic.get("fluid_ticks").get().result();
                dynamic = extractOverreachingTicks(dynamic, _int, _int2, optional, "neighbor_block_ticks");
                return extractOverreachingTicks(dynamic, _int, _int2, optional2, "neighbor_fluid_ticks");
            });
        });
    }
    
    private static Dynamic<?> extractOverreachingTicks(Dynamic<?> tag, final int x, final int z, final Optional<? extends Dynamic<?>> ticks, final String id) {
        if (ticks.isPresent()) {
            final List<? extends Dynamic<?>> list = ((Dynamic)ticks.get()).asStream().filter(dynamic -> {
                final int _int = dynamic.get("x").asInt(0);
                final int _int2 = dynamic.get("z").asInt(0);
                final int abs = Math.abs(x - (_int >> 4));
                final int abs2 = Math.abs(z - (_int2 >> 4));
                return (abs != 0 || abs2 != 0) && abs <= 1 && abs2 <= 1;
            }).toList();
            if (!list.isEmpty()) {
                tag = tag.set("UpgradeData", tag.get("UpgradeData").orElseEmptyMap().set(id, tag.createList(list.stream())));
            }
        }
        return tag;
    }
}
