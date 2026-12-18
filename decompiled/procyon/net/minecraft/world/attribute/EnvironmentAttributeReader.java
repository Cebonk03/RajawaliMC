// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

public interface EnvironmentAttributeReader
{
    public static final EnvironmentAttributeReader EMPTY = new EnvironmentAttributeReader() {
        @Override
        public <Value> Value getDimensionValue(final EnvironmentAttribute<Value> attribute) {
            return attribute.defaultValue();
        }
        
        @Override
        public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
            return attribute.defaultValue();
        }
    };
    
     <Value> Value getDimensionValue(final EnvironmentAttribute<Value> p0);
    
    default <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final BlockPos pos) {
        return this.getValue(attribute, Vec3.atCenterOf(pos));
    }
    
    default <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos) {
        return this.getValue(attribute, pos, null);
    }
    
     <Value> Value getValue(final EnvironmentAttribute<Value> p0, final Vec3 p1, final SpatialAttributeInterpolator p2);
}
