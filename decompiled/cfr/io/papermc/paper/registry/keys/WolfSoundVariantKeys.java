/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Wolf;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class WolfSoundVariantKeys {
    public static final TypedKey<Wolf.SoundVariant> ANGRY = WolfSoundVariantKeys.create(Key.key("angry"));
    public static final TypedKey<Wolf.SoundVariant> BIG = WolfSoundVariantKeys.create(Key.key("big"));
    public static final TypedKey<Wolf.SoundVariant> CLASSIC = WolfSoundVariantKeys.create(Key.key("classic"));
    public static final TypedKey<Wolf.SoundVariant> CUTE = WolfSoundVariantKeys.create(Key.key("cute"));
    public static final TypedKey<Wolf.SoundVariant> GRUMPY = WolfSoundVariantKeys.create(Key.key("grumpy"));
    public static final TypedKey<Wolf.SoundVariant> PUGLIN = WolfSoundVariantKeys.create(Key.key("puglin"));
    public static final TypedKey<Wolf.SoundVariant> SAD = WolfSoundVariantKeys.create(Key.key("sad"));
    private static transient /* synthetic */ String XimGdqtFhx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WolfSoundVariantKeys() {
    }

    public static TypedKey<Wolf.SoundVariant> create(Key key) {
        return TypedKey.create(RegistryKey.WOLF_SOUND_VARIANT, key);
    }
}

