// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class EffectDurationFix extends DataFix
{
    private static final Set<String> POTION_ITEMS;
    
    public EffectDurationFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("EffectDurationEntity", inputSchema.getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::updateEntity)), new TypeRewriteRule[] { this.fixTypeEverywhereTyped("EffectDurationPlayer", inputSchema.getType(References.PLAYER), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::updateEntity)), this.fixTypeEverywhereTyped("EffectDurationItem", type, typed -> {
                if (typed.getOptional(opticFinder).filter(pair -> EffectDurationFix.POTION_ITEMS.contains(pair.getSecond())).isPresent()) {
                    final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped(opticFinder1);
                    if (optionalTyped.isPresent()) {
                        final Dynamic<?> dynamic = (Dynamic<?>)((Typed)optionalTyped.get()).get((OpticFinder)DSL.remainderFinder());
                        final Typed<?> typed4 = (Typed<?>)((Typed)optionalTyped.get()).set((OpticFinder)DSL.remainderFinder(), (Object)dynamic.update("CustomPotionEffects", this::fix));
                        return typed.set(opticFinder1, (Typed)typed4);
                    }
                }
                return typed;
            }) });
    }
    
    private Dynamic<?> fixEffect(final Dynamic<?> dynamic) {
        return dynamic.update("FactorCalculationData", dynamic1 -> {
            final int _int = dynamic1.get("effect_changed_timestamp").asInt(-1);
            dynamic1 = dynamic1.remove("effect_changed_timestamp");
            final int _int2 = dynamic.get("Duration").asInt(-1);
            final int i = _int - _int2;
            return dynamic1.set("ticks_active", dynamic1.createInt(i));
        });
    }
    
    private Dynamic<?> fix(final Dynamic<?> dynamic) {
        return dynamic.createList(dynamic.asStream().map((Function<? super Dynamic<Object>, ? extends Dynamic<?>>)this::fixEffect));
    }
    
    private Dynamic<?> updateEntity(Dynamic<?> entityTag) {
        entityTag = entityTag.update("Effects", this::fix);
        entityTag = entityTag.update("ActiveEffects", this::fix);
        return entityTag.update("CustomPotionEffects", this::fix);
    }
    
    static {
        POTION_ITEMS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");
    }
}
