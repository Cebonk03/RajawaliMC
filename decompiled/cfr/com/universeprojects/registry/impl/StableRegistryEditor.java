/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.impl;

import com.universeprojects.registry.IRegistryEditor;
import com.universeprojects.registry.modifiers.IRegistryModifier;
import com.universeprojects.registry.modifiers.stable.impl.ApiModifier;
import com.universeprojects.registry.modifiers.stable.impl.AttributeModifier;
import com.universeprojects.registry.modifiers.stable.impl.BlockModifier;
import com.universeprojects.registry.modifiers.stable.impl.BlockStateModifier;
import com.universeprojects.registry.modifiers.stable.impl.DataComponentModifeir;
import com.universeprojects.registry.modifiers.stable.impl.EntityTypeModifier;
import com.universeprojects.registry.modifiers.stable.impl.GameEventModifier;
import com.universeprojects.registry.modifiers.stable.impl.VillagerHostileSensorModifier;

public final class StableRegistryEditor
implements IRegistryEditor {
    private final IRegistryModifier[] registryModifiers = new IRegistryModifier[]{new AttributeModifier(), new BlockModifier(), new BlockStateModifier(), new DataComponentModifeir(), new EntityTypeModifier(), new GameEventModifier(), new VillagerHostileSensorModifier(), new ApiModifier()};
    private static transient /* synthetic */ String tlpmRDOfvo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public IRegistryModifier[] registryModifiers() {
        return this.registryModifiers;
    }
}

