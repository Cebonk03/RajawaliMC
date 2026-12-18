// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.client;

import org.intellij.lang.annotations.Subst;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
record ClientTextureAssetImpl(Key identifier, Key texturePath) implements ClientTextureAsset {
    static Key pathFromIdentifier(@Subst("") final Key identifier) {
        return Key.key(identifier.namespace(), "textures/" + identifier.value() + ".png");
    }
}
