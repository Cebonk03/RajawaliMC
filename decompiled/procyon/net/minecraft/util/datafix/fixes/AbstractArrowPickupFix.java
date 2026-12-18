// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class AbstractArrowPickupFix extends DataFix
{
    public AbstractArrowPickupFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        return this.fixTypeEverywhereTyped("AbstractArrowPickupFix", inputSchema.getType(References.ENTITY), this::updateProjectiles);
    }
    
    private Typed<?> updateProjectiles(Typed<?> typed) {
        typed = this.updateEntity(typed, "minecraft:arrow", AbstractArrowPickupFix::updatePickup);
        typed = this.updateEntity(typed, "minecraft:spectral_arrow", AbstractArrowPickupFix::updatePickup);
        return this.updateEntity(typed, "minecraft:trident", AbstractArrowPickupFix::updatePickup);
    }
    
    private static Dynamic<?> updatePickup(final Dynamic<?> dynamic) {
        if (dynamic.get("pickup").result().isPresent()) {
            return dynamic;
        }
        final boolean _boolean = dynamic.get("player").asBoolean(true);
        return dynamic.set("pickup", dynamic.createByte((byte)(_boolean ? 1 : 0))).remove("player");
    }
    
    private Typed<?> updateEntity(final Typed<?> typed, final String choiceName, final Function<Dynamic<?>, Dynamic<?>> updater) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, choiceName);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.ENTITY, choiceName);
        return (Typed<?>)typed.updateTyped((OpticFinder)DSL.namedChoice(choiceName, choiceType), (Type)choiceType2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), updater));
    }
}
