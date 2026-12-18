// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.impl;

import com.universeprojects.registry.modifiers.stable.impl.ApiModifier;
import com.universeprojects.registry.modifiers.stable.impl.VillagerHostileSensorModifier;
import com.universeprojects.registry.modifiers.stable.impl.GameEventModifier;
import com.universeprojects.registry.modifiers.stable.impl.EntityTypeModifier;
import com.universeprojects.registry.modifiers.stable.impl.DataComponentModifeir;
import com.universeprojects.registry.modifiers.stable.impl.BlockStateModifier;
import com.universeprojects.registry.modifiers.stable.impl.BlockModifier;
import com.universeprojects.registry.modifiers.stable.impl.AttributeModifier;
import com.universeprojects.registry.modifiers.IRegistryModifier;
import com.universeprojects.registry.IRegistryEditor;

public final class StableRegistryEditor implements IRegistryEditor
{
    private final IRegistryModifier[] registryModifiers;
    
    public StableRegistryEditor() {
        this.registryModifiers = new IRegistryModifier[] { new AttributeModifier(), new BlockModifier(), new BlockStateModifier(), new DataComponentModifeir(), new EntityTypeModifier(), new GameEventModifier(), new VillagerHostileSensorModifier(), new ApiModifier() };
    }
    
    @Override
    public IRegistryModifier[] registryModifiers() {
        return this.registryModifiers;
    }
}
