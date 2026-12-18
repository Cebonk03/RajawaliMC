// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Collections;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffect;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import com.universeprojects.config.UniverseConfig;
import com.google.common.collect.Maps;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.core.Holder;

public class AttributeInstance
{
    private final Holder<Attribute> attribute;
    private final Map<AttributeModifier.Operation, Map<Identifier, AttributeModifier>> modifiersByOperation;
    private final Map<Identifier, AttributeModifier> modifierById;
    private final Map<Identifier, AttributeModifier> permanentModifiers;
    private double baseValue;
    private boolean dirty;
    private double cachedValue;
    private final Consumer<AttributeInstance> onDirty;
    
    public AttributeInstance(final Holder<Attribute> attribute, final Consumer<AttributeInstance> onDirty) {
        this.modifiersByOperation = (Map<AttributeModifier.Operation, Map<Identifier, AttributeModifier>>)Maps.newEnumMap(AttributeModifier.Operation.class);
        this.modifierById = (Map<Identifier, AttributeModifier>)(UniverseConfig.enableAsynchronousTracker ? Object2ObjectMaps.synchronize(new Object2ObjectArrayMap<Identifier, AttributeModifier>(), this) : new Object2ObjectArrayMap<Object, Object>());
        this.permanentModifiers = new Object2ObjectArrayMap<Identifier, AttributeModifier>();
        this.dirty = true;
        this.attribute = attribute;
        this.onDirty = onDirty;
        this.baseValue = attribute.value().getDefaultValue();
    }
    
    public Holder<Attribute> getAttribute() {
        return this.attribute;
    }
    
    public double getBaseValue() {
        return this.baseValue;
    }
    
    public void setBaseValue(final double baseValue) {
        if (baseValue != this.baseValue) {
            this.baseValue = baseValue;
            this.setDirty();
        }
    }
    
    @VisibleForTesting
    Map<Identifier, AttributeModifier> getModifiers(final AttributeModifier.Operation operation) {
        return this.modifiersByOperation.computeIfAbsent(operation, operation1 -> new Object2ObjectOpenHashMap());
    }
    
    public Set<AttributeModifier> getModifiers() {
        return (Set<AttributeModifier>)ImmutableSet.copyOf((Collection<?>)this.modifierById.values());
    }
    
    public Set<AttributeModifier> getPermanentModifiers() {
        return (Set<AttributeModifier>)ImmutableSet.copyOf((Collection<?>)this.permanentModifiers.values());
    }
    
    public AttributeModifier getModifier(final Identifier id) {
        return this.modifierById.get(id);
    }
    
    public boolean hasModifier(final Identifier id) {
        return this.modifierById.get(id) != null;
    }
    
    private void addModifier(final AttributeModifier modifier) {
        final AttributeModifier attributeModifier = this.modifierById.putIfAbsent(modifier.id(), modifier);
        if (attributeModifier != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }
        this.setDirty();
    }
    
    public void addOrUpdateTransientModifier(final AttributeModifier modifier) {
        final AttributeModifier attributeModifier = this.modifierById.put(modifier.id(), modifier);
        if (modifier != attributeModifier) {
            this.setDirty();
        }
    }
    
    public void addTransientModifier(final AttributeModifier modifier) {
        this.addModifier(modifier);
    }
    
    public void addOrReplacePermanentModifier(final AttributeModifier modifier) {
        this.removeModifier(modifier.id());
        this.addModifier(modifier);
        this.permanentModifiers.put(modifier.id(), modifier);
    }
    
    public void addPermanentModifier(final AttributeModifier modifier) {
        this.addModifier(modifier);
        this.permanentModifiers.put(modifier.id(), modifier);
    }
    
    public void addPermanentModifiers(final Collection<AttributeModifier> modifiers) {
        for (final AttributeModifier attributeModifier : modifiers) {
            this.addPermanentModifier(attributeModifier);
        }
    }
    
    protected void setDirty() {
        this.dirty = true;
        this.onDirty.accept(this);
    }
    
    public void removeModifier(final AttributeModifier modifier) {
        this.removeModifier(modifier.id());
    }
    
    public boolean removeModifier(final Identifier id) {
        final AttributeModifier attributeModifier = this.modifierById.remove(id);
        if (attributeModifier == null) {
            return false;
        }
        this.permanentModifiers.remove(id);
        this.setDirty();
        return true;
    }
    
    public void removeModifiers() {
        for (final AttributeModifier attributeModifier : this.getModifiers()) {
            this.removeModifier(attributeModifier);
        }
    }
    
    public double getValue() {
        if (!this.dirty) {
            return this.cachedValue;
        }
        final double value = this.calculateValue();
        this.cachedValue = value;
        this.dirty = false;
        return value;
    }
    
    private double calculateValue() {
        final double baseValue = this.getBaseValue();
        final MobEffect.AttributeTemplate swiftnessModifierTemplate = UniverseConfig.useSwiftnessCurveAlgorithm ? MobEffects.SPEED.value().attributeModifiers.get(Attributes.MOVEMENT_SPEED) : null;
        double additionSum = 0.0;
        double multiplyBaseSum = 0.0;
        double multiplyTotalProduct = 1.0;
        for (final AttributeModifier modifier : this.modifierById.values()) {
            final AttributeModifier.Operation operation = modifier.operation();
            switch (operation) {
                case ADD_VALUE: {
                    additionSum += modifier.amount();
                    continue;
                }
                case ADD_MULTIPLIED_BASE: {
                    multiplyBaseSum += modifier.amount();
                    continue;
                }
                case ADD_MULTIPLIED_TOTAL: {
                    multiplyTotalProduct *= 1.0 + modifier.amount();
                    if (swiftnessModifierTemplate != null && swiftnessModifierTemplate.id().equals(modifier.id())) {
                        multiplyTotalProduct += baseValue * UniverseConfig.speedIncrementalModifier;
                        continue;
                    }
                    continue;
                }
            }
        }
        return this.attribute.value().sanitizeValue((baseValue + additionSum) * (1.0 + multiplyBaseSum) * multiplyTotalProduct);
    }
    
    private Collection<AttributeModifier> getModifiersOrEmpty(final AttributeModifier.Operation operation) {
        return (Collection<AttributeModifier>)Collections.emptyList();
    }
    
    public void replaceFrom(final AttributeInstance instance) {
        this.baseValue = instance.baseValue;
        this.modifierById.clear();
        this.modifierById.putAll(instance.modifierById);
        this.permanentModifiers.clear();
        this.permanentModifiers.putAll(instance.permanentModifiers);
        this.setDirty();
    }
    
    public Packed pack() {
        if (UniverseConfig.enableAsynchronousTracker) {
            synchronized (this) {
                return new Packed(this.attribute, this.baseValue, List.copyOf((Collection<? extends AttributeModifier>)this.permanentModifiers.values()));
            }
        }
        return new Packed(this.attribute, this.baseValue, List.copyOf((Collection<? extends AttributeModifier>)this.permanentModifiers.values()));
    }
    
    public void apply(final Packed instance) {
        this.baseValue = instance.baseValue;
        for (final AttributeModifier attributeModifier : instance.modifiers) {
            this.modifierById.put(attributeModifier.id(), attributeModifier);
            this.permanentModifiers.put(attributeModifier.id(), attributeModifier);
        }
        this.setDirty();
    }
    
    record Packed(Holder<Attribute> attribute, double baseValue, List<AttributeModifier> modifiers) {
        public static final Codec<Packed> CODEC;
        public static final Codec<List<Packed>> LIST_CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("id").forGetter(Packed::attribute), Codec.DOUBLE.fieldOf("base").orElse(0.0).forGetter(Packed::baseValue), AttributeModifier.CODEC.listOf().optionalFieldOf("modifiers", List.of()).forGetter(Packed::modifiers)).apply(instance, Packed::new));
            LIST_CODEC = Packed.CODEC.listOf();
        }
    }
}
