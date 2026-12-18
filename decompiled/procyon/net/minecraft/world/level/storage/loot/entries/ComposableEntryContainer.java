// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;

@FunctionalInterface
interface ComposableEntryContainer
{
    public static final ComposableEntryContainer ALWAYS_FALSE = (lootContext, entryConsumer) -> false;
    public static final ComposableEntryContainer ALWAYS_TRUE = (lootContext, entryConsumer) -> true;
    
    boolean expand(final LootContext p0, final Consumer<LootPoolEntry> p1);
    
    default ComposableEntryContainer and(final ComposableEntryContainer entry) {
        Objects.requireNonNull(entry);
        return (lootContext, entryConsumer) -> this.expand(lootContext, entryConsumer) && entry.expand(lootContext, entryConsumer);
    }
    
    default ComposableEntryContainer or(final ComposableEntryContainer entry) {
        Objects.requireNonNull(entry);
        return (lootContext, entryConsumer) -> this.expand(lootContext, entryConsumer) || entry.expand(lootContext, entryConsumer);
    }
}
