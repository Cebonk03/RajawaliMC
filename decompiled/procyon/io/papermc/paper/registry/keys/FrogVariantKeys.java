// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Frog;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FrogVariantKeys
{
    public static final TypedKey<Frog.Variant> COLD;
    public static final TypedKey<Frog.Variant> TEMPERATE;
    public static final TypedKey<Frog.Variant> WARM;
    
    private FrogVariantKeys() {
    }
    
    public static TypedKey<Frog.Variant> create(final Key key) {
        return TypedKey.create(RegistryKey.FROG_VARIANT, key);
    }
    
    static {
        COLD = create(Key.key("cold"));
        TEMPERATE = create(Key.key("temperate"));
        WARM = create(Key.key("warm"));
    }
}
