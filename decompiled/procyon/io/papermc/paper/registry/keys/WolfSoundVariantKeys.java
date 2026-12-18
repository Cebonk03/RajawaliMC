// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Wolf;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class WolfSoundVariantKeys
{
    public static final TypedKey<Wolf.SoundVariant> ANGRY;
    public static final TypedKey<Wolf.SoundVariant> BIG;
    public static final TypedKey<Wolf.SoundVariant> CLASSIC;
    public static final TypedKey<Wolf.SoundVariant> CUTE;
    public static final TypedKey<Wolf.SoundVariant> GRUMPY;
    public static final TypedKey<Wolf.SoundVariant> PUGLIN;
    public static final TypedKey<Wolf.SoundVariant> SAD;
    
    private WolfSoundVariantKeys() {
    }
    
    public static TypedKey<Wolf.SoundVariant> create(final Key key) {
        return TypedKey.create(RegistryKey.WOLF_SOUND_VARIANT, key);
    }
    
    static {
        ANGRY = create(Key.key("angry"));
        BIG = create(Key.key("big"));
        CLASSIC = create(Key.key("classic"));
        CUTE = create(Key.key("cute"));
        GRUMPY = create(Key.key("grumpy"));
        PUGLIN = create(Key.key("puglin"));
        SAD = create(Key.key("sad"));
    }
}
