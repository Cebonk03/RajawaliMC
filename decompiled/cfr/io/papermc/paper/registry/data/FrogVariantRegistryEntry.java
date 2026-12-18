/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.bukkit.entity.Frog;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface FrogVariantRegistryEntry {
    public ClientTextureAsset clientTextureAsset();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends FrogVariantRegistryEntry,
    RegistryBuilder<Frog.Variant> {
        @Contract(value="_ -> this", mutates="this")
        public Builder clientTextureAsset(ClientTextureAsset var1);
    }
}

