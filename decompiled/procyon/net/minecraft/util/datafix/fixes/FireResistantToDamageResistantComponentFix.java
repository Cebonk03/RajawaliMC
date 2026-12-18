// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class FireResistantToDamageResistantComponentFix extends DataComponentRemainderFix
{
    public FireResistantToDamageResistantComponentFix(final Schema outputSchema) {
        super(outputSchema, "FireResistantToDamageResistantComponentFix", "minecraft:fire_resistant", "minecraft:damage_resistant");
    }
    
    @Override
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> component) {
        return component.emptyMap().set("types", component.createString("#minecraft:is_fire"));
    }
}
