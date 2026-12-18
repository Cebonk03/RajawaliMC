// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class VillagerSetCanPickUpLootFix extends NamedEntityFix
{
    private static final String CAN_PICK_UP_LOOT = "CanPickUpLoot";
    
    public VillagerSetCanPickUpLootFix(final Schema outputSchema) {
        super(outputSchema, true, "Villager CanPickUpLoot default value", References.ENTITY, "Villager");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)VillagerSetCanPickUpLootFix::fixValue);
    }
    
    private static Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.set("CanPickUpLoot", tag.createBoolean(true));
    }
}
