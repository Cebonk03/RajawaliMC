// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import it.unimi.dsi.fastutil.objects.Reference2DoubleArrayMap;

public class SpatialAttributeInterpolator
{
    private final Reference2DoubleArrayMap<EnvironmentAttributeMap> weightsBySource;
    
    public SpatialAttributeInterpolator() {
        this.weightsBySource = (Reference2DoubleArrayMap<EnvironmentAttributeMap>)new Reference2DoubleArrayMap();
    }
    
    public void clear() {
        this.weightsBySource.clear();
    }
    
    public SpatialAttributeInterpolator accumulate(final double weight, final EnvironmentAttributeMap attributes) {
        this.weightsBySource.mergeDouble((Object)attributes, weight, Double::sum);
        return this;
    }
    
    public <Value> Value applyAttributeLayer(final EnvironmentAttribute<Value> attribute, final Value value) {
        if (this.weightsBySource.isEmpty()) {
            return value;
        }
        if (this.weightsBySource.size() == 1) {
            final EnvironmentAttributeMap environmentAttributeMap = (EnvironmentAttributeMap)this.weightsBySource.keySet().iterator().next();
            return environmentAttributeMap.applyModifier(attribute, value);
        }
        final LerpFunction<Value> lerpFunction = attribute.type().spatialLerp();
        Value object = null;
        double d = 0.0;
        for (final Reference2DoubleMap.Entry<EnvironmentAttributeMap> entry : Reference2DoubleMaps.fastIterable((Reference2DoubleMap)this.weightsBySource)) {
            final EnvironmentAttributeMap environmentAttributeMap2 = (EnvironmentAttributeMap)entry.getKey();
            final double doubleValue = entry.getDoubleValue();
            final Value object2 = environmentAttributeMap2.applyModifier(attribute, value);
            d += doubleValue;
            if (object == null) {
                object = object2;
            }
            else {
                final float f = (float)(doubleValue / d);
                object = lerpFunction.apply(f, object, object2);
            }
        }
        return Objects.requireNonNull(object);
    }
}
