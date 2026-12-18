// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.util.context.ContextKey;
import java.util.Set;

public interface LootContextUser
{
    default Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of();
    }
    
    default void validate(final ValidationContext context) {
        context.validateContextUsage(this);
    }
}
