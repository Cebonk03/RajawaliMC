// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.ImmutableMap;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import com.universeprojects.util.collection.maps.AttributeMap;
import net.minecraft.core.Holder;
import java.util.Map;

public class AttributeSupplier
{
    private final Map<Holder<Attribute>, AttributeInstance> instances;
    
    AttributeSupplier(final Map<Holder<Attribute>, AttributeInstance> instances) {
        this.instances = new AttributeMap(instances);
    }
    
    public AttributeInstance getAttributeInstance(final Holder<Attribute> attribute) {
        final AttributeInstance attributeInstance = this.instances.get(attribute);
        if (attributeInstance == null) {
            throw new IllegalArgumentException("Can't find attribute " + attribute.getRegisteredName());
        }
        return attributeInstance;
    }
    
    public double getValue(final Holder<Attribute> attribute) {
        return this.getAttributeInstance(attribute).getValue();
    }
    
    public double getBaseValue(final Holder<Attribute> attribute) {
        return this.getAttributeInstance(attribute).getBaseValue();
    }
    
    public double getModifierValue(final Holder<Attribute> attribute, final Identifier id) {
        final AttributeModifier modifier = this.getAttributeInstance(attribute).getModifier(id);
        if (modifier == null) {
            throw new IllegalArgumentException("Can't find modifier " + String.valueOf(id) + " on attribute " + attribute.getRegisteredName());
        }
        return modifier.amount();
    }
    
    public AttributeInstance createInstance(final Consumer<AttributeInstance> onDirty, final Holder<Attribute> attribute) {
        final AttributeInstance attributeInstance = this.instances.get(attribute);
        if (attributeInstance == null) {
            return null;
        }
        final AttributeInstance attributeInstance2 = new AttributeInstance(attribute, onDirty);
        attributeInstance2.replaceFrom(attributeInstance);
        return attributeInstance2;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public boolean hasAttribute(final Holder<Attribute> attribute) {
        return this.instances.containsKey(attribute);
    }
    
    public boolean hasModifier(final Holder<Attribute> attribute, final Identifier id) {
        final AttributeInstance attributeInstance = this.instances.get(attribute);
        return attributeInstance != null && attributeInstance.getModifier(id) != null;
    }
    
    public static class Builder
    {
        private final ImmutableMap.Builder<Holder<Attribute>, AttributeInstance> builder;
        private boolean instanceFrozen;
        
        public Builder() {
            this.builder = ImmutableMap.builder();
        }
        
        private AttributeInstance create(final Holder<Attribute> attribute) {
            final AttributeInstance attributeInstance = new AttributeInstance(attribute, attributeInstance1 -> {
                if (this.instanceFrozen) {
                    throw new UnsupportedOperationException("Tried to change value for default attribute instance: " + attribute.getRegisteredName());
                }
                else {
                    return;
                }
            });
            this.builder.put(attribute, attributeInstance);
            return attributeInstance;
        }
        
        public Builder add(final Holder<Attribute> attribute) {
            this.create(attribute);
            return this;
        }
        
        public Builder add(final Holder<Attribute> attribute, final double baseValue) {
            final AttributeInstance attributeInstance = this.create(attribute);
            attributeInstance.setBaseValue(baseValue);
            return this;
        }
        
        public AttributeSupplier build() {
            this.instanceFrozen = true;
            return new AttributeSupplier(this.builder.buildKeepingLast());
        }
    }
}
