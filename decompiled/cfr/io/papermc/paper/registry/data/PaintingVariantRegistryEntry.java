/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Art;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PaintingVariantRegistryEntry {
    public @Range(from=1L, to=16L) int width();

    public @Range(from=1L, to=16L) int height();

    public @Nullable Component title();

    public @Nullable Component author();

    public Key assetId();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends PaintingVariantRegistryEntry,
    RegistryBuilder<Art> {
        @Contract(value="_ -> this", mutates="this")
        public Builder width(@Range(from=1L, to=16L) int var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder height(@Range(from=1L, to=16L) int var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder title(@Nullable Component var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder author(@Nullable Component var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder assetId(Key var1);
    }
}

