// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class LodestoneCompassComponentFix extends DataComponentRemainderFix
{
    public LodestoneCompassComponentFix(final Schema outputSchema) {
        super(outputSchema, "LodestoneCompassComponentFix", "minecraft:lodestone_target", "minecraft:lodestone_tracker");
    }
    
    @Override
    protected <T> Dynamic<T> fixComponent(Dynamic<T> component) {
        final Optional<Dynamic<T>> optional = component.get("pos").result();
        final Optional<Dynamic<T>> optional2 = component.get("dimension").result();
        component = component.remove("pos").remove("dimension");
        if (optional.isPresent() && optional2.isPresent()) {
            component = component.set("target", component.emptyMap().set("pos", optional.get()).set("dimension", optional2.get()));
        }
        return component;
    }
}
