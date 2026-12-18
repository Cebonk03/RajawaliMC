/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.attributes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.Nullable;

public class AttributeInstance {
    private final Holder<Attribute> attribute;
    private final Map<AttributeModifier.Operation, Map<Identifier, AttributeModifier>> modifiersByOperation = Maps.newEnumMap(AttributeModifier.Operation.class);
    private final Map<Identifier, AttributeModifier> modifierById = UniverseConfig.enableAsynchronousTracker ? Object2ObjectMaps.synchronize(new Object2ObjectArrayMap(), this) : new Object2ObjectArrayMap<Identifier, AttributeModifier>();
    private final Map<Identifier, AttributeModifier> permanentModifiers = new Object2ObjectArrayMap<Identifier, AttributeModifier>();
    private double baseValue;
    private boolean dirty = true;
    private double cachedValue;
    private final Consumer<AttributeInstance> onDirty;
    private static transient /* synthetic */ String sGtRBmcoEY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AttributeInstance(Holder<Attribute> attribute, Consumer<AttributeInstance> onDirty) {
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

    public void setBaseValue(double baseValue) {
        if (baseValue != this.baseValue) {
            this.baseValue = baseValue;
            this.setDirty();
        }
    }

    @VisibleForTesting
    Map<Identifier, AttributeModifier> getModifiers(AttributeModifier.Operation operation) {
        return this.modifiersByOperation.computeIfAbsent(operation, operation1 -> new Object2ObjectOpenHashMap());
    }

    public Set<AttributeModifier> getModifiers() {
        return ImmutableSet.copyOf(this.modifierById.values());
    }

    public Set<AttributeModifier> getPermanentModifiers() {
        return ImmutableSet.copyOf(this.permanentModifiers.values());
    }

    public @Nullable AttributeModifier getModifier(Identifier id) {
        return this.modifierById.get(id);
    }

    public boolean hasModifier(Identifier id) {
        return this.modifierById.get(id) != null;
    }

    private void addModifier(AttributeModifier modifier) {
        AttributeModifier attributeModifier = this.modifierById.putIfAbsent(modifier.id(), modifier);
        if (attributeModifier != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }
        this.setDirty();
    }

    public void addOrUpdateTransientModifier(AttributeModifier modifier) {
        AttributeModifier attributeModifier = this.modifierById.put(modifier.id(), modifier);
        if (modifier != attributeModifier) {
            this.setDirty();
        }
    }

    public void addTransientModifier(AttributeModifier modifier) {
        this.addModifier(modifier);
    }

    public void addOrReplacePermanentModifier(AttributeModifier modifier) {
        this.removeModifier(modifier.id());
        this.addModifier(modifier);
        this.permanentModifiers.put(modifier.id(), modifier);
    }

    public void addPermanentModifier(AttributeModifier modifier) {
        this.addModifier(modifier);
        this.permanentModifiers.put(modifier.id(), modifier);
    }

    public void addPermanentModifiers(Collection<AttributeModifier> modifiers) {
        for (AttributeModifier attributeModifier : modifiers) {
            this.addPermanentModifier(attributeModifier);
        }
    }

    protected void setDirty() {
        this.dirty = true;
        this.onDirty.accept(this);
    }

    public void removeModifier(AttributeModifier modifier) {
        this.removeModifier(modifier.id());
    }

    public boolean removeModifier(Identifier id) {
        AttributeModifier attributeModifier = this.modifierById.remove(id);
        if (attributeModifier == null) {
            return false;
        }
        this.permanentModifiers.remove(id);
        this.setDirty();
        return true;
    }

    public void removeModifiers() {
        for (AttributeModifier attributeModifier : this.getModifiers()) {
            this.removeModifier(attributeModifier);
        }
    }

    public double getValue() {
        double value;
        if (!this.dirty) {
            return this.cachedValue;
        }
        this.cachedValue = value = this.calculateValue();
        this.dirty = false;
        return value;
    }

    private double calculateValue() {
        double baseValue = this.getBaseValue();
        MobEffect.AttributeTemplate swiftnessModifierTemplate = UniverseConfig.useSwiftnessCurveAlgorithm ? MobEffects.SPEED.value().attributeModifiers.get(Attributes.MOVEMENT_SPEED) : null;
        double additionSum = 0.0;
        double multiplyBaseSum = 0.0;
        double multiplyTotalProduct = 1.0;
        for (AttributeModifier modifier : this.modifierById.values()) {
            AttributeModifier.Operation operation = modifier.operation();
            switch (operation) {
                case ADD_VALUE: {
                    additionSum += modifier.amount();
                    break;
                }
                case ADD_MULTIPLIED_BASE: {
                    multiplyBaseSum += modifier.amount();
                    break;
                }
                case ADD_MULTIPLIED_TOTAL: {
                    multiplyTotalProduct *= 1.0 + modifier.amount();
                    if (swiftnessModifierTemplate == null || !swiftnessModifierTemplate.id().equals(modifier.id())) break;
                    multiplyTotalProduct += baseValue * UniverseConfig.speedIncrementalModifier;
                }
            }
        }
        return this.attribute.value().sanitizeValue((baseValue + additionSum) * (1.0 + multiplyBaseSum) * multiplyTotalProduct);
    }

    private Collection<AttributeModifier> getModifiersOrEmpty(AttributeModifier.Operation operation) {
        return Collections.emptyList();
    }

    public void replaceFrom(AttributeInstance instance) {
        this.baseValue = instance.baseValue;
        this.modifierById.clear();
        this.modifierById.putAll(instance.modifierById);
        this.permanentModifiers.clear();
        this.permanentModifiers.putAll(instance.permanentModifiers);
        this.setDirty();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Packed pack() {
        if (UniverseConfig.enableAsynchronousTracker) {
            AttributeInstance attributeInstance = this;
            synchronized (attributeInstance) {
                return new Packed(this.attribute, this.baseValue, List.copyOf(this.permanentModifiers.values()));
            }
        }
        return new Packed(this.attribute, this.baseValue, List.copyOf(this.permanentModifiers.values()));
    }

    public void apply(Packed instance) {
        this.baseValue = instance.baseValue;
        for (AttributeModifier attributeModifier : instance.modifiers) {
            this.modifierById.put(attributeModifier.id(), attributeModifier);
            this.permanentModifiers.put(attributeModifier.id(), attributeModifier);
        }
        this.setDirty();
    }

    public record Packed(Holder<Attribute> attribute, double baseValue, List<AttributeModifier> modifiers) {
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("id")).forGetter(Packed::attribute), ((MapCodec)Codec.DOUBLE.fieldOf("base")).orElse(0.0).forGetter(Packed::baseValue), AttributeModifier.CODEC.listOf().optionalFieldOf("modifiers", List.of()).forGetter(Packed::modifiers)).apply((Applicative<Packed, ?>)instance, Packed::new));
        public static final Codec<List<Packed>> LIST_CODEC = CODEC.listOf();
        private static transient /* synthetic */ String MEVccuiQix = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

