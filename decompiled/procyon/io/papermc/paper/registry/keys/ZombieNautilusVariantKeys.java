// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.ZombieNautilus;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class ZombieNautilusVariantKeys
{
    public static final TypedKey<ZombieNautilus.Variant> TEMPERATE;
    public static final TypedKey<ZombieNautilus.Variant> WARM;
    
    private ZombieNautilusVariantKeys() {
    }
    
    public static TypedKey<ZombieNautilus.Variant> create(final Key key) {
        return TypedKey.create(RegistryKey.ZOMBIE_NAUTILUS_VARIANT, key);
    }
    
    static {
        TEMPERATE = create(Key.key("temperate"));
        WARM = create(Key.key("warm"));
    }
}
