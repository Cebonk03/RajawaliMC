/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.client;

import io.papermc.paper.registry.data.client.ClientTextureAsset;
import net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;
import org.jspecify.annotations.NullMarked;

@NullMarked
record ClientTextureAssetImpl(Key identifier, Key texturePath) implements ClientTextureAsset
{
    private static transient /* synthetic */ String GzBZuguTpJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static Key pathFromIdentifier(@Subst(value="") Key identifier) {
        return Key.key(identifier.namespace(), "textures/" + identifier.value() + ".png");
    }
}

