// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class DataComponentModifeir implements IRegistryModifier
{
    public static int DATA_COMPONENT_INDEX;
    public static int DATA_COMPONENTS;
    
    @Override
    public void bootStrap() {
        if (BuiltInRegistries.DATA_COMPONENT_TYPE.size() + BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.size() != DataComponentModifeir.DATA_COMPONENTS) {
            throw new RuntimeException("DataComponentModifeir: Expected " + DataComponentModifeir.DATA_COMPONENTS + " data components, found " + (BuiltInRegistries.DATA_COMPONENT_TYPE.size() + BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.size()));
        }
    }
    
    static {
        DataComponentModifeir.DATA_COMPONENT_INDEX = 0;
        DataComponentModifeir.DATA_COMPONENTS = 135;
    }
}
