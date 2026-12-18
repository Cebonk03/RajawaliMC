/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import org.bukkit.entity.ZombieNautilus;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ZombieNautilusVariantRegistryEntry {
    public ClientTextureAsset clientTextureAsset();

    public Model model();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends ZombieNautilusVariantRegistryEntry,
    RegistryBuilder<ZombieNautilus.Variant> {
        @Contract(value="_ -> this", mutates="this")
        public Builder clientTextureAsset(ClientTextureAsset var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder model(Model var1);
    }

    public static enum Model {
        NORMAL,
        WARM;

    }
}

