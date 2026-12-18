// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

public sealed interface PrimitiveTag extends Tag permits NumericTag, StringTag
{
    default Tag copy() {
        return this;
    }
}
