// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class CopperGolemWeatherStateFix extends NamedEntityFix
{
    public CopperGolemWeatherStateFix(final Schema outputSchema) {
        super(outputSchema, false, "CopperGolemWeatherStateFix", References.ENTITY, "minecraft:copper_golem");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("weather_state", CopperGolemWeatherStateFix::fixWeatherState));
    }
    
    private static Dynamic<?> fixWeatherState(final Dynamic<?> dynamic) {
        return switch (dynamic.asInt(0)) {
            case 1 -> dynamic.createString("exposed");
            case 2 -> dynamic.createString("weathered");
            case 3 -> dynamic.createString("oxidized");
            default -> dynamic.createString("unaffected");
        };
    }
}
