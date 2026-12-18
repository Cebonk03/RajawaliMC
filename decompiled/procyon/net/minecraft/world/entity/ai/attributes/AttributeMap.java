// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.Multimap;
import net.minecraft.resources.Identifier;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import com.universeprojects.util.collection.sets.AttributeSet;
import java.util.Set;
import net.minecraft.core.Holder;
import java.util.Map;

public class AttributeMap
{
    private final Map<Holder<Attribute>, AttributeInstance> attributes;
    private final Set<AttributeInstance> attributesToSync;
    private final Set<AttributeInstance> attributesToUpdate;
    private final AttributeSupplier supplier;
    private static final AttributeInstance[] EMPTY_ATTRIBUTE_INSTANCE;
    
    public AttributeMap(final AttributeSupplier supplier) {
        this.attributes = new com.universeprojects.util.collection.maps.AttributeMap();
        this.attributesToSync = new AttributeSet((com.universeprojects.util.collection.maps.AttributeMap)this.attributes);
        this.attributesToUpdate = new AttributeSet((com.universeprojects.util.collection.maps.AttributeMap)this.attributes);
        this.supplier = supplier;
    }
    
    private synchronized void onAttributeModified(final AttributeInstance instance) {
        this.attributesToUpdate.add(instance);
        if (instance.getAttribute().value().isClientSyncable()) {
            this.attributesToSync.add(instance);
        }
    }
    
    public synchronized Set<AttributeInstance> getAttributesToSync() {
        final ReferenceArraySet<AttributeInstance> clone = (ReferenceArraySet<AttributeInstance>)ReferenceArraySet.ofUnchecked((Object[])this.attributesToSync.toArray(AttributeMap.EMPTY_ATTRIBUTE_INSTANCE));
        this.attributesToSync.clear();
        return (Set<AttributeInstance>)clone;
    }
    
    public synchronized Set<AttributeInstance> getAttributesToUpdate() {
        final ReferenceArraySet<AttributeInstance> clone = (ReferenceArraySet<AttributeInstance>)ReferenceArraySet.ofUnchecked((Object[])this.attributesToUpdate.toArray(AttributeMap.EMPTY_ATTRIBUTE_INSTANCE));
        this.attributesToUpdate.clear();
        return (Set<AttributeInstance>)clone;
    }
    
    public synchronized int[] getAttributesToUpdateIds() {
        final int[] clone = ((AttributeSet)this.attributesToUpdate).inner.toIntArray();
        this.attributesToUpdate.clear();
        return clone;
    }
    
    public Collection<AttributeInstance> getSyncableAttributes() {
        final List<AttributeInstance> list = new ArrayList<AttributeInstance>(this.attributes.size());
        for (final AttributeInstance instance : this.attributes.values()) {
            if (instance.getAttribute().value().isClientSyncable()) {
                list.add(instance);
            }
        }
        return list;
    }
    
    public AttributeInstance getInstance(final Holder<Attribute> attribute) {
        final AttributeInstance v;
        final AttributeInstance newValue;
        if ((v = this.attributes.get(attribute)) == null && (newValue = this.supplier.createInstance(this::onAttributeModified, attribute)) != null) {
            this.attributes.put(attribute, newValue);
            return newValue;
        }
        return v;
    }
    
    public boolean hasAttribute(final Holder<Attribute> attribute) {
        return this.attributes.get(attribute) != null || this.supplier.hasAttribute(attribute);
    }
    
    public boolean hasModifier(final Holder<Attribute> attribute, final Identifier id) {
        final AttributeInstance attributeInstance = this.attributes.get(attribute);
        return (attributeInstance != null) ? (attributeInstance.getModifier(id) != null) : this.supplier.hasModifier(attribute, id);
    }
    
    public double getValue(final Holder<Attribute> attribute) {
        final AttributeInstance attributeInstance = this.attributes.get(attribute);
        return (attributeInstance != null) ? attributeInstance.getValue() : this.supplier.getValue(attribute);
    }
    
    public double getBaseValue(final Holder<Attribute> attribute) {
        final AttributeInstance attributeInstance = this.attributes.get(attribute);
        return (attributeInstance != null) ? attributeInstance.getBaseValue() : this.supplier.getBaseValue(attribute);
    }
    
    public double getModifierValue(final Holder<Attribute> attribute, final Identifier id) {
        final AttributeInstance attributeInstance = this.attributes.get(attribute);
        return (attributeInstance != null) ? attributeInstance.getModifier(id).amount() : this.supplier.getModifierValue(attribute, id);
    }
    
    public void addTransientAttributeModifiers(final Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        modifiers.forEach((attribute, modifier) -> {
            final AttributeInstance instance = this.getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addTransientModifier(modifier);
            }
        });
    }
    
    public void removeAttributeModifiers(final Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        modifiers.asMap().forEach((holder, collection) -> {
            final AttributeInstance attributeInstance = this.attributes.get(holder);
            if (attributeInstance != null) {
                collection.forEach(attributeModifier -> attributeInstance.removeModifier(attributeModifier.id()));
            }
        });
    }
    
    public void assignAllValues(final AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            final AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.replaceFrom(attribute);
            }
        });
    }
    
    public void assignBaseValues(final AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            final AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.setBaseValue(attribute.getBaseValue());
            }
        });
    }
    
    public void assignPermanentModifiers(final AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            final AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.addPermanentModifiers(attribute.getPermanentModifiers());
            }
        });
    }
    
    public boolean resetBaseValue(final Holder<Attribute> attribute) {
        if (!this.supplier.hasAttribute(attribute)) {
            return false;
        }
        final AttributeInstance attributeInstance = this.attributes.get(attribute);
        if (attributeInstance != null) {
            attributeInstance.setBaseValue(this.supplier.getBaseValue(attribute));
        }
        return true;
    }
    
    public List<AttributeInstance.Packed> pack() {
        final List<AttributeInstance.Packed> list = new ArrayList<AttributeInstance.Packed>(this.attributes.values().size());
        for (final AttributeInstance attributeInstance : this.attributes.values()) {
            list.add(attributeInstance.pack());
        }
        return list;
    }
    
    public void apply(final List<AttributeInstance.Packed> attributes) {
        for (final AttributeInstance.Packed packed : attributes) {
            final AttributeInstance instance = this.getInstance(packed.attribute());
            if (instance != null) {
                instance.apply(packed);
            }
        }
    }
    
    public void registerAttribute(final Holder<Attribute> attributeBase) {
        final AttributeInstance attributeModifiable = new AttributeInstance(attributeBase, AttributeInstance::getAttribute);
        this.attributes.put(attributeBase, attributeModifiable);
    }
    
    static {
        EMPTY_ATTRIBUTE_INSTANCE = new AttributeInstance[0];
    }
}
