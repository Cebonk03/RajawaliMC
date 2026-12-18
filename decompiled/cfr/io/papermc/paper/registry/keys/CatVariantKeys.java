/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Cat;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class CatVariantKeys {
    public static final TypedKey<Cat.Type> ALL_BLACK = CatVariantKeys.create(Key.key("all_black"));
    public static final TypedKey<Cat.Type> BLACK = CatVariantKeys.create(Key.key("black"));
    public static final TypedKey<Cat.Type> BRITISH_SHORTHAIR = CatVariantKeys.create(Key.key("british_shorthair"));
    public static final TypedKey<Cat.Type> CALICO = CatVariantKeys.create(Key.key("calico"));
    public static final TypedKey<Cat.Type> JELLIE = CatVariantKeys.create(Key.key("jellie"));
    public static final TypedKey<Cat.Type> PERSIAN = CatVariantKeys.create(Key.key("persian"));
    public static final TypedKey<Cat.Type> RAGDOLL = CatVariantKeys.create(Key.key("ragdoll"));
    public static final TypedKey<Cat.Type> RED = CatVariantKeys.create(Key.key("red"));
    public static final TypedKey<Cat.Type> SIAMESE = CatVariantKeys.create(Key.key("siamese"));
    public static final TypedKey<Cat.Type> TABBY = CatVariantKeys.create(Key.key("tabby"));
    public static final TypedKey<Cat.Type> WHITE = CatVariantKeys.create(Key.key("white"));
    private static transient /* synthetic */ String SWGZYgTRrH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CatVariantKeys() {
    }

    public static TypedKey<Cat.Type> create(Key key) {
        return TypedKey.create(RegistryKey.CAT_VARIANT, key);
    }
}

