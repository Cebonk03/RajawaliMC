// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.util.UUID;

public interface UUIDLookup<IdentifiedType extends UniquelyIdentifyable>
{
    IdentifiedType lookup(final UUID p0);
}
