/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Art;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class PaintingVariantTagKeys {
    public static final TagKey<Art> PLACEABLE = PaintingVariantTagKeys.create(Key.key("placeable"));
    private static transient /* synthetic */ String zPPjHhHSNP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaintingVariantTagKeys() {
    }

    public static TagKey<Art> create(Key key) {
        return TagKey.create(RegistryKey.PAINTING_VARIANT, key);
    }
}

