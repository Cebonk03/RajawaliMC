/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

public final class AttributeModifier
implements IRegistryModifier {
    public static Holder<Attribute>[] ATTRIBUTE_HOLDER_ARRAY;
    private int initialAttributeCount;
    private boolean firstRun = false;
    private static transient /* synthetic */ String nYnwTPcUyc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        Registry<Attribute> attributeRegistry = BuiltInRegistries.ATTRIBUTE;
        int len = attributeRegistry.size();
        ATTRIBUTE_HOLDER_ARRAY = new Holder[len];
        this.initialAttributeCount = 0;
        while (this.initialAttributeCount < len) {
            Holder.Reference<Attribute> attributeHolder = attributeRegistry.get(this.initialAttributeCount).orElseThrow();
            attributeHolder.attributeIndex = this.initialAttributeCount;
            AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.initialAttributeCount] = attributeHolder;
            ++this.initialAttributeCount;
        }
        if (!this.firstRun) {
            DefaultAttributes.validate();
            this.firstRun = true;
        }
    }

    @Override
    public boolean reloadConditions() {
        return this.initialAttributeCount != BuiltInRegistries.ATTRIBUTE.size();
    }
}

