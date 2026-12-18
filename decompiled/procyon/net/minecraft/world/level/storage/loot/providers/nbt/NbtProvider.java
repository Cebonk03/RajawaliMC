// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.nbt;

import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContext;

public interface NbtProvider
{
    Tag get(final LootContext p0);
    
    Set<ContextKey<?>> getReferencedContextParams();
    
    LootNbtProviderType getType();
}
