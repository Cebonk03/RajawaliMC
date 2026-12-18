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

public class VillagerFollowRangeFix extends NamedEntityFix
{
    private static final double ORIGINAL_VALUE = 16.0;
    private static final double NEW_BASE_VALUE = 48.0;
    
    public VillagerFollowRangeFix(final Schema outputSchema) {
        super(outputSchema, false, "Villager Follow Range Fix", References.ENTITY, "minecraft:villager");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)VillagerFollowRangeFix::fixValue);
    }
    
    private static Dynamic<?> fixValue(final Dynamic<?> dynamic) {
        return dynamic.update("Attributes", dynamic1 -> dynamic.createList(dynamic1.asStream().map(dynamic2 -> (dynamic2.get("Name").asString("").equals("generic.follow_range") && dynamic2.get("Base").asDouble(0.0) == 16.0) ? dynamic2.set("Base", dynamic2.createDouble(48.0)) : dynamic2)));
    }
}
