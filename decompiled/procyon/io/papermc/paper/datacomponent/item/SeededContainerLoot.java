// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SeededContainerLoot
{
    @Contract(value = "_, _ -> new", pure = true)
    default SeededContainerLoot seededContainerLoot(final Key lootTableKey, final long seed) {
        return seededContainerLoot(lootTableKey).seed(seed).build();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default Builder seededContainerLoot(final Key lootTableKey) {
        return ItemComponentTypesBridge.bridge().seededContainerLoot(lootTableKey);
    }
    
    @Contract(pure = true)
    Key lootTable();
    
    @Contract(pure = true)
    long seed();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<SeededContainerLoot>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder lootTable(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder seed(final long p0);
    }
}
