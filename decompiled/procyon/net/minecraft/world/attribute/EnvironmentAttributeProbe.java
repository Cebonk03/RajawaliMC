// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biome;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import java.util.function.Function;
import java.util.Map;

public class EnvironmentAttributeProbe
{
    private final Map<EnvironmentAttribute<?>, ValueProbe<?>> valueProbes;
    private final Function<EnvironmentAttribute<?>, ValueProbe<?>> valueProbeFactory;
    Level level;
    Vec3 position;
    final SpatialAttributeInterpolator biomeInterpolator;
    
    public EnvironmentAttributeProbe() {
        this.valueProbes = new Reference2ObjectOpenHashMap<EnvironmentAttribute<?>, ValueProbe<?>>();
        this.valueProbeFactory = (Function<EnvironmentAttribute<?>, ValueProbe<?>>)(environmentAttribute -> new ValueProbe(environmentAttribute));
        this.biomeInterpolator = new SpatialAttributeInterpolator();
    }
    
    public void reset() {
        this.level = null;
        this.position = null;
        this.biomeInterpolator.clear();
        this.valueProbes.clear();
    }
    
    public void tick(final Level level, final Vec3 pos) {
        this.level = level;
        this.position = pos;
        this.valueProbes.values().removeIf(ValueProbe::tick);
        this.biomeInterpolator.clear();
        final Vec3 scale = pos.scale(0.25);
        final BiomeManager biomeManager = level.getBiomeManager();
        Objects.requireNonNull(biomeManager);
        GaussianSampler.sample(scale, biomeManager::getNoiseBiomeAtQuart, (weight, value) -> this.biomeInterpolator.accumulate(weight, value.value().getAttributes()));
    }
    
    public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final float partialTick) {
        final ValueProbe<Value> valueProbe = (ValueProbe<Value>)this.valueProbes.computeIfAbsent(attribute, this.valueProbeFactory);
        return valueProbe.get(attribute, partialTick);
    }
    
    class ValueProbe<Value>
    {
        private Value lastValue;
        private Value newValue;
        
        public ValueProbe(final EnvironmentAttribute<Value> attribute) {
            final Value valueFromLevel = this.getValueFromLevel(attribute);
            this.lastValue = valueFromLevel;
            this.newValue = valueFromLevel;
        }
        
        private Value getValueFromLevel(final EnvironmentAttribute<Value> attribute) {
            return (EnvironmentAttributeProbe.this.level != null && EnvironmentAttributeProbe.this.position != null) ? EnvironmentAttributeProbe.this.level.environmentAttributes().getValue(attribute, EnvironmentAttributeProbe.this.position, EnvironmentAttributeProbe.this.biomeInterpolator) : attribute.defaultValue();
        }
        
        public boolean tick() {
            if (this.newValue == null) {
                return true;
            }
            this.lastValue = this.newValue;
            this.newValue = null;
            return false;
        }
        
        public Value get(final EnvironmentAttribute<Value> attribute, final float partialTick) {
            if (this.newValue == null) {
                this.newValue = this.getValueFromLevel(attribute);
            }
            return attribute.type().partialTickLerp().apply(partialTick, this.lastValue, this.newValue);
        }
    }
}
