// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class TridentAnimationFix extends DataComponentRemainderFix
{
    public TridentAnimationFix(final Schema outputSchema) {
        super(outputSchema, "TridentAnimationFix", "minecraft:consumable");
    }
    
    @Override
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> component) {
        return component.update("animation", dynamic -> {
            final String string = (String)dynamic.asString().result().orElse("");
            return "spear".equals(string) ? dynamic.createString("trident") : dynamic;
        });
    }
}
