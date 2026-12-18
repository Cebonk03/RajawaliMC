// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.world.phys.Vec3;

public sealed interface EnvironmentAttributeLayer<Value> permits Constant, TimeBased, Positional
{
    @FunctionalInterface
    public non-sealed interface TimeBased<Value> extends EnvironmentAttributeLayer<Value>
    {
        Value applyTimeBased(final Value p0, final int p1);
    }
    
    @FunctionalInterface
    public non-sealed interface Positional<Value> extends EnvironmentAttributeLayer<Value>
    {
        Value applyPositional(final Value p0, final Vec3 p1, final SpatialAttributeInterpolator p2);
    }
    
    @FunctionalInterface
    public non-sealed interface Constant<Value> extends EnvironmentAttributeLayer<Value>
    {
        Value applyConstant(final Value p0);
    }
}
