// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.trim;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Translatable;
import org.bukkit.Keyed;

public interface TrimMaterial extends Keyed, Translatable
{
    public static final TrimMaterial AMETHYST = getTrimMaterial("amethyst");
    public static final TrimMaterial COPPER = getTrimMaterial("copper");
    public static final TrimMaterial DIAMOND = getTrimMaterial("diamond");
    public static final TrimMaterial EMERALD = getTrimMaterial("emerald");
    public static final TrimMaterial GOLD = getTrimMaterial("gold");
    public static final TrimMaterial IRON = getTrimMaterial("iron");
    public static final TrimMaterial LAPIS = getTrimMaterial("lapis");
    public static final TrimMaterial NETHERITE = getTrimMaterial("netherite");
    public static final TrimMaterial QUARTZ = getTrimMaterial("quartz");
    public static final TrimMaterial REDSTONE = getTrimMaterial("redstone");
    public static final TrimMaterial RESIN = getTrimMaterial("resin");
    
    @NotNull
    default TrimMaterial getTrimMaterial(@NotNull final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.TRIM_MATERIAL).getOrThrow(NamespacedKey.minecraft(key));
    }
    
    Component description();
    
    @Deprecated(forRemoval = true)
    @NotNull
    String getTranslationKey();
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    NamespacedKey getKey();
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    default Key key() {
        return super.key();
    }
}
