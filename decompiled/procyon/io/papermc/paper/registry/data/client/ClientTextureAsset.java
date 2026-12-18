// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.client;

import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ClientTextureAsset
{
    Key identifier();
    
    Key texturePath();
    
    @Contract("_,_ -> new")
    default ClientTextureAsset clientTextureAsset(final Key identifier, final Key texturePath) {
        return new ClientTextureAssetImpl(identifier, texturePath);
    }
    
    @Contract("_ -> new")
    default ClientTextureAsset clientTextureAsset(final Key identifier) {
        return new ClientTextureAssetImpl(identifier, ClientTextureAssetImpl.pathFromIdentifier(identifier));
    }
    
    @Contract("_ -> new")
    default ClientTextureAsset clientTextureAsset(@KeyPattern final String identifier) {
        return clientTextureAsset(Key.key(identifier));
    }
}
