// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

@FunctionalInterface
public interface EntityProcessor
{
    public static final EntityProcessor NOP = entity -> entity;
    
    Entity process(final Entity p0);
}
