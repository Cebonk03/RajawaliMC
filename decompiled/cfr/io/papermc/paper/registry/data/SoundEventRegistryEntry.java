/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.key.Key;
import org.bukkit.Sound;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SoundEventRegistryEntry {
    @Contract(pure=true)
    public Key location();

    @Contract(pure=true)
    public @Nullable Float fixedRange();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends SoundEventRegistryEntry,
    RegistryBuilder<Sound> {
        @Contract(value="_ -> this", mutates="this")
        public Builder location(Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder fixedRange(@Nullable Float var1);
    }
}

