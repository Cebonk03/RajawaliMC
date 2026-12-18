// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class AttributeModifiers
{
    public static final AttributeModifier WATER_SPRINT_MODIFIER;
    public static final Identifier LEGACY_COMBAT_MODIFIER_ID;
    
    private AttributeModifiers() {
    }
    
    static {
        WATER_SPRINT_MODIFIER = new AttributeModifier(Identifier.fromNamespaceAndPath("universe", "water-sprint"), 0.03, AttributeModifier.Operation.ADD_VALUE);
        LEGACY_COMBAT_MODIFIER_ID = Identifier.fromNamespaceAndPath("universe", "legacy_combat");
    }
}
