// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.bukkit.Keyed;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Chicken extends Animals
{
    Variant getVariant();
    
    void setVariant(final Variant p0);
    
    boolean isChickenJockey();
    
    void setIsChickenJockey(final boolean p0);
    
    int getEggLayTime();
    
    void setEggLayTime(final int p0);
    
    public interface Variant extends Keyed
    {
        public static final Variant COLD = getVariant("cold");
        public static final Variant TEMPERATE = getVariant("temperate");
        public static final Variant WARM = getVariant("warm");
        
        default Variant getVariant(final String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.CHICKEN_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
}
