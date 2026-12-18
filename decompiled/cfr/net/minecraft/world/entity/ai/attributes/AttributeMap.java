/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.Multimap;
import com.universeprojects.util.collection.sets.AttributeSet;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.jspecify.annotations.Nullable;

public class AttributeMap {
    private final Map<Holder<Attribute>, AttributeInstance> attributes = new com.universeprojects.util.collection.maps.AttributeMap();
    private final Set<AttributeInstance> attributesToSync = new AttributeSet((com.universeprojects.util.collection.maps.AttributeMap)this.attributes);
    private final Set<AttributeInstance> attributesToUpdate = new AttributeSet((com.universeprojects.util.collection.maps.AttributeMap)this.attributes);
    private final AttributeSupplier supplier;
    private static final AttributeInstance[] EMPTY_ATTRIBUTE_INSTANCE = new AttributeInstance[0];
    private static transient /* synthetic */ String JYCiScDNaI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AttributeMap(AttributeSupplier supplier) {
        this.supplier = supplier;
    }

    private synchronized void onAttributeModified(AttributeInstance instance) {
        this.attributesToUpdate.add(instance);
        if (instance.getAttribute().value().isClientSyncable()) {
            this.attributesToSync.add(instance);
        }
    }

    public synchronized Set<AttributeInstance> getAttributesToSync() {
        ReferenceArraySet<AttributeInstance> clone = ReferenceArraySet.ofUnchecked(this.attributesToSync.toArray(EMPTY_ATTRIBUTE_INSTANCE));
        this.attributesToSync.clear();
        return clone;
    }

    public synchronized Set<AttributeInstance> getAttributesToUpdate() {
        ReferenceArraySet<AttributeInstance> clone = ReferenceArraySet.ofUnchecked(this.attributesToUpdate.toArray(EMPTY_ATTRIBUTE_INSTANCE));
        this.attributesToUpdate.clear();
        return clone;
    }

    public synchronized int[] getAttributesToUpdateIds() {
        int[] clone = ((AttributeSet)this.attributesToUpdate).inner.toIntArray();
        this.attributesToUpdate.clear();
        return clone;
    }

    public Collection<AttributeInstance> getSyncableAttributes() {
        ArrayList<AttributeInstance> list = new ArrayList<AttributeInstance>(this.attributes.size());
        for (AttributeInstance instance : this.attributes.values()) {
            if (!instance.getAttribute().value().isClientSyncable()) continue;
            list.add(instance);
        }
        return list;
    }

    public @Nullable AttributeInstance getInstance(Holder<Attribute> attribute) {
        AttributeInstance newValue;
        AttributeInstance v = this.attributes.get(attribute);
        if (v == null && (newValue = this.supplier.createInstance(this::onAttributeModified, attribute)) != null) {
            this.attributes.put(attribute, newValue);
            return newValue;
        }
        return v;
    }

    public boolean hasAttribute(Holder<Attribute> attribute) {
        return this.attributes.get(attribute) != null || this.supplier.hasAttribute(attribute);
    }

    public boolean hasModifier(Holder<Attribute> attribute, Identifier id) {
        AttributeInstance attributeInstance = this.attributes.get(attribute);
        return attributeInstance != null ? attributeInstance.getModifier(id) != null : this.supplier.hasModifier(attribute, id);
    }

    public double getValue(Holder<Attribute> attribute) {
        AttributeInstance attributeInstance = this.attributes.get(attribute);
        return attributeInstance != null ? attributeInstance.getValue() : this.supplier.getValue(attribute);
    }

    public double getBaseValue(Holder<Attribute> attribute) {
        AttributeInstance attributeInstance = this.attributes.get(attribute);
        return attributeInstance != null ? attributeInstance.getBaseValue() : this.supplier.getBaseValue(attribute);
    }

    public double getModifierValue(Holder<Attribute> attribute, Identifier id) {
        AttributeInstance attributeInstance = this.attributes.get(attribute);
        return attributeInstance != null ? attributeInstance.getModifier(id).amount() : this.supplier.getModifierValue(attribute, id);
    }

    public void addTransientAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        modifiers.forEach((attribute, modifier) -> {
            AttributeInstance instance = this.getInstance((Holder<Attribute>)attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addTransientModifier((AttributeModifier)modifier);
            }
        });
    }

    public void removeAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        modifiers.asMap().forEach((holder, collection) -> {
            AttributeInstance attributeInstance = this.attributes.get(holder);
            if (attributeInstance != null) {
                collection.forEach(attributeModifier -> attributeInstance.removeModifier(attributeModifier.id()));
            }
        });
    }

    public void assignAllValues(AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.replaceFrom((AttributeInstance)attribute);
            }
        });
    }

    public void assignBaseValues(AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.setBaseValue(attribute.getBaseValue());
            }
        });
    }

    public void assignPermanentModifiers(AttributeMap map) {
        map.attributes.values().forEach(attribute -> {
            AttributeInstance instance = this.getInstance(attribute.getAttribute());
            if (instance != null) {
                instance.addPermanentModifiers(attribute.getPermanentModifiers());
            }
        });
    }

    public boolean resetBaseValue(Holder<Attribute> attribute) {
        if (!this.supplier.hasAttribute(attribute)) {
            return false;
        }
        AttributeInstance attributeInstance = this.attributes.get(attribute);
        if (attributeInstance != null) {
            attributeInstance.setBaseValue(this.supplier.getBaseValue(attribute));
        }
        return true;
    }

    public List<AttributeInstance.Packed> pack() {
        ArrayList<AttributeInstance.Packed> list = new ArrayList<AttributeInstance.Packed>(this.attributes.values().size());
        for (AttributeInstance attributeInstance : this.attributes.values()) {
            list.add(attributeInstance.pack());
        }
        return list;
    }

    public void apply(List<AttributeInstance.Packed> attributes) {
        for (AttributeInstance.Packed packed : attributes) {
            AttributeInstance instance = this.getInstance(packed.attribute());
            if (instance == null) continue;
            instance.apply(packed);
        }
    }

    public void registerAttribute(Holder<Attribute> attributeBase) {
        AttributeInstance attributeModifiable = new AttributeInstance(attributeBase, AttributeInstance::getAttribute);
        this.attributes.put(attributeBase, attributeModifiable);
    }
}

