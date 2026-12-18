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

public interface TrimPattern extends Keyed, Translatable
{
    public static final TrimPattern BOLT = getTrimPattern("bolt");
    public static final TrimPattern COAST = getTrimPattern("coast");
    public static final TrimPattern DUNE = getTrimPattern("dune");
    public static final TrimPattern EYE = getTrimPattern("eye");
    public static final TrimPattern FLOW = getTrimPattern("flow");
    public static final TrimPattern HOST = getTrimPattern("host");
    public static final TrimPattern RAISER = getTrimPattern("raiser");
    public static final TrimPattern RIB = getTrimPattern("rib");
    public static final TrimPattern SENTRY = getTrimPattern("sentry");
    public static final TrimPattern SHAPER = getTrimPattern("shaper");
    public static final TrimPattern SILENCE = getTrimPattern("silence");
    public static final TrimPattern SNOUT = getTrimPattern("snout");
    public static final TrimPattern SPIRE = getTrimPattern("spire");
    public static final TrimPattern TIDE = getTrimPattern("tide");
    public static final TrimPattern VEX = getTrimPattern("vex");
    public static final TrimPattern WARD = getTrimPattern("ward");
    public static final TrimPattern WAYFINDER = getTrimPattern("wayfinder");
    public static final TrimPattern WILD = getTrimPattern("wild");
    
    @NotNull
    default TrimPattern getTrimPattern(@NotNull final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.TRIM_PATTERN).getOrThrow(NamespacedKey.minecraft(key));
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
