// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class PlayerUUIDFix extends AbstractUUIDFix
{
    public PlayerUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.PLAYER);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("PlayerUUIDFix", this.getInputSchema().getType(super.typeReference), typed -> {
            final OpticFinder opticFinder = typed.getType().findField("RootVehicle");
            return typed.updateTyped((OpticFinder)opticFinder, (Type)opticFinder.type(), typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic, "Attach", "Attach").orElse(dynamic))).update((OpticFinder)DSL.remainderFinder(), dynamic -> EntityUUIDFix.updateEntityUUID(EntityUUIDFix.updateLivingEntity(dynamic)));
        });
    }
}
