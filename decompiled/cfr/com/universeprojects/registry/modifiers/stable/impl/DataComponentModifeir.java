/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.registries.BuiltInRegistries;

public final class DataComponentModifeir
implements IRegistryModifier {
    public static int DATA_COMPONENT_INDEX = 0;
    public static int DATA_COMPONENTS = 135;
    private static transient /* synthetic */ String yDoKjsIbkx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        if (BuiltInRegistries.DATA_COMPONENT_TYPE.size() + BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.size() != DATA_COMPONENTS) {
            throw new RuntimeException("DataComponentModifeir: Expected " + DATA_COMPONENTS + " data components, found " + (BuiltInRegistries.DATA_COMPONENT_TYPE.size() + BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.size()));
        }
    }
}

