// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.Iterator;
import java.util.HashMap;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.SharedConstants;
import java.util.stream.Stream;
import net.minecraft.world.level.dimension.DimensionType;
import java.util.function.LongSupplier;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.Objects;
import net.minecraft.world.level.Level;
import java.util.Collection;
import java.util.ArrayList;
import com.universeprojects.registry.modifiers.stable.impl.EnvironmentModifier;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;

public class EnvironmentAttributeSystem implements EnvironmentAttributeReader
{
    private final Map<EnvironmentAttribute<?>, ValueSampler<?>> attributeSamplers;
    private final ValueSampler[] attributeSamplersArr;
    
    EnvironmentAttributeSystem(final Map<EnvironmentAttribute<?>, List<EnvironmentAttributeLayer<?>>> layersByAttribute) {
        this.attributeSamplers = new Reference2ObjectOpenHashMap<EnvironmentAttribute<?>, ValueSampler<?>>();
        this.attributeSamplersArr = new ValueSampler[EnvironmentModifier.ENVIRONMENT_ATTRIBUTES_COUNT];
        layersByAttribute.forEach((attribute, layers) -> {
            final ValueSampler<?> valueSampler = this.bakeLayerSampler((EnvironmentAttribute<?>)attribute, layers);
            this.attributeSamplers.put(attribute, valueSampler);
            this.attributeSamplersArr[attribute.index] = valueSampler;
        });
    }
    
    private <Value> ValueSampler<Value> bakeLayerSampler(final EnvironmentAttribute<Value> attribute, final List<? extends EnvironmentAttributeLayer<?>> untypedLayers) {
        final List<EnvironmentAttributeLayer<Value>> list = new ArrayList<EnvironmentAttributeLayer<Value>>((Collection<? extends EnvironmentAttributeLayer<Value>>)untypedLayers);
        Value object = attribute.defaultValue();
        while (!list.isEmpty()) {
            final EnvironmentAttributeLayer.Constant<Value> first = list.getFirst();
            if (!(first instanceof EnvironmentAttributeLayer.Constant)) {
                break;
            }
            final EnvironmentAttributeLayer.Constant<Value> constant = first;
            object = constant.applyConstant(object);
            list.removeFirst();
        }
        final boolean flag = list.stream().anyMatch(environmentAttributeLayer -> environmentAttributeLayer instanceof EnvironmentAttributeLayer.Positional);
        return new ValueSampler<Value>(attribute, object, List.copyOf((Collection<? extends EnvironmentAttributeLayer<Value>>)list), flag);
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    static void addDefaultLayers(final Builder builder, final Level level) {
        final RegistryAccess registryAccess = level.registryAccess();
        final BiomeManager biomeManager = level.getBiomeManager();
        Objects.requireNonNull(level);
        final LongSupplier longSupplier = level::getDayTime;
        addDimensionLayer(builder, level.dimensionType());
        addBiomeLayer(builder, (HolderLookup<Biome>)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME), biomeManager);
        level.dimensionType().timelines().forEach(holder -> builder.addTimelineLayer(holder, longSupplier));
        if (level.canHaveWeather()) {
            WeatherAttributes.addBuiltinLayers(builder, WeatherAttributes.WeatherAccess.from(level));
        }
    }
    
    private static void addDimensionLayer(final Builder builder, final DimensionType dimensionType) {
        builder.addConstantLayer(dimensionType.attributes());
    }
    
    private static void addBiomeLayer(final Builder builder, final HolderLookup<Biome> biomes, final BiomeManager biomeManager) {
        final Stream<EnvironmentAttribute<?>> stream = biomes.listElements().flatMap(reference -> reference.value().getAttributes().keySet().stream()).distinct();
        stream.forEach(environmentAttribute -> addBiomeLayerForAttribute(builder, (EnvironmentAttribute<Object>)environmentAttribute, biomeManager));
    }
    
    private static <Value> void addBiomeLayerForAttribute(final Builder builder, final EnvironmentAttribute<Value> attribute, final BiomeManager biomeManager) {
        builder.addPositionalLayer(attribute, (baseValue, pos, biomeInterpolator) -> {
            if (biomeInterpolator != null && attribute.isSpatiallyInterpolated()) {
                return biomeInterpolator.applyAttributeLayer(attribute, baseValue);
            }
            else {
                final Holder<Biome> noiseBiomeAtPosition = biomeManager.getNoiseBiomeAtPosition(pos.x, pos.y, pos.z);
                return noiseBiomeAtPosition.value().getAttributes().applyModifier(attribute, baseValue);
            }
        });
    }
    
    public void invalidateTickCache() {
        this.attributeSamplers.values().forEach(ValueSampler::invalidateTickCache);
    }
    
    private <Value> ValueSampler<Value> getValueSampler(final EnvironmentAttribute<Value> attribute) {
        return this.attributeSamplersArr[attribute.index];
    }
    
    @Override
    public <Value> Value getDimensionValue(final EnvironmentAttribute<Value> attribute) {
        if (SharedConstants.IS_RUNNING_IN_IDE && attribute.isPositional()) {
            throw new IllegalStateException("Position must always be provided for positional attribute " + String.valueOf(attribute));
        }
        final ValueSampler<Value> valueSampler = this.getValueSampler(attribute);
        return (valueSampler == null) ? attribute.defaultValue() : valueSampler.getDimensionValue();
    }
    
    @Override
    public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
        final ValueSampler<Value> valueSampler = this.getValueSampler(attribute);
        return (valueSampler == null) ? attribute.defaultValue() : valueSampler.getValue(pos, biomeInterpolator);
    }
    
    @VisibleForTesting
     <Value> Value getConstantBaseValue(final EnvironmentAttribute<Value> attribute) {
        final ValueSampler<Value> valueSampler = this.getValueSampler(attribute);
        return (valueSampler != null) ? valueSampler.baseValue : attribute.defaultValue();
    }
    
    @VisibleForTesting
    boolean isAffectedByPosition(final EnvironmentAttribute<?> attribute) {
        final ValueSampler<?> valueSampler = this.getValueSampler(attribute);
        return valueSampler != null && valueSampler.isAffectedByPosition;
    }
    
    public static class Builder
    {
        private final Map<EnvironmentAttribute<?>, List<EnvironmentAttributeLayer<?>>> layersByAttribute;
        
        Builder() {
            this.layersByAttribute = new HashMap<EnvironmentAttribute<?>, List<EnvironmentAttributeLayer<?>>>();
        }
        
        public Builder addDefaultLayers(final Level level) {
            EnvironmentAttributeSystem.addDefaultLayers(this, level);
            return this;
        }
        
        public Builder addConstantLayer(final EnvironmentAttributeMap attributes) {
            for (final EnvironmentAttribute<?> environmentAttribute : attributes.keySet()) {
                this.addConstantEntry(environmentAttribute, attributes);
            }
            return this;
        }
        
        private <Value> Builder addConstantEntry(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeMap attributes) {
            final EnvironmentAttributeMap.Entry<Value, ?> entry = attributes.get(attribute);
            if (entry == null) {
                throw new IllegalArgumentException("Missing attribute " + String.valueOf(attribute));
            }
            final EnvironmentAttributeMap.Entry<Value, ?> obj = entry;
            Objects.requireNonNull(obj);
            return this.addConstantLayer(attribute, (EnvironmentAttributeLayer.Constant<Value>)obj::applyModifier);
        }
        
        public <Value> Builder addConstantLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.Constant<Value> layer) {
            return this.addLayer(attribute, layer);
        }
        
        public <Value> Builder addTimeBasedLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.TimeBased<Value> layer) {
            return this.addLayer(attribute, layer);
        }
        
        public <Value> Builder addPositionalLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.Positional<Value> layer) {
            return this.addLayer(attribute, layer);
        }
        
        private <Value> Builder addLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer<Value> layer) {
            this.layersByAttribute.computeIfAbsent((EnvironmentAttribute<?>)attribute, environmentAttribute -> new ArrayList()).add((Object)layer);
            return this;
        }
        
        public Builder addTimelineLayer(final Holder<Timeline> timeline, final LongSupplier dayTimeGetter) {
            for (final EnvironmentAttribute<?> environmentAttribute : timeline.value().attributes()) {
                this.addTimelineLayerForAttribute(timeline, environmentAttribute, dayTimeGetter);
            }
            return this;
        }
        
        private <Value> void addTimelineLayerForAttribute(final Holder<Timeline> timeline, final EnvironmentAttribute<Value> attribute, final LongSupplier dayTimeGetter) {
            this.addTimeBasedLayer(attribute, timeline.value().createTrackSampler(attribute, dayTimeGetter));
        }
        
        public EnvironmentAttributeSystem build() {
            return new EnvironmentAttributeSystem(this.layersByAttribute);
        }
    }
    
    static class ValueSampler<Value>
    {
        private final EnvironmentAttribute<Value> attribute;
        final Value baseValue;
        private final List<EnvironmentAttributeLayer<Value>> layers;
        final boolean isAffectedByPosition;
        private Value cachedTickValue;
        private int cacheTickId;
        
        ValueSampler(final EnvironmentAttribute<Value> attribute, final Value baseValue, final List<EnvironmentAttributeLayer<Value>> layers, final boolean isAffectedByPosition) {
            this.attribute = attribute;
            this.baseValue = baseValue;
            this.layers = layers;
            this.isAffectedByPosition = isAffectedByPosition;
        }
        
        public void invalidateTickCache() {
            this.cachedTickValue = null;
            ++this.cacheTickId;
        }
        
        public Value getDimensionValue() {
            if (this.cachedTickValue != null) {
                return this.cachedTickValue;
            }
            final Value object = this.computeValueNotPositional();
            return this.cachedTickValue = object;
        }
        
        public Value getValue(final Vec3 vec3, final SpatialAttributeInterpolator biomeInterpolator) {
            return this.isAffectedByPosition ? this.computeValuePositional(vec3, biomeInterpolator) : this.getDimensionValue();
        }
        
        private Value computeValuePositional(final Vec3 vec3, final SpatialAttributeInterpolator biomeInterpolator) {
            Value object = this.baseValue;
            for (EnvironmentAttributeLayer<Value> obj : this.layers) {
                final EnvironmentAttributeLayer<Value> environmentAttributeLayer = obj;
                Objects.requireNonNull(obj);
                final EnvironmentAttributeLayer<Value> environmentAttributeLayer2 = obj;
                object = switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_12.invoke(environmentAttributeLayer2, false)) {
                    case 0 -> {
                        final EnvironmentAttributeLayer.Constant<Value> constant = (EnvironmentAttributeLayer.Constant<Value>)environmentAttributeLayer2;
                        yield constant.applyConstant(object);
                    }
                    case 1 -> {
                        final EnvironmentAttributeLayer.TimeBased<Value> timeBased = (EnvironmentAttributeLayer.TimeBased<Value>)environmentAttributeLayer2;
                        yield timeBased.applyTimeBased(object, this.cacheTickId);
                    }
                    case 2 -> {
                        final EnvironmentAttributeLayer.Positional<Value> positional = (EnvironmentAttributeLayer.Positional<Value>)environmentAttributeLayer2;
                        yield positional.applyPositional(object, Objects.requireNonNull(vec3), biomeInterpolator);
                    }
                    default -> throw new MatchException(null, null);
                };
            }
            return this.attribute.sanitizeValue(object);
        }
        
        private Value computeValueNotPositional() {
            Value object = this.baseValue;
            for (EnvironmentAttributeLayer<Value> obj : this.layers) {
                final EnvironmentAttributeLayer<Value> environmentAttributeLayer = obj;
                Objects.requireNonNull(obj);
                final EnvironmentAttributeLayer<Value> environmentAttributeLayer2 = obj;
                object = switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_13.invoke(environmentAttributeLayer2, false)) {
                    case 0 -> {
                        final EnvironmentAttributeLayer.Constant<Value> constant = (EnvironmentAttributeLayer.Constant<Value>)environmentAttributeLayer2;
                        yield constant.applyConstant(object);
                    }
                    case 1 -> {
                        final EnvironmentAttributeLayer.TimeBased<Value> timeBased = (EnvironmentAttributeLayer.TimeBased<Value>)environmentAttributeLayer2;
                        yield timeBased.applyTimeBased(object, this.cacheTickId);
                    }
                    case 2 -> {
                        final EnvironmentAttributeLayer.Positional<Value> positional = (EnvironmentAttributeLayer.Positional<Value>)environmentAttributeLayer2;
                        yield object;
                    }
                    default -> throw new MatchException(null, null);
                };
            }
            return this.attribute.sanitizeValue(object);
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_12
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_12.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_12.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_12.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_12.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_12.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), EnvironmentAttributeLayer.Constant.class, EnvironmentAttributeLayer.TimeBased.class, EnvironmentAttributeLayer.Positional.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_12.fence = 1;
                    ProcyonInvokeDynamicHelper_12.handle = handle;
                    ProcyonInvokeDynamicHelper_12.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_12.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_13
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_13.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_13.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_13.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_13.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_13.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), EnvironmentAttributeLayer.Constant.class, EnvironmentAttributeLayer.TimeBased.class, EnvironmentAttributeLayer.Positional.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_13.fence = 1;
                    ProcyonInvokeDynamicHelper_13.handle = handle;
                    ProcyonInvokeDynamicHelper_13.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_13.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
    }
}
