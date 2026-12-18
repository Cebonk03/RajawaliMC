/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.client;

import io.papermc.paper.registry.data.client.ClientTextureAssetImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ClientTextureAsset {
    public Key identifier();

    public Key texturePath();

    @Contract(value="_,_ -> new")
    public static ClientTextureAsset clientTextureAsset(Key identifier, Key texturePath) {
        return new ClientTextureAssetImpl(identifier, texturePath);
    }

    @Contract(value="_ -> new")
    public static ClientTextureAsset clientTextureAsset(Key identifier) {
        return new ClientTextureAssetImpl(identifier, ClientTextureAssetImpl.pathFromIdentifier(identifier));
    }

    @Contract(value="_ -> new")
    public static ClientTextureAsset clientTextureAsset(@KeyPattern String identifier) {
        return ClientTextureAsset.clientTextureAsset(Key.key(identifier));
    }
}

