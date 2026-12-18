/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import org.bukkit.GameEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface GameEventRegistryEntry {
    public @Range(from=0L, to=0x7FFFFFFFL) int range();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends GameEventRegistryEntry,
    RegistryBuilder<GameEvent> {
        @Contract(value="_ -> this", mutates="this")
        public Builder range(@Range(from=0L, to=0x7FFFFFFFL) int var1);
    }
}

