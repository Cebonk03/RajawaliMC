/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.key.Key;
import org.bukkit.block.banner.PatternType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BannerPatternRegistryEntry {
    public Key assetId();

    public String translationKey();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends BannerPatternRegistryEntry,
    RegistryBuilder<PatternType> {
        @Contract(value="_ -> this", mutates="this")
        public Builder assetId(Key var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder translationKey(String var1);
    }
}

