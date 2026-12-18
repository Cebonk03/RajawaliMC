/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.bukkit.entity.Wolf;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface WolfVariantRegistryEntry {
    public ClientTextureAsset angryClientTextureAsset();

    public ClientTextureAsset wildClientTextureAsset();

    public ClientTextureAsset tameClientTextureAsset();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends WolfVariantRegistryEntry,
    RegistryBuilder<Wolf.Variant> {
        @Contract(value="_ -> this", mutates="this")
        public Builder angryClientTextureAsset(ClientTextureAsset var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder wildClientTextureAsset(ClientTextureAsset var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder tameClientTextureAsset(ClientTextureAsset var1);
    }
}

