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
public final class WolfVariantKeys
{
    public static final TypedKey<Wolf.Variant> ASHEN;
    public static final TypedKey<Wolf.Variant> BLACK;
    public static final TypedKey<Wolf.Variant> CHESTNUT;
    public static final TypedKey<Wolf.Variant> PALE;
    public static final TypedKey<Wolf.Variant> RUSTY;
    public static final TypedKey<Wolf.Variant> SNOWY;
    public static final TypedKey<Wolf.Variant> SPOTTED;
    public static final TypedKey<Wolf.Variant> STRIPED;
    public static final TypedKey<Wolf.Variant> WOODS;
    
    private WolfVariantKeys() {
    }
    
    public static TypedKey<Wolf.Variant> create(final Key key) {
        return TypedKey.create(RegistryKey.WOLF_VARIANT, key);
    }
    
    static {
        ASHEN = create(Key.key("ashen"));
        BLACK = create(Key.key("black"));
        CHESTNUT = create(Key.key("chestnut"));
        PALE = create(Key.key("pale"));
        RUSTY = create(Key.key("rusty"));
        SNOWY = create(Key.key("snowy"));
        SPOTTED = create(Key.key("spotted"));
        STRIPED = create(Key.key("striped"));
        WOODS = create(Key.key("woods"));
    }
}
