// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class TrimMaterialKeys
{
    public static final TypedKey<TrimMaterial> AMETHYST;
    public static final TypedKey<TrimMaterial> COPPER;
    public static final TypedKey<TrimMaterial> DIAMOND;
    public static final TypedKey<TrimMaterial> EMERALD;
    public static final TypedKey<TrimMaterial> GOLD;
    public static final TypedKey<TrimMaterial> IRON;
    public static final TypedKey<TrimMaterial> LAPIS;
    public static final TypedKey<TrimMaterial> NETHERITE;
    public static final TypedKey<TrimMaterial> QUARTZ;
    public static final TypedKey<TrimMaterial> REDSTONE;
    public static final TypedKey<TrimMaterial> RESIN;
    
    private TrimMaterialKeys() {
    }
    
    public static TypedKey<TrimMaterial> create(final Key key) {
        return TypedKey.create(RegistryKey.TRIM_MATERIAL, key);
    }
    
    static {
        AMETHYST = create(Key.key("amethyst"));
        COPPER = create(Key.key("copper"));
        DIAMOND = create(Key.key("diamond"));
        EMERALD = create(Key.key("emerald"));
        GOLD = create(Key.key("gold"));
        IRON = create(Key.key("iron"));
        LAPIS = create(Key.key("lapis"));
        NETHERITE = create(Key.key("netherite"));
        QUARTZ = create(Key.key("quartz"));
        REDSTONE = create(Key.key("redstone"));
        RESIN = create(Key.key("resin"));
    }
}
