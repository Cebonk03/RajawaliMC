// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.core.Registry;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class AttributeModifier implements IRegistryModifier
{
    public static Holder<Attribute>[] ATTRIBUTE_HOLDER_ARRAY;
    private int initialAttributeCount;
    private boolean firstRun;
    
    public AttributeModifier() {
        this.firstRun = false;
    }
    
    @Override
    public void bootStrap() {
        final Registry<Attribute> attributeRegistry = BuiltInRegistries.ATTRIBUTE;
        final int len = attributeRegistry.size();
        AttributeModifier.ATTRIBUTE_HOLDER_ARRAY = new Holder[len];
        this.initialAttributeCount = 0;
        while (this.initialAttributeCount < len) {
            final Holder.Reference<Attribute> attributeHolder = attributeRegistry.get(this.initialAttributeCount).orElseThrow();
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
